package edu.univ.erp.service;

import edu.univ.erp.access.AccessControl;
import edu.univ.erp.auth.SessionManager;
import edu.univ.erp.data.EnrollmentOps;
import edu.univ.erp.domain.Enrollments;
import edu.univ.erp.util.MessageUtil;
import java.sql.SQLException;
import java.util.List;

public class EnrollmentService {

    private EnrollmentOps enrollmentOps;

    public EnrollmentService() {
        this.enrollmentOps = new EnrollmentOps();
    }

    public boolean enrollInSection(int sectionId) {
        if (!AccessControl.requireStudent()) return false;

        int studentId = SessionManager.getUserId();
        try {
            enrollmentOps.enrollStudent(studentId, sectionId);
            MessageUtil.success("Successfully enrolled!");
            return true;

        } catch (SQLException e) {
            MessageUtil.error("Error enrolling: " + e.getMessage());
            return false;
        }
    }

    public boolean dropEnrollment(int enrollmentId) {
        if (!AccessControl.requireStudent()) return false;

        try {
            boolean success = enrollmentOps.dropEnrollment(enrollmentId, SessionManager.getUserId());
            if (success) {
                MessageUtil.success("Successfully dropped section!");
            } else {
                MessageUtil.error("Failed to drop section");
            }
            return success;
        } catch (SQLException e) {
            MessageUtil.error("Error dropping section: " + e.getMessage());
            return false;
        }
    }

    public List<Enrollments> getStudentEnrollments() {
        if (!AccessControl.requireStudent()) return List.of();

        int studentId = SessionManager.getUserId();
        try {
            return enrollmentOps.getEnrollmentsByStudent(studentId);
        } catch (SQLException e) {
            MessageUtil.error("Error loading enrollments: " + e.getMessage());
            return List.of();
        }
    }

    public boolean enrollStudentAdmin(int studentId, int sectionId) {
        if (!AccessControl.requireAdmin()) return false;
        try {
            boolean enrolled = enrollmentOps.enrollStudentAdmin(studentId, sectionId);
            if (enrolled) {
                MessageUtil.success("Student enrolled successfully!");
            }
            return enrolled;
        } catch (Exception ex) {
            MessageUtil.error(ex.getMessage());
            return false;
        }
    }



}
