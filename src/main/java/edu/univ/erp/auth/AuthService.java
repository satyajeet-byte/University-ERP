package edu.univ.erp.auth;

import edu.univ.erp.data.DatabaseConnection;

import java.sql.*;

public class AuthService {

    public String login(String username, String password) throws Exception {
        String sql = "SELECT user_id, username, role, password_hash, status FROM users WHERE username = ?";

        try (Connection c = DatabaseConnection.getAuthConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                throw new Exception("Invalid username or password.");
            }

            int uid = rs.getInt("user_id");
            String dbHash = rs.getString("password_hash");
            String dbRole = rs.getString("role");

            if (!"active".equalsIgnoreCase(rs.getString("status")) || !PasswordHasher.verify(password, dbHash))
                throw new Exception("Invalid username or password.");

            if ("Student".equals(dbRole)) {
                ensureStudentExists(uid);
            }
            if ("Instructor".equals(dbRole)) {
                ensureInstructorExists(uid);
            }

            SessionManager.startSession(uid, username, dbRole);
            return dbRole;
        }
    }

    private void ensureStudentExists (int userId) throws SQLException {
        try (Connection c = DatabaseConnection.getErpConnection()) {

            PreparedStatement check = c.prepareStatement("SELECT 1 FROM students WHERE user_id = ?");
            check.setInt(1, userId);
            ResultSet rs = check.executeQuery();

            if (!rs.next()) {
                PreparedStatement ps = c.prepareStatement("INSERT INTO students (user_id, roll_no, program, year) VALUES (?, ?, ?, ?)");
                ps.setInt(1, userId);
                ps.setString(2, "STU" + userId);
                ps.setString(3, "Undergraduate Program");
                ps.setInt(4, 2024);
                ps.executeUpdate();
                System.out.println("[ERP] Created missing student profile for user_id=" + userId);
            }

        }
    }

    private void ensureInstructorExists(int userId) throws SQLException {
        try (Connection c = DatabaseConnection.getErpConnection()) {
            PreparedStatement check = c.prepareStatement("SELECT 1 FROM instructors WHERE user_id = ?");
            check.setInt(1, userId);
            ResultSet rs = check.executeQuery();

            if (!rs.next()) {
                PreparedStatement ps = c.prepareStatement("INSERT INTO instructors (user_id, department) VALUES (?, ?)");
                ps.setInt(1, userId);
                ps.setString(2, "General Department");
                ps.executeUpdate();
                System.out.println("[ERP] Created missing instructor profile for user_id=" + userId);
            }

        }
    }
}