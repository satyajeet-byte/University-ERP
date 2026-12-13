package edu.univ.erp.tests;

import edu.univ.erp.auth.SessionManager;
import edu.univ.erp.service.SectionService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SectionServiceTest {

    @BeforeEach
    void setup() {
        SessionManager.startSession(2, "inst1", "Instructor");
    }

    @Test
    void testGetCourseNameBySection() {
        SectionService service = new SectionService();

        String courseName = service.getCourseNameBySection(1);

        Assertions.assertNotNull(courseName);
        Assertions.assertFalse(courseName.isBlank());
    }
}
