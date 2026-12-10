package com.codexa.config;

import com.codexa.util.CsvRows;
import com.codexa.util.Passwords;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class SeedData {
    private SeedData() {
    }

    static void seedIfEmpty(Connection conn) throws SQLException, IOException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
            rs.next();
            if (rs.getInt(1) > 0) {
                return;
            }
        }
        boolean previous = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            int meera = user(conn, "Meera Iyer", "meera@codexa.dev", "Recruiter@123", "RECRUITER");
            int arjun = user(conn, "Arjun Desai", "arjun@codexa.dev", "Recruiter@123", "RECRUITER");
            Map<String, Integer> recruiters = new HashMap<>();
            recruiters.put("meera@codexa.dev", meera);
            recruiters.put("arjun@codexa.dev", arjun);

            int ananya = user(conn, "Ananya Rao", "ananya@codexa.dev", "Student@123", "STUDENT");
            profile(conn, ananya, "AI/ML", "Beginner", "Remote", "Jaipur", "Northwind Institute of Technology",
                    "Looking for a first research internship in machine learning.",
                    List.of("Java", "Python", "SQL"));

            int kabir = user(conn, "Kabir Shah", "kabir@codexa.dev", "Student@123", "STUDENT");
            profile(conn, kabir, "Web Development", "Intermediate", "Hybrid", "Bengaluru", "Harbour College of Engineering",
                    "I build interfaces and want a product internship next semester.",
                    List.of("JavaScript", "React", "HTML", "CSS"));

            int sara = user(conn, "Sara Iqbal", "sara@codexa.dev", "Student@123", "STUDENT");
            profile(conn, sara, "AI/ML", "Intermediate", "Remote", "Delhi", "Riverdale School of Computing",
                    "I have coursework in statistics and want an ML research seat.",
                    List.of("Python", "Machine Learning", "Statistics"));

            loadInternships(conn, recruiters);
            conn.commit();
        } catch (SQLException | IOException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(previous);
        }
    }

    private static void loadInternships(Connection conn, Map<String, Integer> recruiters) throws IOException, SQLException {
        var stream = SeedData.class.getResourceAsStream("/data/internships.csv");
        if (stream == null) {
            throw new IOException("data/internships.csv is missing");
        }
        List<String[]> rows = CsvRows.read(new InputStreamReader(stream, StandardCharsets.UTF_8));
        boolean header = true;
        for (String[] row : rows) {
            if (header) {
                header = false;
                continue;
            }
            if (row.length < 10) {
                continue;
            }
            Integer recruiterId = recruiters.get(row[9].trim().toLowerCase());
            if (recruiterId == null) {
                throw new IOException("Unknown recruiter in dataset: " + row[9]);
            }
            int internshipId = internship(conn, recruiterId, row[0], row[1], row[2], row[4], row[5], row[6],
                    Integer.parseInt(row[7].trim()), row[8]);
            for (String skill : row[3].split("\\|")) {
                if (!skill.isBlank()) {
                    int skillId = Skills.ensure(conn, skill.trim());
                    link(conn, internshipId, skillId);
                }
            }
        }
    }

    private static int user(Connection conn, String name, String email, String password, String role) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users(name, email, password_hash, role) VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, Passwords.hash(password));
            ps.setString(4, role);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static void profile(Connection conn, int studentId, String domain, String experience, String work,
                                String location, String college, String bio, List<String> skills) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO student_profiles(student_id, preferred_domain, experience_level, work_preference, target_location, college, bio) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            ps.setInt(1, studentId);
            ps.setString(2, domain);
            ps.setString(3, experience);
            ps.setString(4, work);
            ps.setString(5, location);
            ps.setString(6, college);
            ps.setString(7, bio);
            ps.executeUpdate();
        }
        Skills.replaceStudent(conn, studentId, skills);
    }

    private static int internship(Connection conn, int recruiterId, String title, String company, String category,
                                  String experience, String work, String city, int stipend, String description) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO internships(recruiter_id, title, company_name, category, experience_level, work_location, city, stipend_amount, description, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, TRUE)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, recruiterId);
            ps.setString(2, title.trim());
            ps.setString(3, company.trim());
            ps.setString(4, category.trim());
            ps.setString(5, experience.trim());
            ps.setString(6, work.trim());
            ps.setString(7, city.trim());
            ps.setInt(8, stipend);
            ps.setString(9, description.trim());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static void link(Connection conn, int internshipId, int skillId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO internship_skills(internship_id, skill_id) VALUES (?, ?)")) {
            ps.setInt(1, internshipId);
            ps.setInt(2, skillId);
            ps.executeUpdate();
        }
    }
}
