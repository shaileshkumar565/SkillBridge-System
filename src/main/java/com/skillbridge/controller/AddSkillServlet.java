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
 * Adds a new TEACH or LEARN skill for the logged-in student.
 */
@WebServlet(urlPatterns = {"/add-skill", "/AddSkillServlet"})
public class AddSkillServlet extends HttpServlet {

    private final SkillDAO skillDAO = new SkillDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (ServletUtil.getLoggedInStudent(req) == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }
        ServletUtil.consumeFlash(req);
        req.setAttribute("mode", "add");
        req.getRequestDispatcher("/add-skill.jsp").forward(req, resp);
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

        String skillName = ValidationUtil.trim(req.getParameter("skillName"));
        String skillType = ValidationUtil.trim(req.getParameter("skillType")).toUpperCase();
        String description = ValidationUtil.trim(req.getParameter("description"));

        if (skillName.length() < 2 || skillName.length() > 100) {
            req.setAttribute("error", "Skill name must be between 2 and 100 characters.");
            req.setAttribute("mode", "add");
            req.getRequestDispatcher("/add-skill.jsp").forward(req, resp);
            return;
        }
        if (!ValidationUtil.isValidSkillType(skillType)) {
            req.setAttribute("error", "Please select whether you want to TEACH or LEARN this skill.");
            req.setAttribute("mode", "add");
            req.getRequestDispatcher("/add-skill.jsp").forward(req, resp);
            return;
        }
        if (description.length() < 5 || description.length() > 1000) {
            req.setAttribute("error", "Please enter a clear description (5 to 1000 characters).");
            req.setAttribute("mode", "add");
            req.getRequestDispatcher("/add-skill.jsp").forward(req, resp);
            return;
        }

        try {
            Skill skill = new Skill();
            skill.setStudentId(current.getStudentId());
            skill.setSkillName(skillName);
            skill.setSkillType(skillType);
            skill.setDescription(description);
            skillDAO.addSkill(skill);

            ServletUtil.setFlash(req, "success", "Skill '" + skillName + "' added successfully.");
            resp.sendRedirect(req.getContextPath() + "/skills?mine=1");
        } catch (SQLException e) {
            req.setAttribute("error", "Could not save skill: " + e.getMessage());
            req.setAttribute("mode", "add");
            req.getRequestDispatcher("/add-skill.jsp").forward(req, resp);
        }
    }
}
