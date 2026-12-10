package com.codexa.dao;

import com.codexa.config.Database;
import com.codexa.config.Skills;
import com.codexa.exception.CodexaException;
import com.codexa.model.Internship;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class InternshipDao {
    public List<Internship> listActive() {
        String sql = "SELECT internship_id, recruiter_id, title, company_name, category, experience_level, work_location, city, stipend_amount, description "
                + "FROM internships WHERE is_active = TRUE ORDER BY title";
        try (Connection conn = Database.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Internship> internships = new ArrayList<>();
            while (rs.next()) {
                internships.add(map(conn, rs));
            }
            return internships;
        } catch (SQLException ex) {
            throw new CodexaException("Database error", ex);
        }
    }

    public List<Internship> listByRecruiter(int recruiterId) {
        String sql = "SELECT internship_id, recruiter_id, title, company_name, category, experience_level, work_location, city, stipend_amount, description "
                + "FROM internships WHERE recruiter_id = ? ORDER BY internship_id DESC";
        try (Connection conn = Database.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recruiterId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Internship> internships = new ArrayList<>();
                while (rs.next()) {
                    internships.add(map(conn, rs));
                }
                return internships;
            }
        } catch (SQLException ex) {
            throw new CodexaException("Database error", ex);
        }
    }

    public Internship find(int internshipId) {
        String sql = "SELECT internship_id, recruiter_id, title, company_name, category, experience_level, work_location, city, stipend_amount, description "
                + "FROM internships WHERE internship_id = ? AND is_active = TRUE";
        try (Connection conn = Database.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, internshipId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return map(conn, rs);
            }
        } catch (SQLException ex) {
            throw new CodexaException("Database error", ex);
        }
    }

    public Internship create(int recruiterId, String title, String company, String category, String experience,
                             String work, String city, int stipend, String description, List<String> skills) {
        String sql = "INSERT INTO internships(recruiter_id, title, company_name, category, experience_level, work_location, city, stipend_amount, description, is_active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, TRUE)";
        try (Connection conn = Database.open()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, recruiterId);
                ps.setString(2, title);
                ps.setString(3, company);
                ps.setString(4, category);
                ps.setString(5, experience);
                ps.setString(6, work);
                ps.setString(7, city);
                ps.setInt(8, stipend);
                ps.setString(9, description);
                ps.executeUpdate();
                int id;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    id = keys.getInt(1);
                }
                for (String skill : skills) {
                    int skillId = Skills.ensure(conn, skill);
                    try (PreparedStatement link = conn.prepareStatement(
                            "INSERT INTO internship_skills(internship_id, skill_id) VALUES (?, ?)")) {
                        link.setInt(1, id);
                        link.setInt(2, skillId);
                        link.executeUpdate();
                    }
                }
                conn.commit();
                return find(id);
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new CodexaException("Database error", ex);
        }
    }

    private static Internship map(Connection conn, ResultSet rs) throws SQLException {
        int id = rs.getInt("internship_id");
        return new Internship(
                id,
                rs.getInt("recruiter_id"),
                rs.getString("title"),
                rs.getString("company_name"),
                rs.getString("category"),
                rs.getString("experience_level"),
                rs.getString("work_location"),
                rs.getString("city"),
                rs.getInt("stipend_amount"),
                rs.getString("description"),
                Skills.forInternship(conn, id));
    }
}
