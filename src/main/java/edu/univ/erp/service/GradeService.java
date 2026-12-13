package edu.univ.erp.service;

import edu.univ.erp.auth.SessionManager;
import edu.univ.erp.util.MessageUtil;
import java.sql.SQLException;
import edu.univ.erp.data.GradeOps;
import edu.univ.erp.domain.Grade;

import java.util.List;

public class GradeService {
    private GradeOps gradeOps;

    public GradeService() {
        gradeOps = new GradeOps();
    }

    public String saveGrades(int enrollmentId, double quiz, double assignment,
                             double midsem, double endsem) throws SQLException {
        if (!"Instructor".equals(SessionManager.getRole())) {
            throw new SQLException("Only instructors can save grades.");
        }
        checkScore("Quiz", quiz, 10);
        checkScore("Assignment", assignment, 20);
        checkScore("Mid-sem", midsem, 30);
        checkScore("End-sem", endsem, 40);
        String grade = convertScoreToGrade(quiz + assignment + midsem + endsem);
        gradeOps.saveGrades(SessionManager.getUserId(), enrollmentId, quiz, assignment, midsem, endsem, grade);
        return grade;
    }

    private void checkScore(String component, double score, int maximum) {
        if (!Double.isFinite(score) || score < 0 || score > maximum) {
            throw new IllegalArgumentException(component + " must be between 0 and " + maximum + ".");
        }
    }

    private String convertScoreToGrade(double score) {
        if (score >= 90) return "A+";
        if (score >= 80) return "A";
        if (score >= 70) return "B";
        if (score >= 60) return "C";
        if (score >= 50) return "D";
        return "F";
    }

    public List<Grade> getGrades(int enrollmentId) {
        try {
            return gradeOps.getGradesByEnrollment(enrollmentId);
        } catch (SQLException e) {
            MessageUtil.error("Error loading grades: " + e.getMessage());
        }
        return List.of();
    }
}
