package edu.univ.erp.ui;

import edu.univ.erp.access.MaintenanceChecker;
import edu.univ.erp.auth.SessionManager;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.Enrollments;
import edu.univ.erp.domain.Section;
import edu.univ.erp.service.CourseService;
import edu.univ.erp.service.GradeService;
import edu.univ.erp.service.SectionService;
import edu.univ.erp.service.EnrollmentService;
import edu.univ.erp.util.MessageUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentDashboard extends JFrame {
    private CourseService courseService;
    private EnrollmentService enrollmentService;
    private JTabbedPane tabbedPane;
    private JTable courseTable, enrollmentTable;
    private SectionService sectionService;
    private DefaultTableModel gradesModel;
    private DefaultTableModel timetableModel;

    public StudentDashboard() {
        courseService = new CourseService();
        enrollmentService = new EnrollmentService();
        sectionService = new SectionService();
        initializeUI();
        loadData();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    private void initializeUI() {
        setTitle("Student Dashboard - University ERP");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel welcomeLabel = new JLabel("Welcome, Student " + SessionManager.getUsername());
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());
        headerPanel.add(logoutButton, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        if (MaintenanceChecker.isMaintenanceOn()) {
            JLabel maintenanceLabel = new JLabel("MAINTENANCE MODE - View Only", JLabel.CENTER);
            maintenanceLabel.setForeground(Color.RED);
            maintenanceLabel.setFont(new Font("Arial", Font.BOLD, 12));
            maintenanceLabel.setOpaque(true);
            maintenanceLabel.setBackground(Color.YELLOW);
            mainPanel.add(maintenanceLabel, BorderLayout.SOUTH);
        }

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Course Catalog", createCourseCatalogPanel());
        tabbedPane.addTab("My Enrollments", createEnrollmentsPanel());
        tabbedPane.addTab("Grades", createGradesPanel());
        tabbedPane.addTab("Timetable", createTimetablePanel());

        tabbedPane.addChangeListener(e -> {
            switch (tabbedPane.getSelectedIndex()) {
                case 2 -> loadStudentGrades(gradesModel);
                case 3 -> loadTimetable(timetableModel);
            }
        });
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel createCourseCatalogPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"Course Code", "Title", "Credits", "Capacity", "Instructor", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5;
            }
        };
        courseTable = new JTable(model);

        courseTable.getColumnModel().getColumn(0).setPreferredWidth(100); // Code
        courseTable.getColumnModel().getColumn(1).setPreferredWidth(250); // Title
        courseTable.getColumnModel().getColumn(2).setPreferredWidth(60);  // Credits
        courseTable.getColumnModel().getColumn(3).setPreferredWidth(80);  // Capacity
        courseTable.getColumnModel().getColumn(4).setPreferredWidth(150); // Instructor

        JScrollPane scrollPane = new JScrollPane(courseTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton refreshButton = new JButton("Refresh Catalog");
        refreshButton.addActionListener(e -> loadCourseCatalog());
        buttonPanel.add(refreshButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }


    private JPanel createEnrollmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"Enrollment ID", "Section ID", "Status", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3;
            }
        };
        enrollmentTable = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(enrollmentTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh Enrollments");
        refreshButton.addActionListener(e -> loadEnrollments());
        panel.add(refreshButton, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createGradesPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"Course", "Quiz", "Assignment", "Mid-Sem", "End-Sem", "Final Grade"};
        gradesModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(gradesModel);
        table.setDefaultEditor(Object.class, null);

        JScrollPane scroll = new JScrollPane(table);
        panel.add(scroll, BorderLayout.CENTER);

        JButton refresh = new JButton("Refresh Grades");
        refresh.addActionListener(e -> loadStudentGrades(gradesModel));
        panel.add(refresh, BorderLayout.SOUTH);

        return panel;
    }

    private void loadData() {
        loadCourseCatalog();
        loadEnrollments();
    }

    private void loadCourseCatalog() {
        DefaultTableModel model = (DefaultTableModel) courseTable.getModel();
        model.setRowCount(0);

        List<Course> courses = courseService.getCourseCatalog();
        for (Course course : courses) {
            model.addRow(new Object[]{
                    course.getCode(),
                    course.getTitle(),
                    course.getCredits(),
                    course.getCapacity() == 0 ? "N/A" : course.getCapacity(),
                    course.getInstructor() == null ? "Not Assigned" : course.getInstructor(),
                    "Enroll"
            });
        }

        courseTable.getColumn("Action").setCellRenderer(new ButtonRenderer());
        courseTable.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox(), "Enroll", row -> enrollInCourse(row)));
    }

    private void loadEnrollments() {
        DefaultTableModel model = (DefaultTableModel) enrollmentTable.getModel();
        model.setRowCount(0);

        List<Enrollments> enrollments = enrollmentService.getStudentEnrollments();
        for (Enrollments enrollment : enrollments) {
            model.addRow(new Object[]{
                    enrollment.getEnrollmentId(),
                    enrollment.getSectionId(),
                    enrollment.getStatus(),
                    "Drop"
            });
        }

        enrollmentTable.getColumn("Action").setCellRenderer(new ButtonRenderer());
        enrollmentTable.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox(), "Drop",
                row -> dropEnrollment(row)));
    }

    private void enrollInCourse(int row) {
        String courseCode = (String) courseTable.getValueAt(row, 0);
        List<Section> sections;
        try {
            sections = sectionService.getSectionsForCourse(courseCode);
        } catch (java.sql.SQLException ex) {
            MessageUtil.error("Could not load sections: " + ex.getMessage());
            return;
        }
        if (sections.isEmpty()) {
            MessageUtil.error("No available sections for this course.");
            return;
        }
        int sectionId = sections.get(0).getSectionId();
        if (sections.size() > 1) {
            String[] choices = new String[sections.size()];
            for (int i = 0; i < sections.size(); i++) {
                Section s = sections.get(i);
                choices[i] = "Section " + s.getSectionId() + " | " + s.getDayTime() + " | " + s.getRoom();
            }
            Object choice = JOptionPane.showInputDialog(this, "Select a section for " + courseCode,
                    "Enroll", JOptionPane.QUESTION_MESSAGE, null, choices, choices[0]);
            if (choice == null) return;
            sectionId = sections.get(java.util.Arrays.asList(choices).indexOf(choice)).getSectionId();
        }
        boolean success = enrollmentService.enrollInSection(sectionId);
        if (success) {
            loadEnrollments();
        }
    }

    private void dropEnrollment(int row) {
        int enrollmentId = (Integer) enrollmentTable.getValueAt(row, 0);
        boolean success = enrollmentService.dropEnrollment(enrollmentId);
        if (success) {
            loadEnrollments();
        }
    }

    private void loadStudentGrades(DefaultTableModel model) {
        model.setRowCount(0);
        List<Enrollments> enrollments = enrollmentService.getStudentEnrollments();
        GradeService gradeService = new GradeService();

        for (Enrollments e : enrollments) {
            var grades = gradeService.getGrades(e.getEnrollmentId());
            double quiz = -1, assignment = -1, mid = -1, end = -1;

            String finalGrade = "-";
            if (grades != null) {
                for (var g : grades) {
                    switch (g.getComponent().toUpperCase()) {
                        case "QUIZ" -> quiz = g.getScore();
                        case "ASSIGNMENT" -> assignment = g.getScore();
                        case "MIDSEM" -> mid = g.getScore();
                        case "ENDSEM" -> end = g.getScore();
                        case "FINAL" -> finalGrade = g.getFinalGrade();
                    }
                }
            }

            String courseName = sectionService.getCourseNameBySection(e.getSectionId());
            model.addRow(new Object[]{
                    e.getSectionId() + " - " + courseName,
                    quiz == -1 ? "-" : quiz,
                    assignment == -1 ? "-" : assignment,
                    mid == -1 ? "-" : mid,
                    end == -1 ? "-" : end,
                    finalGrade
            });
        }
    }

    private void loadTimetable(DefaultTableModel model) {
        model.setRowCount(0);
        List<Enrollments> enrollments = enrollmentService.getStudentEnrollments();
        for (Enrollments e : enrollments) {
            Section sec = sectionService.getSectionById(e.getSectionId());
            if (sec != null) {
                model.addRow(new Object[]{
                        sec.getCourseId(),
                        sec.getDayTime(),
                        sec.getRoom()
                });
            }
        }
    }

    private JPanel createTimetablePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] cols = {"Course", "Day/Time", "Room"};
        timetableModel = new DefaultTableModel(cols, 0);
        JTable table = new JTable(timetableModel);
        table.setDefaultEditor(Object.class, null);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refresh = new JButton("Refresh Timetable");
        refresh.addActionListener(e -> loadTimetable(timetableModel));
        panel.add(refresh, BorderLayout.SOUTH);

        return panel;
    }


    private void logout() {
        SessionManager.clear();
        new LoginWindow().setVisible(true);
        dispose();
    }
}