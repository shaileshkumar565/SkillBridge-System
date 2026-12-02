package com.skillbridge.controller;

import com.skillbridge.dao.SkillDAO;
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
 * Deletes a skill only if it belongs to the currently authenticated student.
 */
@WebServlet(urlPatterns = {"/delete-skill", "/DeleteSkillServlet"})
public class DeleteSkillServlet extends HttpServlet {

    private final SkillDAO skillDAO = new SkillDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Student current = ServletUtil.getLoggedInStudent(req);
        if (current == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        Integer skillId = ValidationUtil.parsePositiveInt(req.getParameter("skillId"));
        if (skillId == null) {
            ServletUtil.setFlash(req, "danger", "Invalid skill ID.");
            resp.sendRedirect(req.getContextPath() + "/skills?mine=1");
            return;
        }

        try {
            boolean deleted = skillDAO.deleteSkillByOwner(skillId, current.getStudentId());
            if (deleted) {
                ServletUtil.setFlash(req, "success", "Skill removed successfully.");
            } else {
                ServletUtil.setFlash(req, "danger", "Unable to delete skill. You can only delete your own skills.");
            }
            resp.sendRedirect(req.getContextPath() + "/skills?mine=1");
        } catch (SQLException e) {
            throw new ServletException("Error deleting skill", e);
        }
    }
}
