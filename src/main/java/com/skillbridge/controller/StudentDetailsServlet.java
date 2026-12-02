package com.skillbridge.controller;

import com.skillbridge.dao.ExchangeRequestDAO;
import com.skillbridge.dao.SkillDAO;
import com.skillbridge.dao.StudentDAO;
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
 * Displays another student's profile and their TEACH / LEARN skills.
 */
@WebServlet(urlPatterns = {"/student-details", "/StudentDetailsServlet"})
public class StudentDetailsServlet extends HttpServlet {

    private final StudentDAO studentDAO = new StudentDAO();
    private final SkillDAO skillDAO = new SkillDAO();
    private final ExchangeRequestDAO requestDAO = new ExchangeRequestDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Student current = ServletUtil.getLoggedInStudent(req);
        if (current == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        Integer targetId = ValidationUtil.parsePositiveInt(req.getParameter("id"));
        if (targetId == null) {
            ServletUtil.setFlash(req, "danger", "Invalid student ID.");
            resp.sendRedirect(req.getContextPath() + "/skills");
            return;
        }

        try {
            Student targetStudent = studentDAO.findById(targetId);
            if (targetStudent == null) {
                ServletUtil.setFlash(req, "warning", "Student profile not found.");
                resp.sendRedirect(req.getContextPath() + "/skills");
                return;
            }

            List<Skill> studentSkills = skillDAO.findByStudentId(targetId);
            Set<Integer> requestedSkillIds = new HashSet<>();
            List<ExchangeRequest> sent = requestDAO.findSentByStudent(current.getStudentId());
            for (ExchangeRequest er : sent) {
                if ("PENDING".equals(er.getStatus()) || "ACCEPTED".equals(er.getStatus())) {
                    requestedSkillIds.add(er.getSkillId());
                }
            }

            req.setAttribute("targetStudent", targetStudent);
            req.setAttribute("studentSkills", studentSkills);
            req.setAttribute("requestedSkillIds", requestedSkillIds);
            req.getRequestDispatcher("/student-details.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Error loading student details", e);
        }
    }
}
