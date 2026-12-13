package edu.univ.erp.data;

import edu.univ.erp.domain.Course;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseOps {

    public List<Course> getAllCourses() throws SQLException {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT code, title, credits FROM courses ORDER BY code";
        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Course course = new Course(rs.getString("code"), rs.getString("title"), rs.getInt("credits"));
                courses.add(course);
            }
        }
        return courses;
    }

    public List<Course> getCourseCatalog() throws SQLException {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT code, title, credits, capacity, instructor_name FROM courses ORDER BY code";
        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Course course = new Course(rs.getString("code"), rs.getString("title"), rs.getInt("credits"), rs.getInt("capacity"), rs.getString("instructor_name"));
                courses.add(course);
            }
        }
        return courses;
    }

    public void addCourse(Course course) throws SQLException {
        String sql = "INSERT INTO courses (course_id, code, title, credits) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, course.getCode());
            stmt.setString(2, course.getCode());
            stmt.setString(3, course.getTitle());
            stmt.setInt(4, course.getCredits());
            stmt.executeUpdate();
        }
    }

    public boolean updateCourse(String code, String title, int credits) throws SQLException {
        String sql = "UPDATE courses SET title = ?, credits = ? WHERE code = ?";
        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, title);
            stmt.setInt(2, credits);
            stmt.setString(3, code);
            return stmt.executeUpdate() > 0;
        }
    }
}