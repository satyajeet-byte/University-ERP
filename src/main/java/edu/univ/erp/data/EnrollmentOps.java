package edu.univ.erp.data;

import edu.univ.erp.domain.Enrollments;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentOps {

    public boolean enrollStudent(int studentId, int sectionId) throws SQLException {
        return enroll(studentId, sectionId, false);
    }

    public boolean enrollStudentAdmin(int studentId, int sectionId) throws SQLException {
        return enroll(studentId, sectionId, true);
    }

    private boolean enroll(int studentId, int sectionId, boolean admin) throws SQLException {
        ErpTransaction.run(conn -> {
            if (!admin) SettingsOps.requireWritesEnabled(conn);
            // All enrollment paths lock the same section before checking seat availability.
            String lock = "SELECT capacity FROM sections WHERE section_id = ? FOR UPDATE";
            int capacity;
            try (PreparedStatement ps = conn.prepareStatement(lock)) {
                ps.setInt(1, sectionId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new SQLException("Section does not exist.");
                    capacity = rs.getInt(1);
                }
            }
            String count = "SELECT COUNT(*), COUNT(CASE WHEN student_id = ? THEN 1 END) "
                    + "FROM enrollments WHERE section_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(count)) {
                ps.setInt(1, studentId);
                ps.setInt(2, sectionId);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    if (rs.getInt(2) > 0) throw new SQLException("Already enrolled in this section.");
                    if (rs.getInt(1) >= capacity) throw new SQLException("Section is full.");
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO enrollments (student_id, section_id) VALUES (?, ?)")) {
                ps.setInt(1, studentId);
                ps.setInt(2, sectionId);
                ps.executeUpdate();
            }
        });
        return true;
    }

    public boolean dropEnrollment(int enrollmentId, int studentId) throws SQLException {
        ErpTransaction.run(conn -> {
            SettingsOps.requireWritesEnabled(conn);
            String sql = "DELETE FROM enrollments WHERE enrollment_id = ? AND student_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, enrollmentId);
                ps.setInt(2, studentId);
                if (ps.executeUpdate() == 0) throw new SQLException("Enrollment not found for this student.");
            } catch (SQLException e) {
                if (e.getErrorCode() == 1451) throw new SQLException("This enrollment has grades and cannot be dropped.", e);
                throw e;
            }
        });
        return true;
    }

    public List<Enrollments> getEnrollmentsByStudent(int studentId) throws SQLException {
        List<Enrollments> enrollments = new ArrayList<>();
        String sql = """
                    SELECT e.enrollment_id, e.student_id, e.section_id, e.status,
                    c.code, c.title, s.day_time, s.room
                    FROM enrollments e
                    JOIN sections s ON e.section_id = s.section_id
                    JOIN courses c ON s.course_id = c.course_id
                    WHERE e.student_id = ?
                    """;

        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Enrollments enrollment = new Enrollments(
                            rs.getInt("enrollment_id"),
                            rs.getInt("student_id"),
                            rs.getInt("section_id"),
                            rs.getString("status")
                    );
                    enrollments.add(enrollment);
                }
            }
        }
        return enrollments;
    }

    public int getEnrollmentCount(int sectionId) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM enrollments WHERE section_id = ?";

        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count");
                }
            }
        }
        return 0;
    }

    public List<Enrollments> getEnrollmentsBySection(int sectionId) throws Exception {
        List<Enrollments> list = new ArrayList<>();
        String sql = "SELECT enrollment_id, student_id, section_id, status FROM enrollments WHERE section_id = ?";

        try (Connection c = DatabaseConnection.getErpConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, sectionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Enrollments e = new Enrollments();
                    e.setEnrollmentId(rs.getInt("enrollment_id"));
                    e.setStudentId(rs.getInt("student_id"));
                    e.setSectionId(rs.getInt("section_id"));
                    e.setStatus(rs.getString("status"));
                    list.add(e);
                }
            }
        }
        return list;
    }
}
