package com.skillbridge.dao;

import com.skillbridge.model.Skill;
import com.skillbridge.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the `skills` table.
 */
public class SkillDAO {

    private static final String BASE_SELECT =
            "SELECT sk.skill_id, sk.student_id, sk.skill_name, sk.skill_type, sk.description, sk.created_at, "
          + "st.full_name AS student_name, st.course AS student_course, st.semester AS student_semester, "
          + "st.email AS student_email "
          + "FROM skills sk "
          + "INNER JOIN students st ON sk.student_id = st.student_id ";

    public int addSkill(Skill skill) throws SQLException {
        String sql = "INSERT INTO skills (student_id, skill_name, skill_type, description) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, skill.getStudentId());
            ps.setString(2, skill.getSkillName().trim());
            ps.setString(3, skill.getSkillType().trim().toUpperCase());
            ps.setString(4, skill.getDescription() != null ? skill.getDescription().trim() : "");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    skill.setSkillId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public Skill findById(int skillId) throws SQLException {
        String sql = BASE_SELECT + "WHERE sk.skill_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, skillId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Skill> findByStudentId(int studentId) throws SQLException {
        List<Skill> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE sk.student_id = ? ORDER BY sk.created_at DESC, sk.skill_id DESC";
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

    public List<Skill> searchSkills(String keyword, String skillType) throws SQLException {
        List<Skill> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (skillType != null && ("TEACH".equalsIgnoreCase(skillType.trim()) || "LEARN".equalsIgnoreCase(skillType.trim()))) {
            sql.append("AND sk.skill_type = ? ");
            params.add(skillType.trim().toUpperCase());
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (sk.skill_name LIKE ? OR sk.description LIKE ? OR st.full_name LIKE ? OR st.course LIKE ?) ");
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        sql.append("ORDER BY sk.created_at DESC, sk.skill_id DESC");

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

    public List<Skill> findFeaturedTeachSkills(int limit) throws SQLException {
        List<Skill> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE sk.skill_type = 'TEACH' ORDER BY sk.created_at DESC, sk.skill_id DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean updateSkillByOwner(Skill skill, int ownerStudentId) throws SQLException {
        String sql = "UPDATE skills SET skill_name = ?, skill_type = ?, description = ? "
                   + "WHERE skill_id = ? AND student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, skill.getSkillName().trim());
            ps.setString(2, skill.getSkillType().trim().toUpperCase());
            ps.setString(3, skill.getDescription() != null ? skill.getDescription().trim() : "");
            ps.setInt(4, skill.getSkillId());
            ps.setInt(5, ownerStudentId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteSkillByOwner(int skillId, int ownerStudentId) throws SQLException {
        String sql = "DELETE FROM skills WHERE skill_id = ? AND student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, skillId);
            ps.setInt(2, ownerStudentId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteByIdAdmin(int skillId) throws SQLException {
        String sql = "DELETE FROM skills WHERE skill_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, skillId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countByStudentAndType(int studentId, String skillType) throws SQLException {
        String sql = "SELECT COUNT(*) FROM skills WHERE student_id = ? AND skill_type = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setString(2, skillType.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM skills";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Skill mapRow(ResultSet rs) throws SQLException {
        Skill sk = new Skill();
        sk.setSkillId(rs.getInt("skill_id"));
        sk.setStudentId(rs.getInt("student_id"));
        sk.setSkillName(rs.getString("skill_name"));
        sk.setSkillType(rs.getString("skill_type"));
        sk.setDescription(rs.getString("description"));
        sk.setCreatedAt(rs.getTimestamp("created_at"));
        sk.setStudentName(rs.getString("student_name"));
        sk.setStudentCourse(rs.getString("student_course"));
        sk.setStudentSemester(rs.getInt("student_semester"));
        sk.setStudentEmail(rs.getString("student_email"));
        return sk;
    }
}
