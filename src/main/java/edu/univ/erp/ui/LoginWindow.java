package edu.univ.erp.ui;

import edu.univ.erp.auth.AuthService;
import edu.univ.erp.auth.SessionManager;
import edu.univ.erp.service.MaintenanceService;
import edu.univ.erp.util.MessageUtil;

import javax.swing.*;
import java.awt.*;

public class LoginWindow extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private AuthService authService;
    private MaintenanceService maintenanceService;

    private Image backgroundImage;

    public LoginWindow() {
        authService = new AuthService();
        maintenanceService = new MaintenanceService();
        initializeUI();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    private void initializeUI() {
        Image bg = new ImageIcon(getClass().getResource("/loginwindow.jpg")).getImage();

        JPanel bgPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(0, 0, 0, 100));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        bgPanel.setLayout(new GridBagLayout());

        setContentPane(bgPanel);

        setTitle("University ERP - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel card = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;

                g2.setColor(new Color(255, 255, 255, 210));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };
        card.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        card.setOpaque(false);

        JLabel titleLabel = new JLabel("University ERP System", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        card.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 12));
        formPanel.setOpaque(false);

        formPanel.add(new JLabel("Username:", JLabel.RIGHT));
        usernameField = new JTextField();
        formPanel.add(usernameField);

        formPanel.add(new JLabel("Password:", JLabel.RIGHT));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);

        loginButton = new JButton("Login");
        formPanel.add(new JLabel());
        formPanel.add(loginButton);

        card.add(formPanel, BorderLayout.CENTER);

        if (maintenanceService.isMaintenanceMode()) {
            JLabel maintenanceLabel = new JLabel("MAINTENANCE MODE - VIEW ONLY", JLabel.CENTER);
            maintenanceLabel.setForeground(Color.RED);
            maintenanceLabel.setFont(new Font("Arial", Font.BOLD, 12));
            card.add(maintenanceLabel, BorderLayout.SOUTH);
        }

        loginButton.addActionListener(e -> performLogin());
        passwordField.addActionListener(e -> performLogin());

        bgPanel.add(card, new GridBagConstraints());
    }


    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            MessageUtil.error("Please enter both username and password");
            return;
        }

        try {
            String role = authService.login(username, password);
            openDashboard(role);
            dispose();
        } catch (Exception ex) {
            MessageUtil.error(ex.getMessage());
        }
    }

    private void openDashboard(String role) {
        switch (role) {
            case "Student":
                new StudentDashboard().setVisible(true);
                break;
            case "Instructor":
                new InstructorDashboard().setVisible(true);
                break;
            case "Admin":
                new AdminDashboard().setVisible(true);
                break;
            default:
                MessageUtil.error("Unknown role: " + role);
        }
    }
}