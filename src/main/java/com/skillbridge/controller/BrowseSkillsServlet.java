package com.skillbridge.controller;

import com.skillbridge.dao.ExchangeRequestDAO;
import com.skillbridge.dao.SkillDAO;
import com.skillbridge.model.ExchangeRequest;
import com.skillbridge.model.Skill;
import com.skillbridge.model.Student;
import com.skillbridge.util.ServletUtil;
import com.skillbridge.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Displays, searches, and filters skills across all students or the student's own skills.
 */
@WebServlet(urlPatterns = {"/skills", "/BrowseSkillsServlet"})
public class BrowseSkillsServlet extends HttpServlet {

    private final SkillDAO skillDAO = new SkillDAO();
    private final ExchangeRequestDAO requestDAO = new ExchangeRequestDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ServletUtil.consumeFlash(req);

        String keyword = ValidationUtil.trim(req.getParameter("q"));
        String type = ValidationUtil.trim(req.getParameter("type")).toUpperCase();
        String mine = ValidationUtil.trim(req.getParameter("mine"));

        if (!"TEACH".equals(type) && !"LEARN".equals(type)) {
            type = "ALL";
        }

        Student current = ServletUtil.getLoggedInStudent(req);

        try {
            List<Skill> skills;
            if ("1".equals(mine) && current != null) {
                skills = skillDAO.findByStudentId(current.getStudentId());
                if (!"ALL".equals(type) || !keyword.isEmpty()) {
                    final String fType = type;
                    final String fKey = keyword.toLowerCase();
                    skills.removeIf(s -> {
                        String sName = s.getSkillName() != null ? s.getSkillName().toLowerCase() : "";
                        String sDesc = s.getDescription() != null ? s.getDescription().toLowerCase() : "";
                        return (!"ALL".equals(fType) && !fType.equals(s.getSkillType()))
                                || (!fKey.isEmpty() && !sName.contains(fKey) && !sDesc.contains(fKey));
                    });
                }
            } else {
                skills = skillDAO.searchSkills(keyword, "ALL".equals(type) ? null : type);
            }

            Set<Integer> requestedSkillIds = new HashSet<>();
            if (current != null) {
                List<ExchangeRequest> sent = requestDAO.findSentByStudent(current.getStudentId());
                for (ExchangeRequest er : sent) {
                    if ("PENDING".equals(er.getStatus()) || "ACCEPTED".equals(er.getStatus())) {
                        requestedSkillIds.add(er.getSkillId());
                    }
                }
            }

            req.setAttribute("skills", skills);
            req.setAttribute("requestedSkillIds", requestedSkillIds);
            req.setAttribute("searchQuery", keyword);
            req.setAttribute("selectedType", type);
            req.setAttribute("mineOnly", "1".equals(mine) && current != null);

            req.getRequestDispatcher("/skills.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Error loading skills", e);
        }
    }
}
