package edu.univ.erp;

import edu.univ.erp.access.MaintenanceChecker;
import edu.univ.erp.service.MaintenanceService;
import edu.univ.erp.ui.LoginWindow;
import edu.univ.erp.util.LoggerUtil;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::startApplication);
    }

    private static void startApplication() {
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
        } catch (Exception e) {
            LoggerUtil.warn("Failed to set FlatLaf");
        }

        MaintenanceService maintenanceService = new MaintenanceService();
        boolean maintenanceMode = maintenanceService.isMaintenanceMode();
        MaintenanceChecker.setMaintenance(maintenanceMode);

        LoginWindow loginWindow = new LoginWindow();
        loginWindow.setVisible(true);
    }
}