package edu.univ.erp.data;

import edu.univ.erp.domain.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentOps {

    public void addStudent(Student student) throws SQLException {
        try (Connection conn = DatabaseConnection.getErpConnection()) {
            addStudent(conn, student.getUserID(), student);
        }
    }

    public void addStudent(Connection conn, int userId, Student student) throws SQLException {
        String sql = "INSERT INTO students (user_id, roll_no, program, year) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, student.getRollNo());
            stmt.setString(3, student.getProgram());
            stmt.setInt(4, student.getYear());
            stmt.executeUpdate();
        }
    }

    public List<String> getStudentDisplayList() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT u.user_id, u.username FROM users_auth.users u JOIN univ_erp.students s ON u.user_id = s.user_id";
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

    public int getStudentIdFromDisplay(String display) {
        int start = display.indexOf("ID=") + 3;
        int end = display.indexOf(")");
        return Integer.parseInt(display.substring(start, end));
    }
}
