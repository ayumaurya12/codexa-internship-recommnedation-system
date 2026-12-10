package com.codexa.dao;

import com.codexa.config.Database;
import com.codexa.exception.CodexaException;
import com.codexa.exception.ValidationException;
import com.codexa.model.ApplicationRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ApplicationDao {
    private static final String SELECT = "SELECT a.application_id, a.student_id, u.name, u.email, a.internship_id, i.title, i.company_name, a.status, a.match_score, a.cover_note "
            + "FROM applications a "
            + "JOIN users u ON u.user_id = a.student_id "
            + "JOIN internships i ON i.internship_id = a.internship_id ";

    public void apply(int studentId, int internshipId, double matchScore, String coverNote) {
        String sql = "INSERT INTO applications(student_id, internship_id, status, match_score, cover_note) VALUES (?, ?, 'PENDING', ?, ?)";
        try (Connection conn = Database.open();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, studentId);
            ps.setInt(2, internshipId);
            ps.setDouble(3, matchScore);
            ps.setString(4, coverNote);
            ps.executeUpdate();
        } catch (SQLException ex) {
            if ("23505".equals(ex.getSQLState())) {
                throw new ValidationException("You have already applied to this internship");
            }
            throw new CodexaException("Database error", ex);
        }
    }

    public Set<Integer> appliedInternshipIds(int studentId) {
        String sql = "SELECT internship_id FROM applications WHERE student_id = ?";
        try (Connection conn = Database.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                Set<Integer> ids = new HashSet<>();
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
                return ids;
            }
        } catch (SQLException ex) {
            throw new CodexaException("Database error", ex);
        }
    }

    public List<ApplicationRecord> forStudent(int studentId) {
        return query(SELECT + "WHERE a.student_id = ? ORDER BY a.applied_at DESC", studentId);
    }

    public List<ApplicationRecord> forRecruiter(int recruiterId) {
        return query(SELECT + "WHERE i.recruiter_id = ? ORDER BY a.applied_at DESC", recruiterId);
    }

    public boolean updateStatus(int recruiterId, int applicationId, String status) {
        String sql = "UPDATE applications SET status = ? WHERE application_id = ? AND internship_id IN "
                + "(SELECT internship_id FROM internships WHERE recruiter_id = ?)";
        try (Connection conn = Database.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, applicationId);
            ps.setInt(3, recruiterId);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new CodexaException("Database error", ex);
        }
    }

    private static List<ApplicationRecord> query(String sql, int id) {
        try (Connection conn = Database.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                List<ApplicationRecord> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(new ApplicationRecord(
                            rs.getInt("application_id"),
                            rs.getInt("student_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getInt("internship_id"),
                            rs.getString("title"),
                            rs.getString("company_name"),
                            rs.getString("status"),
                            rs.getDouble("match_score"),
                            rs.getString("cover_note")));
                }
                return rows;
            }
        } catch (SQLException ex) {
            throw new CodexaException("Database error", ex);
        }
    }
}
