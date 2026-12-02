package com.skillbridge.controller;

import com.skillbridge.dao.ExchangeRequestDAO;
import com.skillbridge.model.ExchangeRequest;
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
import java.util.List;

/**
 * Displays sent/received requests and lets the receiver accept or reject incoming requests.
 */
@WebServlet(urlPatterns = {"/manage-request", "/ManageRequestServlet", "/my-requests"})
public class ManageRequestServlet extends HttpServlet {

    private final ExchangeRequestDAO requestDAO = new ExchangeRequestDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Student current = ServletUtil.getLoggedInStudent(req);
        if (current == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        ServletUtil.consumeFlash(req);
        String activeTab = ValidationUtil.trim(req.getParameter("tab"));
        if (!"sent".equals(activeTab)) {
            activeTab = "received";
        }

        try {
            List<ExchangeRequest> receivedRequests = requestDAO.findReceivedByStudent(current.getStudentId());
            List<ExchangeRequest> sentRequests = requestDAO.findSentByStudent(current.getStudentId());

            req.setAttribute("receivedRequests", receivedRequests);
            req.setAttribute("sentRequests", sentRequests);
            req.setAttribute("activeTab", activeTab);
            req.getRequestDispatcher("/my-requests.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Error loading exchange requests", e);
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

        Integer requestId = ValidationUtil.parsePositiveInt(req.getParameter("requestId"));
        String action = ValidationUtil.trim(req.getParameter("action")).toUpperCase();

        if (requestId == null) {
            ServletUtil.setFlash(req, "danger", "Invalid request action.");
            resp.sendRedirect(req.getContextPath() + "/my-requests");
            return;
        }

        try {
            if ("WITHDRAW".equals(action)) {
                boolean withdrawn = requestDAO.withdrawPendingByRequester(requestId, current.getStudentId());
                if (withdrawn) {
                    ServletUtil.setFlash(req, "info", "Pending exchange request withdrawn.");
                } else {
                    ServletUtil.setFlash(req, "danger", "Only your own pending requests can be withdrawn.");
                }
                resp.sendRedirect(req.getContextPath() + "/my-requests?tab=sent");
                return;
            }

            if (!ValidationUtil.isValidRequestAction(action)) {
                ServletUtil.setFlash(req, "danger", "Invalid request action.");
                resp.sendRedirect(req.getContextPath() + "/my-requests");
                return;
            }

            boolean updated = requestDAO.updateStatusByReceiver(requestId, current.getStudentId(), action);
            if (updated) {
                String label = "ACCEPTED".equals(action) ? "accepted" : "rejected";
                ServletUtil.setFlash(req, "success", "Exchange request " + label + " successfully.");
            } else {
                ServletUtil.setFlash(req, "danger", "Unable to update request. Only pending requests addressed to you can be modified.");
            }
            resp.sendRedirect(req.getContextPath() + "/my-requests?tab=received");
        } catch (SQLException e) {
            throw new ServletException("Error updating exchange request", e);
        }
    }
}
