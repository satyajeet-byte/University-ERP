package edu.univ.erp.ui;

import edu.univ.erp.data.EnrollmentOps;
import edu.univ.erp.data.GradeOps;
import edu.univ.erp.domain.Enrollments;
import edu.univ.erp.service.GradeService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class InstructorGradeDialog extends JDialog {

    private JTable table;
    private int sectionId;
    private EnrollmentOps enrollmentOps;
    private GradeService gradeService;
    private JLabel statsLabel;

    public InstructorGradeDialog(int sectionId) {
        this(null, sectionId);
    }

    public InstructorGradeDialog(JFrame owner, int sectionId) {
        super(owner, true);
        this.sectionId = sectionId;
        this.enrollmentOps = new EnrollmentOps();
        this.gradeService = new GradeService();

        setTitle("Manage Grades - Section " + sectionId);
        setSize(900, 400);
        setLocationRelativeTo(owner);

        String[] columns = {"Enroll ID", "Student ID", "Quiz (10%)", "Assignment (20%)",
                "Mid-Sem (30%)", "End-Sem (40%)", "Save"};

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 2;
            }
        };
        table = new JTable(model);

        loadStudents();

        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        table.getColumn("Save").setCellRenderer(new ButtonRenderer());
        table.getColumn("Save").setCellEditor(
                new ButtonEditor(new JCheckBox(), "Save", row -> saveGrades(row)));
    }

    private void loadStudents() {
        try {
            List<Enrollments> list = enrollmentOps.getEnrollmentsBySection(sectionId);
            DefaultTableModel model = (DefaultTableModel) table.getModel();

            GradeOps gradeOps = new GradeOps();

            for (Enrollments e : list) {
                String quiz = "";
                String assignment = "";
                String mid = "";
                String end = "";

                var grades = gradeOps.getGradesByEnrollment(e.getEnrollmentId());
                for (var g : grades) {
                    switch (g.getComponent().toUpperCase()) {
                        case "QUIZ" -> quiz = String.valueOf(g.getScore());
                        case "ASSIGNMENT" -> assignment = String.valueOf(g.getScore());
                        case "MIDSEM" -> mid = String.valueOf(g.getScore());
                        case "ENDSEM" -> end = String.valueOf(g.getScore());
                    }
                }
                model.addRow(new Object[]{e.getEnrollmentId(), e.getStudentId(), quiz, assignment, mid, end, "Save"});
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void saveGrades(int row) {
        int enrollmentId = (int) table.getValueAt(row, 0);

        try {
            double quiz = Double.parseDouble(table.getValueAt(row, 2).toString());
            double assignment = Double.parseDouble(table.getValueAt(row, 3).toString());
            double mid = Double.parseDouble(table.getValueAt(row, 4).toString());
            double end = Double.parseDouble(table.getValueAt(row, 5).toString());

            String grade = gradeService.saveGrades(enrollmentId, quiz, assignment, mid, end);
            double finalScore = quiz + assignment + mid + end;
            JOptionPane.showMessageDialog(this, "Grades saved:\nWeighted Score = " + finalScore + "\nFinal Grade = " + grade);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a number for each component.");
        } catch (IllegalArgumentException | java.sql.SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Grades could not be saved", JOptionPane.ERROR_MESSAGE);
        }
    }
}
