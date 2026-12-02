package com.skillbridge.controller;

import com.skillbridge.dao.SkillDAO;
import com.skillbridge.dao.StudentDAO;
import com.skillbridge.model.Skill;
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
import java.util.List;

/**
 * Displays and updates the authenticated student's profile and password.
 */
@WebServlet(urlPatterns = {"/profile", "/ProfileServlet"})
public class ProfileServlet extends HttpServlet {

    private final StudentDAO studentDAO = new StudentDAO();
    private final SkillDAO skillDAO = new SkillDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Student current = ServletUtil.getLoggedInStudent(req);
        if (current == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }
        ServletUtil.consumeFlash(req);
        loadProfilePage(req, resp, current.getStudentId());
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

        String action = ValidationUtil.trim(req.getParameter("action"));

        try {
            if ("changePassword".equals(action)) {
                handlePasswordUpdate(req, resp, current);
            } else {
                handleProfileUpdate(req, resp, current);
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Database error: " + e.getMessage());
            loadProfilePage(req, resp, current.getStudentId());
        }
    }

    private void handleProfileUpdate(HttpServletRequest req, HttpServletResponse resp, Student current)
            throws SQLException, IOException, ServletException {
        String fullName = ValidationUtil.trim(req.getParameter("fullName"));
        String email = ValidationUtil.trim(req.getParameter("email")).toLowerCase();
        String course = ValidationUtil.trim(req.getParameter("course"));
        Integer semester = ValidationUtil.parseSemester(req.getParameter("semester"));

        if (fullName.length() < 2 || fullName.length() > 100) {
            req.setAttribute("error", "Full name must be between 2 and 100 characters.");
            loadProfilePage(req, resp, current.getStudentId());
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            req.setAttribute("error", "Please enter a valid email address.");
            loadProfilePage(req, resp, current.getStudentId());
            return;
        }
        if (course.isEmpty() || course.length() > 100) {
            req.setAttribute("error", "Please enter a valid course name.");
            loadProfilePage(req, resp, current.getStudentId());
            return;
        }
        if (semester == null) {
            req.setAttribute("error", "Semester must be between 1 and 10.");
            loadProfilePage(req, resp, current.getStudentId());
            return;
        }
        if (studentDAO.emailExistsForOtherStudent(email, current.getStudentId())) {
            req.setAttribute("error", "That email address is already registered to another student.");
            loadProfilePage(req, resp, current.getStudentId());
            return;
        }

        Student updated = new Student();
        updated.setStudentId(current.getStudentId());
        updated.setFullName(fullName);
        updated.setEmail(email);
        updated.setCourse(course);
        updated.setSemester(semester);

        studentDAO.updateProfile(updated);
        Student fresh = studentDAO.findById(current.getStudentId());
        req.getSession().setAttribute("student", fresh);

        ServletUtil.setFlash(req, "success", "Profile updated successfully.");
        resp.sendRedirect(req.getContextPath() + "/profile");
    }

    private void handlePasswordUpdate(HttpServletRequest req, HttpServletResponse resp, Student current)
            throws SQLException, IOException, ServletException {
        String currentPassword = req.getParameter("currentPassword");
        String newPassword = req.getParameter("newPassword");
        String confirmPassword = req.getParameter("confirmPassword");

        if (ValidationUtil.isBlank(currentPassword) || !studentDAO.verifyCurrentPassword(current.getStudentId(), currentPassword)) {
            req.setAttribute("error", "Current password is incorrect.");
            loadProfilePage(req, resp, current.getStudentId());
            return;
        }
        if (!ValidationUtil.isValidPassword(newPassword)) {
            req.setAttribute("error", "New password must be between 6 and 72 characters.");
            loadProfilePage(req, resp, current.getStudentId());
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            req.setAttribute("error", "New password and confirmation do not match.");
            loadProfilePage(req, resp, current.getStudentId());
            return;
        }

        studentDAO.updatePassword(current.getStudentId(), PasswordUtil.hashPassword(newPassword));
        ServletUtil.setFlash(req, "success", "Password changed successfully.");
        resp.sendRedirect(req.getContextPath() + "/profile");
    }

    private void loadProfilePage(HttpServletRequest req, HttpServletResponse resp, int studentId)
            throws ServletException, IOException {
        try {
            Student fresh = studentDAO.findById(studentId);
            List<Skill> mySkills = skillDAO.findByStudentId(studentId);
            req.setAttribute("profileStudent", fresh);
            req.setAttribute("mySkills", mySkills);
            req.getRequestDispatcher("/profile.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Unable to load student profile", e);
        }
    }
}
