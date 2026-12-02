package com.skillbridge.dao;

import com.skillbridge.model.Student;
import com.skillbridge.util.DBConnection;
import com.skillbridge.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the `students` table.
 */
public class StudentDAO {

    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM students WHERE LOWER(email) = LOWER(?) LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean emailExistsForOtherStudent(String email, int excludeStudentId) throws SQLException {
        String sql = "SELECT 1 FROM students WHERE LOWER(email) = LOWER(?) AND student_id <> ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            ps.setInt(2, excludeStudentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int register(Student student) throws SQLException {
        String sql = "INSERT INTO students (full_name, email, password_hash, course, semester) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, student.getFullName().trim());
            ps.setString(2, student.getEmail().trim().toLowerCase());
            ps.setString(3, student.getPasswordHash());
            ps.setString(4, student.getCourse().trim());
            ps.setInt(5, student.getSemester());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    student.setStudentId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public Student authenticate(String email, String plainPassword) throws SQLException {
        String sql = "SELECT student_id, full_name, email, password_hash, course, semester, created_at "
                   + "FROM students WHERE LOWER(email) = LOWER(?) LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    if (PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                        Student s = mapRow(rs);
                        s.setPasswordHash(null); // Do not keep hash in session object
                        return s;
                    }
                }
            }
        }
        return null;
    }

    public Student findById(int studentId) throws SQLException {
        String sql = "SELECT student_id, full_name, email, password_hash, course, semester, created_at "
                   + "FROM students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Student s = mapRow(rs);
                    s.setPasswordHash(null);
                    return s;
                }
            }
        }
        return null;
    }

    public boolean updateProfile(Student student) throws SQLException {
        String sql = "UPDATE students SET full_name = ?, email = ?, course = ?, semester = ? WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getFullName().trim());
            ps.setString(2, student.getEmail().trim().toLowerCase());
            ps.setString(3, student.getCourse().trim());
            ps.setInt(4, student.getSemester());
            ps.setInt(5, student.getStudentId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(int studentId, String newPasswordHash) throws SQLException {
        String sql = "UPDATE students SET password_hash = ? WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPasswordHash);
            ps.setInt(2, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean verifyCurrentPassword(int studentId, String plainPassword) throws SQLException {
        String sql = "SELECT password_hash FROM students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return PasswordUtil.verifyPassword(plainPassword, rs.getString("password_hash"));
                }
            }
        }
        return false;
    }

    public List<Student> findAll() throws SQLException {
        return searchStudents("");
    }

    public List<Student> searchStudents(String keyword) throws SQLException {
        List<Student> list = new ArrayList<>();
        String q = keyword == null ? "" : keyword.trim();
        boolean hasKeyword = !q.isEmpty();

        String sql = "SELECT student_id, full_name, email, '' AS password_hash, course, semester, created_at "
                   + "FROM students "
                   + (hasKeyword ? "WHERE full_name LIKE ? OR email LIKE ? OR course LIKE ? " : "")
                   + "ORDER BY created_at DESC, student_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hasKeyword) {
                String pattern = "%" + q + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM students";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public boolean deleteById(int studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId(rs.getInt("student_id"));
        s.setFullName(rs.getString("full_name"));
        s.setEmail(rs.getString("email"));
        s.setPasswordHash(rs.getString("password_hash"));
        s.setCourse(rs.getString("course"));
        s.setSemester(rs.getInt("semester"));
        s.setCreatedAt(rs.getTimestamp("created_at"));
        return s;
    }
}
