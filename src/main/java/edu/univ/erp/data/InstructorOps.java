package edu.univ.erp.data;

import edu.univ.erp.domain.Instructor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InstructorOps {

    public void addInstructor(Instructor instructor) throws SQLException {
        try (Connection conn = DatabaseConnection.getErpConnection()) {
            addInstructor(conn, instructor.getUserId(), instructor);
        }
    }

    public void addInstructor(Connection conn, int userId, Instructor instructor) throws SQLException {
        String sql = "INSERT INTO instructors (user_id, department) VALUES (?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, instructor.getDepartment());
            stmt.executeUpdate();
        }
    }

    public List<String> getInstructorDisplayList() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT u.user_id, u.username FROM users_auth.users u JOIN univ_erp.instructors i ON u.user_id = i.user_id";

        try (Connection conn = DatabaseConnection.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("user_id");
                String name = rs.getString("username");
                list.add(name + " (ID=" + id + ")");
            }
        }
        return list;
    }

    public List<Instructor> getAllInstructorsWithUsername() throws SQLException {
        List<Instructor> list = new ArrayList<>();
        String sql = """
            SELECT i.user_id, i.department, u.username
            FROM instructors i
            JOIN users_auth.users u ON i.user_id = u.user_id
        """;

        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Instructor inst = new Instructor();
                inst.setUserId(rs.getInt("user_id"));
                inst.setDepartment(rs.getString("department"));
                inst.setUsername(rs.getString("username"));
                list.add(inst);
            }
        }
        return list;
    }


    public int ensureInstructorExists(int userId) throws SQLException {
        String check = "SELECT user_id FROM instructors WHERE user_id = ?";
        String insert = "INSERT INTO instructors (user_id, department) VALUES (?, 'General Department')";

        try (Connection c = DatabaseConnection.getErpConnection()) {

            try (PreparedStatement ps = c.prepareStatement(check)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return userId;
                }
            }

            try (PreparedStatement ps = c.prepareStatement(insert)) {
                ps.setInt(1, userId);
                ps.executeUpdate();
            }

            return userId;
        }
    }

}
