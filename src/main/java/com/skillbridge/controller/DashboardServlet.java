package com.skillbridge.controller;

import com.skillbridge.dao.ExchangeRequestDAO;
import com.skillbridge.dao.SkillDAO;
import com.skillbridge.model.ExchangeRequest;
import com.skillbridge.model.Skill;
import com.skillbridge.model.Student;
import com.skillbridge.util.ServletUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Loads real database statistics, skills, and recent exchange activity for dashboard.jsp.
 */
@WebServlet(urlPatterns = {"/dashboard", "/DashboardServlet"})
public class DashboardServlet extends HttpServlet {

    private final SkillDAO skillDAO = new SkillDAO();
    private final ExchangeRequestDAO requestDAO = new ExchangeRequestDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Student currentStudent = ServletUtil.getLoggedInStudent(req);
        if (currentStudent == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        ServletUtil.consumeFlash(req);
        int studentId = currentStudent.getStudentId();

        try {
            int teachCount = skillDAO.countByStudentAndType(studentId, "TEACH");
            int learnCount = skillDAO.countByStudentAndType(studentId, "LEARN");
            int pendingCount = requestDAO.countByStudentAndStatus(studentId, "PENDING");
            int pendingReceivedCount = requestDAO.countPendingReceivedByStudent(studentId);
            int acceptedCount = requestDAO.countByStudentAndStatus(studentId, "ACCEPTED");
            int rejectedCount = requestDAO.countByStudentAndStatus(studentId, "REJECTED");

            List<Skill> mySkills = skillDAO.findByStudentId(studentId);
            List<ExchangeRequest> recentActivity = requestDAO.findRecentForStudent(studentId, 6);

            req.setAttribute("teachCount", teachCount);
            req.setAttribute("learnCount", learnCount);
            req.setAttribute("pendingCount", pendingCount);
            req.setAttribute("pendingReceivedCount", pendingReceivedCount);
            req.setAttribute("acceptedCount", acceptedCount);
            req.setAttribute("rejectedCount", rejectedCount);
            req.setAttribute("mySkills", mySkills);
            req.setAttribute("recentActivity", recentActivity);

            req.getRequestDispatcher("/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Error loading dashboard data", e);
        }
    }
}
