package com.skillbridge.dao;

import com.skillbridge.model.AdminUser;
import com.skillbridge.util.DBConnection;
import com.skillbridge.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object for `admins` table.
 * Enforces strict separation so ordinary students cannot authenticate as admins.
 */
public class AdminDAO {

    public AdminUser authenticate(String usernameOrEmail, String plainPassword) throws SQLException {
        if (usernameOrEmail == null || plainPassword == null) {
            return null;
        }
        String sql = "SELECT admin_id, username, full_name, email, password_hash, role, created_at "
                   + "FROM admins WHERE (LOWER(username) = LOWER(?) OR LOWER(email) = LOWER(?)) "
                   + "AND role = 'ADMIN' LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String identifier = usernameOrEmail.trim();
            ps.setString(1, identifier);
            ps.setString(2, identifier);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    if (PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                        AdminUser admin = new AdminUser();
                        admin.setAdminId(rs.getInt("admin_id"));
                        admin.setUsername(rs.getString("username"));
                        admin.setFullName(rs.getString("full_name"));
                        admin.setEmail(rs.getString("email"));
                        admin.setRole(rs.getString("role"));
                        admin.setCreatedAt(rs.getTimestamp("created_at"));
                        return admin;
                    }
                }
            }
        }
        return null;
    }
}
