package edu.univ.erp.service;

import edu.univ.erp.access.AccessControl;
import edu.univ.erp.access.MaintenanceChecker;
import edu.univ.erp.data.CourseOps;
import edu.univ.erp.domain.Course;
import edu.univ.erp.util.MessageUtil;
import java.sql.SQLException;
import java.util.List;

public class CourseService {

    private CourseOps courseOps;

    public CourseService() {
        this.courseOps = new CourseOps();
    }

    public List<Course> getAllCourses() {
        try {
            return courseOps.getAllCourses();
        } catch (SQLException e) {
            MessageUtil.error("Error loading courses: " + e.getMessage());
            return List.of();
        }
    }

    public List<Course> getCourseCatalog() {
        try {
            return courseOps.getCourseCatalog();
        } catch (SQLException e) {
            MessageUtil.error("Error loading course catalog: " + e.getMessage());
            return List.of();
        }
    }

    public boolean addCourse(Course course) {
        if (!AccessControl.requireAdmin()) return false;
        if (!MaintenanceChecker.canWrite()) return false;

        if (course.getCode() == null || course.getCode().trim().isEmpty()) {
            MessageUtil.error("Course code is required");
            return false;
        }

        try {
            courseOps.addCourse(course);
            MessageUtil.success("Course added successfully!");
            return true;
        } catch (SQLException e) {
            MessageUtil.error("Error adding course: " + e.getMessage());
            return false;
        }
    }

    public boolean updateCourse(String code, String title, int credits) {
        if (!AccessControl.requireAdmin() || !MaintenanceChecker.canWrite()) return false;
        try {
            return courseOps.updateCourse(code, title, credits);
        } catch (Exception e) {
            MessageUtil.error(e.getMessage());
            return false;
        }
    }

}
