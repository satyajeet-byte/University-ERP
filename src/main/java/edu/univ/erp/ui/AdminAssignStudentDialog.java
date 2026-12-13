package edu.univ.erp.ui;

import edu.univ.erp.data.SectionOps;
import edu.univ.erp.data.StudentOps;
import edu.univ.erp.domain.Section;
import edu.univ.erp.util.MessageUtil;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AdminAssignStudentDialog extends JDialog {

    private JComboBox<String> studentBox;
    private JComboBox<String> sectionBox;

    private StudentOps studentOps;
    private SectionOps sectionOps;

    public AdminAssignStudentDialog() {
        this(null);
    }

    public AdminAssignStudentDialog(JFrame owner) {
        super(owner, true);
        studentOps = new StudentOps();
        sectionOps = new SectionOps();

        setTitle("Assign Student to Section");
        setSize(400, 250);
        setLayout(new GridLayout(4, 2, 10, 10));
        setLocationRelativeTo(owner);

        studentBox = new JComboBox<>();
        sectionBox = new JComboBox<>();

        loadDropdowns();

        add(new JLabel("Student:"));
        add(studentBox);

        add(new JLabel("Section:"));
        add(sectionBox);

        JButton saveBtn = new JButton("Assign");
        saveBtn.addActionListener(e -> assignStudent());
        add(saveBtn);
    }

    private void loadDropdowns() {
        try {
            List<String> students = studentOps.getStudentDisplayList();
            for (String s : students) {
                studentBox.addItem(s);
            }

            List<Section> sections = sectionOps.getAllSections();
            for (Section sec : sections) {
                sectionBox.addItem(sec.getCourseId() + " | Sec: " + sec.getSectionId());
            }

        } catch (Exception e) {
            MessageUtil.error("Failed loading dropdowns: " + e.getMessage());
        }
    }

    private void assignStudent() {
        try {
            String studentDisplay = (String) studentBox.getSelectedItem();
            int studentId = studentOps.getStudentIdFromDisplay(studentDisplay);

            String secDisplay = (String) sectionBox.getSelectedItem();
            int sectionId = Integer.parseInt(secDisplay.substring(secDisplay.lastIndexOf(":") + 1).trim());

            boolean success = new edu.univ.erp.service.EnrollmentService().enrollStudentAdmin(studentId, sectionId);

            if (success) {
                dispose();
            }

        } catch (Exception e) {
            MessageUtil.error("Error: " + e.getMessage());
        }
    }
}
