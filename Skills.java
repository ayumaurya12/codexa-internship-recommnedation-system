package com.codexa.config;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class Skills {
    private Skills() {
    }

    public static int ensure(Connection conn, String name) throws SQLException {
        String canonical = name.trim();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT skill_id FROM skills WHERE LOWER(skill_name) = LOWER(?)")) {
            ps.setString(1, canonical);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO skills(skill_name) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, canonical);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public static void replaceStudent(Connection conn, int studentId, List<String> skills) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM student_skills WHERE student_id = ?")) {
            ps.setInt(1, studentId);
            ps.executeUpdate();
        }
        for (String skill : skills) {
            int skillId = ensure(conn, skill);
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO student_skills(student_id, skill_id) VALUES (?, ?)")) {
                ps.setInt(1, studentId);
                ps.setInt(2, skillId);
                ps.executeUpdate();
            }
        }
    }

    public static List<String> forStudent(Connection conn, int studentId) throws SQLException {
        return list(conn, "SELECT s.skill_name FROM student_skills ss JOIN skills s ON ss.skill_id = s.skill_id WHERE ss.student_id = ? ORDER BY s.skill_name", studentId);
    }

    public static List<String> forInternship(Connection conn, int internshipId) throws SQLException {
        return list(conn, "SELECT s.skill_name FROM internship_skills ik JOIN skills s ON ik.skill_id = s.skill_id WHERE ik.internship_id = ? ORDER BY s.skill_name", internshipId);
    }

    private static List<String> list(Connection conn, String sql, int id) throws SQLException {
        List<String> skills = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    skills.add(rs.getString(1));
                }
            }
        }
        return skills;
    }
}
