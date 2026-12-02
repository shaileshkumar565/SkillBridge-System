package com.skillbridge.controller;

import com.skillbridge.dao.SkillDAO;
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

/**
 * Edits an existing skill owned by the logged-in student.
 */
@WebServlet(urlPatterns = {"/update-skill", "/UpdateSkillServlet"})
public class UpdateSkillServlet extends HttpServlet {

    private final SkillDAO skillDAO = new SkillDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Student current = ServletUtil.getLoggedInStudent(req);
        if (current == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        Integer skillId = ValidationUtil.parsePositiveInt(req.getParameter("id"));
        if (skillId == null) {
            ServletUtil.setFlash(req, "danger", "Invalid skill ID.");
            resp.sendRedirect(req.getContextPath() + "/skills?mine=1");
            return;
        }

        try {
            Skill skill = skillDAO.findById(skillId);
            if (skill == null || skill.getStudentId() != current.getStudentId()) {
                ServletUtil.setFlash(req, "danger", "You are not authorized to edit this skill.");
                resp.sendRedirect(req.getContextPath() + "/skills?mine=1");
                return;
            }
            req.setAttribute("mode", "edit");
            req.setAttribute("skill", skill);
            req.getRequestDispatcher("/add-skill.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Error loading skill for edit", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Student current = ServletUtil.getLoggedInStudent(req);
        if (current == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        Integer skillId = ValidationUtil.parsePositiveInt(req.getParameter("skillId"));
        String skillName = ValidationUtil.trim(req.getParameter("skillName"));
        String skillType = ValidationUtil.trim(req.getParameter("skillType")).toUpperCase();
        String description = ValidationUtil.trim(req.getParameter("description"));

        if (skillId == null) {
            ServletUtil.setFlash(req, "danger", "Invalid skill reference.");
            resp.sendRedirect(req.getContextPath() + "/skills?mine=1");
            return;
        }

        Skill skill = new Skill();
        skill.setSkillId(skillId);
        skill.setStudentId(current.getStudentId());
        skill.setSkillName(skillName);
        skill.setSkillType(skillType);
        skill.setDescription(description);

        if (skillName.length() < 2 || skillName.length() > 100
                || !ValidationUtil.isValidSkillType(skillType)
                || description.length() < 5 || description.length() > 1000) {
            req.setAttribute("mode", "edit");
            req.setAttribute("skill", skill);
            req.setAttribute("error", "Please provide a valid skill name (2-100 chars), type, and description (5-1000 chars).");
            req.getRequestDispatcher("/add-skill.jsp").forward(req, resp);
            return;
        }

        try {
            boolean updated = skillDAO.updateSkillByOwner(skill, current.getStudentId());
            if (!updated) {
                ServletUtil.setFlash(req, "danger", "Skill not found or you do not have permission to edit it.");
            } else {
                ServletUtil.setFlash(req, "success", "Skill updated successfully.");
            }
            resp.sendRedirect(req.getContextPath() + "/skills?mine=1");
        } catch (SQLException e) {
            throw new ServletException("Error updating skill", e);
        }
    }
}
