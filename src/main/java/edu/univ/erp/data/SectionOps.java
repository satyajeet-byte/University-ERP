package edu.univ.erp.data;

import edu.univ.erp.domain.Section;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SectionOps {

    public Integer getFirstSectionIdByCourseCode(String courseCode) throws SQLException {
        String sql = "SELECT s.section_id FROM sections s JOIN courses c ON c.course_id = s.course_id WHERE c.code = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, courseCode);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("section_id");
                }
            }
        }
        return null;
    }

    public List<Section> getSectionsForCourse(String code) throws SQLException {
        String sql = "SELECT s.section_id, s.day_time, s.room FROM sections s "
                + "JOIN courses c ON c.course_id = s.course_id WHERE c.code = ? ORDER BY s.section_id";
        List<Section> sections = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, code);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Section section = new Section();
                    section.setSectionId(rs.getInt("section_id"));
                    section.setDayTime(rs.getString("day_time"));
                    section.setRoom(rs.getString("room"));
                    sections.add(section);
                }
            }
        }
        return sections;
    }

    public List<Section> getAllSections() throws SQLException {
        List<Section> sections = new ArrayList<>();
        String sql = "SELECT s.section_id, s.course_id, s.instructor_id, s.day_time, " +
                "s.room, s.capacity, s.semester, s.year, c.title as course_title " +
                "FROM sections s JOIN courses c ON s.course_id = c.course_id";

        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Section section = new Section(
                        rs.getInt("section_id"),
                        rs.getString("course_id") + " - " + rs.getString("course_title"),
                        rs.getInt("instructor_id"),
                        rs.getString("day_time"),
                        rs.getString("room"),
                        rs.getInt("capacity"),
                        rs.getString("semester"),
                        rs.getInt("year")
                );
                sections.add(section);
            }
        }
        return sections;
    }

    public void addSection(Section section) throws SQLException {
        String sql = "INSERT INTO sections (course_id, instructor_id, day_time, room, capacity, semester, year) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, section.getCourseId());
            ps.setInt(2, section.getInstructorId());
            ps.setString(3, section.getDayTime());
            ps.setString(4, section.getRoom());
            ps.setInt(5, section.getCapacity());
            ps.setString(6, section.getSemester());
            ps.setInt(7, section.getYear());
            ps.executeUpdate();
        }
    }

    public List<Section> getSectionsByInstructor(int instructorId) throws SQLException {
        List<Section> list = new ArrayList<>();

        String sql = "SELECT s.section_id, s.course_id, s.day_time, s.room, s.capacity, s.semester, s.year, c.title AS course_title " +
                "FROM sections s JOIN courses c ON s.course_id = c.course_id WHERE s.instructor_id = ?";

        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, instructorId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String fullCourse = rs.getString("course_id") + " - " + rs.getString("course_title");
                    Section sec = new Section(
                            rs.getInt("section_id"),
                            fullCourse,
                            instructorId,
                            rs.getString("day_time"),
                            rs.getString("room"),
                            rs.getInt("capacity"),
                            rs.getString("semester"),
                            rs.getInt("year")
                    );
                    list.add(sec);
                }
            }
        }
        return list;
    }

    public String getCourseNameBySection(int sectionId) throws SQLException {
        String sql = "SELECT c.title FROM sections s JOIN courses c ON s.course_id = c.course_id WHERE s.section_id = ?";

        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("title");
            }
        }
        return "N/A";
    }

    public int getCapacity(int sectionId) throws SQLException {
        String sql = "SELECT capacity FROM sections WHERE section_id = ?";

        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("capacity");
            }
        }
        return 0;
    }

    public Section findById(int sectionId) throws SQLException {
        String sql = "SELECT * FROM sections WHERE section_id = ?";
        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Section s = new Section();
                s.setSectionId(rs.getInt("section_id"));
                s.setCourseId(rs.getString("course_id"));
                s.setInstructorId(rs.getInt("instructor_id"));
                s.setDayTime(rs.getString("day_time"));
                s.setRoom(rs.getString("room"));
                s.setCapacity(rs.getInt("capacity"));
                s.setSemester(rs.getString("semester"));
                s.setYear(rs.getInt("year"));
                return s;
            }
        }
        return null;
    }

    public boolean updateSection(int id, String dayTime, String room, int capacity) throws SQLException {
        String sql = "UPDATE sections SET day_time=?, room=?, capacity=? WHERE section_id=?";
        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, dayTime);
            stmt.setString(2, room);
            stmt.setInt(3, capacity);
            stmt.setInt(4, id);
            return stmt.executeUpdate() > 0;
        }
    }

}