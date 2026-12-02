package com.skillbridge.controller;

import com.skillbridge.dao.ExchangeRequestDAO;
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
 * Handles sending a new skill exchange request from one student to another.
 */
@WebServlet(urlPatterns = {"/send-request", "/SendRequestServlet"})
public class SendRequestServlet extends HttpServlet {

    private final ExchangeRequestDAO requestDAO = new ExchangeRequestDAO();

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
        Integer targetStudentId = ValidationUtil.parsePositiveInt(req.getParameter("targetStudentId"));
        String message = ValidationUtil.trim(req.getParameter("message"));

        String errorRedirect = targetStudentId != null
                ? req.getContextPath() + "/student-details?id=" + targetStudentId
                : req.getContextPath() + "/skills";

        if (skillId == null) {
            ServletUtil.setFlash(req, "danger", "Invalid skill selected.");
            resp.sendRedirect(errorRedirect);
            return;
        }
        if (message.length() < 5 || message.length() > 1000) {
            ServletUtil.setFlash(req, "warning", "Please enter a brief exchange message (5 to 1000 characters).");
            resp.sendRedirect(errorRedirect);
            return;
        }

        try {
            requestDAO.createRequest(current.getStudentId(), skillId, message);
            ServletUtil.setFlash(req, "success", "Exchange request sent! Track its status below.");
            resp.sendRedirect(req.getContextPath() + "/my-requests?tab=sent");
        } catch (IllegalArgumentException | IllegalStateException e) {
            ServletUtil.setFlash(req, "warning", e.getMessage());
            resp.sendRedirect(errorRedirect);
        } catch (SQLException e) {
            throw new ServletException("Error creating exchange request", e);
        }
    }
}
