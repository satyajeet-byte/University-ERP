package edu.univ.erp.ui;

import edu.univ.erp.data.CourseOps;
import edu.univ.erp.data.InstructorOps;
import edu.univ.erp.data.SectionOps;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.Instructor;
import edu.univ.erp.domain.Section;
import edu.univ.erp.util.MessageUtil;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AdminAssignInstructorDialog extends JDialog {

    private JComboBox<String> courseBox;
    private JComboBox<String> instructorBox;

    private JTextField dayField, roomField, capacityField, semesterField, yearField;

    private CourseOps courseOps;
    private InstructorOps instructorOps;
    private SectionOps sectionOps;

    public AdminAssignInstructorDialog() {
        this(null);
    }

    public AdminAssignInstructorDialog(JFrame owner) {
        super(owner, true);

        courseOps = new CourseOps();
        instructorOps = new InstructorOps();
        sectionOps = new SectionOps();

        setTitle("Create Section & Assign Instructor");
        setSize(500, 400);
        setLocationRelativeTo(owner);
        setLayout(new GridLayout(8, 2, 10, 10));

        courseBox = new JComboBox<>();
        instructorBox = new JComboBox<>();

        loadDropdowns();

        dayField = new JTextField();
        roomField = new JTextField();
        capacityField = new JTextField();
        semesterField = new JTextField();
        yearField = new JTextField();

        add(new JLabel("Course:"));
        add(courseBox);

        add(new JLabel("Instructor:"));
        add(instructorBox);

        add(new JLabel("Day/Time:"));
        add(dayField);

        add(new JLabel("Room:"));
        add(roomField);

        add(new JLabel("Capacity:"));
        add(capacityField);

        add(new JLabel("Semester:"));
        add(semesterField);

        add(new JLabel("Year:"));
        add(yearField);

        JButton saveBtn = new JButton("Create Section");
        saveBtn.addActionListener(e -> saveSection());
        add(saveBtn);
    }

    private void loadDropdowns() {
        try {
            List<Course> courses = courseOps.getAllCourses();
            for (Course c : courses) {
                courseBox.addItem(c.getCode());
            }

            List<Instructor> instructors = instructorOps.getAllInstructorsWithUsername();
            for (Instructor i : instructors) {
                instructorBox.addItem(i.getUsername() + " (ID=" + i.getUserId() + ")");
            }

        } catch (Exception ex) {
            MessageUtil.error("Failed to load dropdowns: " + ex.getMessage());
        }
    }

    private void saveSection() {
        try {
            String courseCode = (String) courseBox.getSelectedItem();

            String selectedInstr = (String) instructorBox.getSelectedItem();
            int instructorId = Integer.parseInt(
                    selectedInstr.substring(selectedInstr.indexOf("ID=") + 3, selectedInstr.indexOf(")"))
            );

            instructorOps.ensureInstructorExists(instructorId);

            String day = dayField.getText();
            String room = roomField.getText();
            int capacity = Integer.parseInt(capacityField.getText());
            String sem = semesterField.getText();
            int yr = Integer.parseInt(yearField.getText());

            Section section = new Section();
            section.setCourseId(courseCode);
            section.setInstructorId(instructorId);
            section.setDayTime(day);
            section.setRoom(room);
            section.setCapacity(capacity);
            section.setSemester(sem);
            section.setYear(yr);

            sectionOps.addSection(section);
            MessageUtil.success("Section created and instructor assigned successfully!");

            dispose();

        } catch (Exception ex) {
            MessageUtil.error("Error creating section: " + ex.getMessage());
        }
    }
}
