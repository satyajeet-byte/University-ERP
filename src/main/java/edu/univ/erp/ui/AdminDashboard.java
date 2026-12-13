package edu.univ.erp.ui;

import edu.univ.erp.access.MaintenanceChecker;
import edu.univ.erp.auth.SessionManager;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.Instructor;
import edu.univ.erp.domain.Student;
import edu.univ.erp.service.*;
import edu.univ.erp.util.MessageUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JFrame {
    private CourseService courseService;
    private SectionService sectionService;
    private UserService userService;
    private MaintenanceService maintenanceService;
    private JTabbedPane tabbedPane;
    private JTable coursesTable, sectionsTable;
    private JCheckBox maintenanceCheckbox;

    public AdminDashboard() {
        courseService = new CourseService();
        sectionService = new SectionService();
        userService = new UserService();
        maintenanceService = new MaintenanceService();
        initializeUI();
        loadData();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    private void initializeUI() {
        setTitle("Admin Dashboard - University ERP");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel welcomeLabel = new JLabel("Welcome, Admin " + SessionManager.getUsername());
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());
        headerPanel.add(logoutButton, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Course Management", createCourseManagementPanel());
        tabbedPane.addTab("Section Management", createSectionManagementPanel());
        tabbedPane.addTab("System Settings", createSystemSettingsPanel());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel createCourseManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        JTextField codeField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField creditsField = new JTextField();

        formPanel.add(new JLabel("Course Code:"));
        formPanel.add(codeField);
        formPanel.add(new JLabel("Course Title:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Credits:"));
        formPanel.add(creditsField);

        JButton addCourseButton = new JButton("Add Course");
        addCourseButton.addActionListener(e -> {
            String code = codeField.getText();
            String title = titleField.getText();
            String creditsText = creditsField.getText();

            if (code.isEmpty() || title.isEmpty() || creditsText.isEmpty()) {
                MessageUtil.error("Please fill all fields");
                return;
            }

            try {
                int credits = Integer.parseInt(creditsText);
                Course course = new Course(code, title, credits);
                if (courseService.addCourse(course)) {
                    codeField.setText("");
                    titleField.setText("");
                    creditsField.setText("");
                    loadCoursesTable();
                }
            } catch (NumberFormatException ex) {
                MessageUtil.error("Credits must be a number");
            }
        });

        String[] columns = {"Course Code", "Title", "Credits"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        coursesTable = new JTable(model);
        coursesTable.setDefaultEditor(Object.class, null);
        JScrollPane scrollPane = new JScrollPane(coursesTable);

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(addCourseButton);

        JButton editCourseButton = new JButton("Edit Selected Course");
        editCourseButton.addActionListener(e -> openEditCourseDialog());
        buttonPanel.add(editCourseButton);


        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        return panel;
    }

    private void openEditCourseDialog() {
        int selectedRow = coursesTable.getSelectedRow();
        if (selectedRow == -1) {
            MessageUtil.error("Please select a course to edit.");
            return;
        }

        String code = (String) coursesTable.getValueAt(selectedRow, 0);
        String title = (String) coursesTable.getValueAt(selectedRow, 1);
        int credits = (int) coursesTable.getValueAt(selectedRow, 2);

        JTextField titleField = new JTextField(title);
        JTextField creditsField = new JTextField(String.valueOf(credits));

        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.add(new JLabel("Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Credits:"));
        panel.add(creditsField);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Edit Course: " + code, JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                int newCredits = Integer.parseInt(creditsField.getText());
                if (courseService.updateCourse(code, titleField.getText(), newCredits)) {
                    MessageUtil.success("Course updated successfully!");
                    loadCoursesTable();
                } else {
                    MessageUtil.error("Failed to update course.");
                }
            } catch (NumberFormatException ex) {
                MessageUtil.error("Credits must be a number.");
            }
        }
    }

    private JPanel createSectionManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"Section ID", "Course", "Instructor", "Day/Time", "Room", "Capacity"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        sectionsTable = new JTable(model);
        sectionsTable.setDefaultEditor(Object.class, null);
        JScrollPane scrollPane = new JScrollPane(sectionsTable);

        JPanel buttonPanel = new JPanel();

        JButton assignInstructorBtn = new JButton("Create Section / Assign Instructor");
        assignInstructorBtn.addActionListener(e -> {
            new AdminAssignInstructorDialog(this).setVisible(true);
            loadSectionsTable();
        });
        buttonPanel.add(assignInstructorBtn);

        JButton assignStudentBtn = new JButton("Enroll Student to Section");
        assignStudentBtn.addActionListener(e -> new AdminAssignStudentDialog(this).setVisible(true));
        buttonPanel.add(assignStudentBtn);

        JButton editSectionButton = new JButton("Edit Selected Section");
        editSectionButton.addActionListener(e -> openEditSectionDialog());
        buttonPanel.add(editSectionButton);

        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void openEditSectionDialog() {
        int row = sectionsTable.getSelectedRow();
        if (row == -1) {
            MessageUtil.error("Please select a section to edit.");
            return;
        }
        int sectionId = (int) sectionsTable.getValueAt(row, 0);
        String dayTime = (String) sectionsTable.getValueAt(row, 3);
        String room = (String) sectionsTable.getValueAt(row, 4);
        int capacity = (int) sectionsTable.getValueAt(row, 5);

        JTextField dayTimeField = new JTextField(dayTime);
        JTextField roomField = new JTextField(room);
        JTextField capacityField = new JTextField(String.valueOf(capacity));

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.add(new JLabel("Day/Time:"));
        panel.add(dayTimeField);
        panel.add(new JLabel("Room:"));
        panel.add(roomField);
        panel.add(new JLabel("Capacity:"));
        panel.add(capacityField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Section " + sectionId, JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            try {
                int newCapacity = Integer.parseInt(capacityField.getText());
                boolean success = sectionService.updateSection(sectionId, dayTimeField.getText(), roomField.getText(), newCapacity);
                if (success) {
                    MessageUtil.success("Section updated!");
                    loadSectionsTable();
                } else {
                    MessageUtil.error("Failed to update section.");
                }

            } catch (Exception ex) {
                MessageUtil.error("Invalid input.");
            }
        }
    }

    private JPanel createSystemSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel settingsPanel = new JPanel(new GridLayout(2, 1, 10, 10));

        maintenanceCheckbox = new JCheckBox("Enable Maintenance Mode");
        maintenanceCheckbox.setSelected(MaintenanceChecker.isMaintenanceOn());
        maintenanceCheckbox.addActionListener(e -> toggleMaintenanceMode());

        settingsPanel.add(maintenanceCheckbox);

        panel.add(settingsPanel, BorderLayout.NORTH);
        return panel;
    }

    private void loadData() {
        loadCoursesTable();
        loadSectionsTable();
    }

    private void loadCoursesTable() {
        DefaultTableModel model = (DefaultTableModel) coursesTable.getModel();
        model.setRowCount(0);

        List<Course> courses = courseService.getAllCourses();
        for (Course course : courses) {
            model.addRow(new Object[]{course.getCode(), course.getTitle(), course.getCredits()});
        }
    }

    private void loadSectionsTable() {
        DefaultTableModel model = (DefaultTableModel) sectionsTable.getModel();
        model.setRowCount(0);

        List<edu.univ.erp.domain.Section> sections = sectionService.getAllSections();
        for (edu.univ.erp.domain.Section section : sections) {
            model.addRow(new Object[]{section.getSectionId(), section.getCourseId(), section.getInstructorId(), section.getDayTime(), section.getRoom(), section.getCapacity()});
        }
    }

    private void toggleMaintenanceMode() {
        boolean enabled = maintenanceCheckbox.isSelected();
        if (!maintenanceService.toggleMaintenance(enabled)) {
            maintenanceCheckbox.setSelected(!enabled);
        }
    }

    private void logout() {
        SessionManager.clear();
        new LoginWindow().setVisible(true);
        dispose();
    }
}