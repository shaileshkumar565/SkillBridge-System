package com.skillbridge.controller;

import com.skillbridge.dao.StudentDAO;
import com.skillbridge.model.Student;
import com.skillbridge.util.PasswordUtil;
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
 * Handles student account registration with server-side validation and BCrypt hashing.
 */
@WebServlet(urlPatterns = {"/RegisterServlet", "/register"})
public class RegisterServlet extends HttpServlet {

    private final StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (ServletUtil.getLoggedInStudent(req) != null) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String fullName = ValidationUtil.trim(req.getParameter("fullName"));
        if (fullName.isEmpty()) {
            // Support legacy form field name="name"
            fullName = ValidationUtil.trim(req.getParameter("name"));
        }
        String email = ValidationUtil.trim(req.getParameter("email")).toLowerCase();
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String course = ValidationUtil.trim(req.getParameter("course"));
        String semesterRaw = ValidationUtil.trim(req.getParameter("semester"));

        req.setAttribute("valFullName", fullName);
        req.setAttribute("valEmail", email);
        req.setAttribute("valCourse", course);
        req.setAttribute("valSemester", semesterRaw);

        if (fullName.length() < 2 || fullName.length() > 100) {
            req.setAttribute("error", "Please enter your full name (2 to 100 characters).");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            req.setAttribute("error", "Please enter a valid email address.");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }
        if (!ValidationUtil.isValidPassword(password)) {
            req.setAttribute("error", "Password must be between 6 and 72 characters.");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }
        if (confirmPassword != null && !password.equals(confirmPassword)) {
            req.setAttribute("error", "Passwords do not match.");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }
        if (course.isEmpty() || course.length() > 100) {
            req.setAttribute("error", "Please enter your course or branch (e.g., B.Tech CSE).");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }
        Integer semester = ValidationUtil.parseSemester(semesterRaw);
        if (semester == null) {
            req.setAttribute("error", "Please select a valid semester (1 to 10).");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }

        try {
            if (studentDAO.emailExists(email)) {
                req.setAttribute("error", "An account with this email already exists. Please log in instead.");
                req.getRequestDispatcher("/register.jsp").forward(req, resp);
                return;
            }

            Student student = new Student();
            student.setFullName(fullName);
            student.setEmail(email);
            student.setPasswordHash(PasswordUtil.hashPassword(password));
            student.setCourse(course);
            student.setSemester(semester);

            studentDAO.register(student);

            ServletUtil.setFlash(req, "success", "Registration successful! Sign in with your email and password.");
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
        } catch (SQLException e) {
            req.setAttribute("error", "Database error during registration: " + e.getMessage());
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
        }
    }
}
