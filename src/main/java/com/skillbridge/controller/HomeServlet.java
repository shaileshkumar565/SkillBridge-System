package com.skillbridge.controller;

import com.skillbridge.dao.ExchangeRequestDAO;
import com.skillbridge.dao.SkillDAO;
import com.skillbridge.dao.StudentDAO;
import com.skillbridge.model.Skill;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * Loads live featured skills and platform metrics for the landing page.
 */
@WebServlet(urlPatterns = {"/home", "/HomeServlet"})
public class HomeServlet extends HttpServlet {

    private final SkillDAO skillDAO = new SkillDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final ExchangeRequestDAO requestDAO = new ExchangeRequestDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<Skill> featuredSkills = skillDAO.findFeaturedTeachSkills(6);
            req.setAttribute("featuredSkills", featuredSkills);
            req.setAttribute("totalStudents", studentDAO.countAll());
            req.setAttribute("totalSkills", skillDAO.countAll());
            req.setAttribute("totalExchanges", requestDAO.countAll());
        } catch (SQLException e) {
            req.setAttribute("featuredSkills", Collections.emptyList());
            req.setAttribute("totalStudents", 0);
            req.setAttribute("totalSkills", 0);
            req.setAttribute("totalExchanges", 0);
        }
        req.getRequestDispatcher("/index.jsp").forward(req, resp);
    }
}
