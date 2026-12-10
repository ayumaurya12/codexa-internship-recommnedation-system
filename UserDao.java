package com.codexa.dao;

import com.codexa.config.Database;
import com.codexa.exception.CodexaException;
import com.codexa.exception.ValidationException;
import com.codexa.model.Role;
import com.codexa.model.StudentProfile;
import com.codexa.model.User;
import com.codexa.util.Passwords;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

public final class UserDao {
    public Optional<User> authenticate(String email, String password) {
        String sql = "SELECT user_id, name, email, password_hash, role FROM users WHERE email = ?";
        try (Connection conn = Database.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                if (!Passwords.verify(password, rs.getString("password_hash"))) {
                    return Optional.empty();
                }
                return Optional.of(User.of(rs.getInt("user_id"), rs.getString("name"),
                        rs.getString("email"), Role.parse(rs.getString("role"))));
            }
        } catch (SQLException ex) {
            throw new CodexaException("Database error", ex);
        }
    }

    public User register(String name, String email, String password, Role role) {
        String sql = "INSERT INTO users(name, email, password_hash, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.open();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email.toLowerCase());
            ps.setString(3, Passwords.hash(password));
            ps.setString(4, role.name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return User.of(keys.getInt(1), name, email.toLowerCase(), role);
            }
        } catch (SQLException ex) {
            if (isDuplicate(ex)) {
                throw new ValidationException("An account with this email already exists");
            }
            throw new CodexaException("Database error", ex);
        }
    }

    public void saveProfile(int studentId, String domain, String experience, String work, String location,
                            String college, String bio, List<String> skills) {
        String update = "UPDATE student_profiles SET preferred_domain = ?, experience_level = ?, work_preference = ?, target_location = ?, college = ?, bio = ? WHERE student_id = ?";
        String insert = "INSERT INTO student_profiles(student_id, preferred_domain, experience_level, work_preference, target_location, college, bio) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.open()) {
            conn.setAutoCommit(false);
            try {
                int updated;
                try (PreparedStatement ps = conn.prepareStatement(update)) {
                    bindProfile(ps, 1, domain, experience, work, location, college, bio);
                    ps.setInt(7, studentId);
                    updated = ps.executeUpdate();
                }
                if (updated == 0) {
                    try (PreparedStatement ps = conn.prepareStatement(insert)) {
                        ps.setInt(1, studentId);
                        bindProfile(ps, 2, domain, experience, work, location, college, bio);
                        ps.executeUpdate();
                    }
                }
                com.codexa.config.Skills.replaceStudent(conn, studentId, skills);
                conn.commit();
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

    public StudentProfile findProfile(int studentId) {
        String sql = "SELECT u.user_id, u.name, u.email, p.preferred_domain, p.experience_level, p.work_preference, p.target_location, p.college, p.bio "
                + "FROM users u JOIN student_profiles p ON p.student_id = u.user_id WHERE u.user_id = ? AND u.role = 'STUDENT'";
        try (Connection conn = Database.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                List<String> skills = com.codexa.config.Skills.forStudent(conn, studentId);
                return new StudentProfile(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("preferred_domain"),
                        rs.getString("experience_level"),
                        rs.getString("work_preference"),
                        rs.getString("target_location"),
                        rs.getString("college"),
                        rs.getString("bio"),
                        skills);
            }
        } catch (SQLException ex) {
            throw new CodexaException("Database error", ex);
        }
    }

    private static void bindProfile(PreparedStatement ps, int start, String domain, String experience, String work,
                                    String location, String college, String bio) throws SQLException {
        ps.setString(start, domain);
        ps.setString(start + 1, experience);
        ps.setString(start + 2, work);
        ps.setString(start + 3, location);
        ps.setString(start + 4, college);
        ps.setString(start + 5, bio);
    }

    private static boolean isDuplicate(SQLException ex) {
        return "23505".equals(ex.getSQLState());
    }
}
