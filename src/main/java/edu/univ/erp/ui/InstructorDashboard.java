package edu.univ.erp.ui;

import edu.univ.erp.access.MaintenanceChecker;
import edu.univ.erp.auth.SessionManager;
import edu.univ.erp.domain.Section;
import edu.univ.erp.service.SectionService;
import edu.univ.erp.util.MessageUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class InstructorDashboard extends JFrame {
    private SectionService sectionService;
    private JTabbedPane tabbedPane;
    private JTable sectionsTable;

    public InstructorDashboard() {
        sectionService = new SectionService();
        initializeUI();
        loadData();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    private void initializeUI() {
        setTitle("Instructor Dashboard - University ERP");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel welcomeLabel = new JLabel("Welcome, Instructor " + SessionManager.getUsername());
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
        tabbedPane.addTab("My Sections", createSectionsPanel());
        tabbedPane.addTab("Class Statistics", new InstructorStatsPanel());
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel createSectionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"Section ID", "Course", "Day/Time", "Room", "Capacity", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5;
            }
        };
        sectionsTable = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(sectionsTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh Sections");
        refreshButton.addActionListener(e -> loadSections());
        panel.add(refreshButton, BorderLayout.SOUTH);

        return panel;
    }

    private void loadData() {
        loadSections();
    }

    private void loadSections() {
        DefaultTableModel model = (DefaultTableModel) sectionsTable.getModel();
        model.setRowCount(0);

        int instructorId = SessionManager.getUserId();
        List<Section> sections = sectionService.getInstructorSections(instructorId);
        for (Section section : sections) {
            model.addRow(new Object[]{
                    section.getSectionId(),
                    section.getCourseId(),
                    section.getDayTime(),
                    section.getRoom(),
                    section.getCapacity(),
                    "Manage Grades"
            });
        }

        sectionsTable.getColumn("Action").setCellRenderer(new ButtonRenderer());
        sectionsTable.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox(), "Manage Grades", row -> manageGrades(row)));
    }

    private void manageGrades(int row) {
        int sectionId = (Integer) sectionsTable.getValueAt(row, 0);
        new InstructorGradeDialog(this, sectionId).setVisible(true);
    }

    private void logout() {
        SessionManager.clear();
        new LoginWindow().setVisible(true);
        dispose();
    }
}