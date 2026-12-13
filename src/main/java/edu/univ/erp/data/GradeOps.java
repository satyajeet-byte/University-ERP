package edu.univ.erp.data;

import edu.univ.erp.domain.Grade;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GradeOps {
    public void addOrUpdateGrade(int enrollmentId, String component, double score) throws SQLException {
        try (Connection conn = DatabaseConnection.getErpConnection()) {
            addOrUpdateGrade(conn, enrollmentId, component, score);
        }
    }

    private void addOrUpdateGrade(Connection conn, int enrollmentId, String component, double score) throws SQLException {
        String sql = "INSERT INTO grades (enrollment_id, component, score) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE score = VALUES(score)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, enrollmentId);
            stmt.setString(2, component);
            stmt.setDouble(3, score);
            stmt.executeUpdate();
        }
    }

    public List<Grade> getGradesByEnrollment(int enrollmentId) throws SQLException {
        List<Grade> list = new ArrayList<>();
        String sql = "SELECT * FROM grades WHERE enrollment_id = ?";

        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, enrollmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Grade g = new Grade();
                    g.setGradeId(rs.getInt("grade_id"));
                    g.setEnrollmentId(rs.getInt("enrollment_id"));
                    g.setComponent(rs.getString("component"));
                    g.setScore(rs.getDouble("score"));
                    g.setFinalGrade(rs.getString("final_grade"));
                    list.add(g);
                }
            }
        }
        return list;
    }

    public void updateFinalGrade(int enrollmentId, String finalGrade) throws SQLException {
        try (Connection conn = DatabaseConnection.getErpConnection()) {
            updateFinalGrade(conn, enrollmentId, finalGrade);
        }
    }

    private void updateFinalGrade(Connection conn, int enrollmentId, String finalGrade) throws SQLException {
        String sql = "INSERT INTO grades (enrollment_id, component, final_grade) VALUES (?, 'FINAL', ?) ON DUPLICATE KEY UPDATE final_grade = VALUES(final_grade)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, enrollmentId);
            stmt.setString(2, finalGrade);
            stmt.executeUpdate();
        }
    }

    public void saveGrades(int instructorId, int enrollmentId, double quiz, double assignment,
                           double midsem, double endsem, String finalGrade) throws SQLException {
        ErpTransaction.run(conn -> {
            SettingsOps.requireWritesEnabled(conn);
            String sql = "SELECT e.enrollment_id FROM enrollments e JOIN sections s "
                    + "ON s.section_id = e.section_id WHERE e.enrollment_id = ? AND s.instructor_id = ? FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, enrollmentId);
                ps.setInt(2, instructorId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new SQLException("This enrollment is outside your assigned sections.");
                }
            }
            addOrUpdateGrade(conn, enrollmentId, "QUIZ", quiz);
            addOrUpdateGrade(conn, enrollmentId, "ASSIGNMENT", assignment);
            addOrUpdateGrade(conn, enrollmentId, "MIDSEM", midsem);
            addOrUpdateGrade(conn, enrollmentId, "ENDSEM", endsem);
            updateFinalGrade(conn, enrollmentId, finalGrade);
        });
    }

    public static class ClassStats {
        public double avgQuiz;
        public double avgAssignment;
        public double avgMidsem;
        public double avgEndsem;
    }

    private static double readAverage(ResultSet rs, String column) throws SQLException {
        double value = rs.getDouble(column);
        return rs.wasNull() ? Double.NaN : value;
    }

    public ClassStats getClassStats(int sectionId) throws SQLException {
        String sql = """ 
                     SELECT 
                     AVG(CASE WHEN g.component = 'QUIZ' THEN g.score END) AS avg_quiz,
                     AVG(CASE WHEN g.component = 'ASSIGNMENT' THEN g.score END) AS avg_assignment,
                     AVG(CASE WHEN g.component = 'MIDSEM' THEN g.score END) AS avg_midsem,
                     AVG(CASE WHEN g.component = 'ENDSEM' THEN g.score END) AS avg_endsem,
                     AVG(CASE WHEN g.component IN ('QUIZ','ASSIGNMENT','MIDSEM','ENDSEM') 
                     THEN g.score END) AS avg_total
                     FROM grades g
                     JOIN enrollments e ON g.enrollment_id = e.enrollment_id
                     WHERE e.section_id = ? """;

        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            ClassStats stats = new ClassStats();

            if (rs.next()) {
                stats.avgQuiz = readAverage(rs, "avg_quiz");
                stats.avgAssignment = readAverage(rs, "avg_assignment");
                stats.avgMidsem = readAverage(rs, "avg_midsem");
                stats.avgEndsem = readAverage(rs, "avg_endsem");
            }
            return stats;
        }
    }
}
