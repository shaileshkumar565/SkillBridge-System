package com.skillbridge.controller;

import com.skillbridge.dao.StudentDAO;
import com.skillbridge.model.Student;
import com.skillbridge.util.ServletUtil;
import com.skillbridge.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Authenticates registered students and initializes a secure HTTP session.
 */
@WebServlet(urlPatterns = {"/LoginServlet", "/login"})
public class LoginServlet extends HttpServlet {

    private final StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (ServletUtil.getLoggedInStudent(req) != null) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }
        ServletUtil.consumeFlash(req);
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String email = ValidationUtil.trim(req.getParameter("email")).toLowerCase();
        String password = req.getParameter("password");
        req.setAttribute("valEmail", email);

        if (!ValidationUtil.isValidEmail(email) || ValidationUtil.isBlank(password)) {
            req.setAttribute("error", "Please enter both a valid email address and your password.");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        try {
            Student student = studentDAO.authenticate(email, password);
            if (student == null) {
                req.setAttribute("error", "Invalid email or password. Please try again.");
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
                return;
            }

            // Invalidate any previous session to mitigate session fixation
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession newSession = req.getSession(true);
            newSession.setMaxInactiveInterval(30 * 60);
            newSession.setAttribute("student", student);
            newSession.setAttribute("studentId", student.getStudentId());
            newSession.setAttribute("role", "STUDENT");

            resp.sendRedirect(req.getContextPath() + "/dashboard");
        } catch (SQLException e) {
            req.setAttribute("error", "Unable to sign in due to a database error. Please check your DB connection.");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }
}
