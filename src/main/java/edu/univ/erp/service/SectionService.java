package edu.univ.erp.service;

import edu.univ.erp.access.AccessControl;
import edu.univ.erp.access.MaintenanceChecker;
import edu.univ.erp.data.SectionOps;
import edu.univ.erp.domain.Section;
import edu.univ.erp.util.MessageUtil;
import java.sql.SQLException;
import java.util.List;

public class SectionService {

    private SectionOps sectionOps;

    public SectionService() {
        this.sectionOps = new SectionOps();
    }


    public Integer getSectionIdForCourse(String courseCode) {
        try {
            return sectionOps.getFirstSectionIdByCourseCode(courseCode);
        } catch (Exception e) {
            return null;
        }
    }

    public List<Section> getSectionsForCourse(String code) throws SQLException {
        return sectionOps.getSectionsForCourse(code);
    }

    public List<Section> getAllSections() {
        try {
            return sectionOps.getAllSections();
        } catch (SQLException e) {
            MessageUtil.error("Error loading sections: " + e.getMessage());
            return List.of();
        }
    }

    public List<Section> getInstructorSections(int instructorId) {
        try {
            return sectionOps.getSectionsByInstructor(instructorId);
        } catch (SQLException e) {
            MessageUtil.error("Error loading sections: " + e.getMessage());
            return List.of();
        }
    }

    public String getCourseNameBySection(int sectionId) {
        try {
            return sectionOps.getCourseNameBySection(sectionId);
        } catch (Exception e) {
            return "Unknown";
        }
    }

    public int getCapacity(int sectionId) throws SQLException {
        return sectionOps.getCapacity(sectionId);
    }

    public Section getSectionById(int id) {
        try {
            return new SectionOps().findById(id);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean updateSection(int sectionId, String dayTime, String room, int capacity) {
        if (!AccessControl.requireAdmin() || !MaintenanceChecker.canWrite()) return false;
        try {
            return sectionOps.updateSection(sectionId, dayTime, room, capacity);
        } catch (Exception e) {
            MessageUtil.error(e.getMessage());
            return false;
        }
    }


}
