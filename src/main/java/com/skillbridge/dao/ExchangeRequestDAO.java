package com.skillbridge.dao;

import com.skillbridge.model.ExchangeRequest;
import com.skillbridge.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the `exchange_requests` table.
 */
public class ExchangeRequestDAO {

    private static final String BASE_SELECT =
            "SELECT er.request_id, er.requester_id, er.receiver_id, er.skill_id, er.message, er.status, er.created_at, "
          + "req.full_name AS requester_name, req.course AS requester_course, req.semester AS requester_semester, req.email AS requester_email, "
          + "rec.full_name AS receiver_name, rec.course AS receiver_course, rec.semester AS receiver_semester, rec.email AS receiver_email, "
          + "sk.skill_name, sk.skill_type "
          + "FROM exchange_requests er "
          + "INNER JOIN students req ON er.requester_id = req.student_id "
          + "INNER JOIN students rec ON er.receiver_id = rec.student_id "
          + "INNER JOIN skills sk ON er.skill_id = sk.skill_id ";

    /**
     * Validates and inserts a new exchange request.
     * Prevents self-requests and duplicate PENDING/ACCEPTED requests for the same skill.
     */
    public int createRequest(int requesterId, int skillId, String message) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            int receiverId;
            String skillLookup = "SELECT student_id FROM skills WHERE skill_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(skillLookup)) {
                ps.setInt(1, skillId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Selected skill does not exist.");
                    }
                    receiverId = rs.getInt("student_id");
                }
            }

            if (receiverId == requesterId) {
                throw new IllegalArgumentException("You cannot send an exchange request for your own skill.");
            }

            String dupCheck = "SELECT 1 FROM exchange_requests "
                            + "WHERE requester_id = ? AND skill_id = ? AND status IN ('PENDING', 'ACCEPTED') LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(dupCheck)) {
                ps.setInt(1, requesterId);
                ps.setInt(2, skillId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalStateException("You already have an active or accepted request for this skill.");
                    }
                }
            }

            String insertSql = "INSERT INTO exchange_requests (requester_id, receiver_id, skill_id, message, status) "
                             + "VALUES (?, ?, ?, ?, 'PENDING')";
            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, requesterId);
                ps.setInt(2, receiverId);
                ps.setInt(3, skillId);
                ps.setString(4, message != null ? message.trim() : "");
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        }
        return -1;
    }

    public List<ExchangeRequest> findSentByStudent(int studentId) throws SQLException {
        List<ExchangeRequest> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE er.requester_id = ? ORDER BY er.created_at DESC, er.request_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<ExchangeRequest> findReceivedByStudent(int studentId) throws SQLException {
        List<ExchangeRequest> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE er.receiver_id = ? ORDER BY er.created_at DESC, er.request_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<ExchangeRequest> findRecentForStudent(int studentId, int limit) throws SQLException {
        List<ExchangeRequest> list = new ArrayList<>();
        String sql = BASE_SELECT
                   + "WHERE er.requester_id = ? OR er.receiver_id = ? "
                   + "ORDER BY er.created_at DESC, er.request_id DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, studentId);
            ps.setInt(3, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Only the designated receiver can accept or reject a PENDING request.
     */
    public boolean updateStatusByReceiver(int requestId, int receiverId, String newStatus) throws SQLException {
        if (!"ACCEPTED".equalsIgnoreCase(newStatus) && !"REJECTED".equalsIgnoreCase(newStatus)) {
            throw new IllegalArgumentException("Invalid status transition.");
        }
        String sql = "UPDATE exchange_requests SET status = ? "
                   + "WHERE request_id = ? AND receiver_id = ? AND status = 'PENDING'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus.toUpperCase());
            ps.setInt(2, requestId);
            ps.setInt(3, receiverId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Allows the original requester to withdraw their own PENDING exchange request.
     */
    public boolean withdrawPendingByRequester(int requestId, int requesterId) throws SQLException {
        String sql = "DELETE FROM exchange_requests "
                   + "WHERE request_id = ? AND requester_id = ? AND status = 'PENDING'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            ps.setInt(2, requesterId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countByStudentAndStatus(int studentId, String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM exchange_requests "
                   + "WHERE (requester_id = ? OR receiver_id = ?) AND status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, studentId);
            ps.setString(3, status.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countPendingReceivedByStudent(int studentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM exchange_requests WHERE receiver_id = ? AND status = 'PENDING'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM exchange_requests";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM exchange_requests WHERE status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<ExchangeRequest> findAllForAdmin(String statusFilter, String keyword) throws SQLException {
        List<ExchangeRequest> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (statusFilter != null && !"ALL".equalsIgnoreCase(statusFilter.trim()) && !statusFilter.trim().isEmpty()) {
            sql.append("AND er.status = ? ");
            params.add(statusFilter.trim().toUpperCase());
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (req.full_name LIKE ? OR rec.full_name LIKE ? OR sk.skill_name LIKE ? OR er.message LIKE ?) ");
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        sql.append("ORDER BY er.created_at DESC, er.request_id DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean deleteByIdAdmin(int requestId) throws SQLException {
        String sql = "DELETE FROM exchange_requests WHERE request_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            return ps.executeUpdate() > 0;
        }
    }

    private ExchangeRequest mapRow(ResultSet rs) throws SQLException {
        ExchangeRequest er = new ExchangeRequest();
        er.setRequestId(rs.getInt("request_id"));
        er.setRequesterId(rs.getInt("requester_id"));
        er.setReceiverId(rs.getInt("receiver_id"));
        er.setSkillId(rs.getInt("skill_id"));
        er.setMessage(rs.getString("message"));
        er.setStatus(rs.getString("status"));
        er.setCreatedAt(rs.getTimestamp("created_at"));

        er.setRequesterName(rs.getString("requester_name"));
        er.setRequesterCourse(rs.getString("requester_course"));
        er.setRequesterSemester(rs.getInt("requester_semester"));
        er.setRequesterEmail(rs.getString("requester_email"));

        er.setReceiverName(rs.getString("receiver_name"));
        er.setReceiverCourse(rs.getString("receiver_course"));
        er.setReceiverSemester(rs.getInt("receiver_semester"));
        er.setReceiverEmail(rs.getString("receiver_email"));

        er.setSkillName(rs.getString("skill_name"));
        er.setSkillType(rs.getString("skill_type"));
        return er;
    }
}
