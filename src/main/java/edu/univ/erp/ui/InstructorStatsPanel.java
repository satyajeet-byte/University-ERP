package edu.univ.erp.ui;

import edu.univ.erp.data.GradeOps;
import edu.univ.erp.domain.Section;
import edu.univ.erp.auth.SessionManager;
import edu.univ.erp.service.SectionService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class InstructorStatsPanel extends JPanel {

    private JComboBox<String> sectionBox;
    private JTextArea statsArea;
    private SectionService sectionService = new SectionService();

    public InstructorStatsPanel() {
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout());
        top.add(new JLabel("Select Section:"));

        sectionBox = new JComboBox<>();
        loadSections();
        top.add(sectionBox);

        JButton loadBtn = new JButton("Load Stats");
        loadBtn.addActionListener(e -> loadStats());
        top.add(loadBtn);

        add(top, BorderLayout.NORTH);

        statsArea = new JTextArea();
        statsArea.setFont(new Font("Monospaced", Font.PLAIN, 16));
        statsArea.setEditable(false);
        statsArea.setText("Select a section to view statistics.");

        add(new JScrollPane(statsArea), BorderLayout.CENTER);
    }

    private void loadSections() {
        int instId = SessionManager.getUserId();
        List<Section> list = sectionService.getInstructorSections(instId);
        sectionBox.removeAllItems();
        for (Section s : list) {
            sectionBox.addItem(s.getSectionId() + " - " + s.getCourseId());
        }
    }

    private String fmt(double v) {
        if (Double.isNaN(v)) return "-";
        return String.format("%.2f", v);
    }

    private void loadStats() {
        try {
            String selected = (String) sectionBox.getSelectedItem();
            if (selected == null) return;

            int sectionId = Integer.parseInt(selected.split(" - ")[0]);

            GradeOps dao = new GradeOps();
            GradeOps.ClassStats stats = dao.getClassStats(sectionId);

            String output = "Class Averages\n" + "-------------------------\n" +
                            "Quiz:        " + fmt(stats.avgQuiz) + "\n" +
                            "Assignment:  " + fmt(stats.avgAssignment) + "\n" +
                            "Mid-Sem:     " + fmt(stats.avgMidsem) + "\n" +
                            "End-Sem:     " + fmt(stats.avgEndsem);
            statsArea.setText(output);

        } catch (Exception ex) {
            statsArea.setText("Error loading stats.");
        }
    }
}
