package edu.univ.erp.service;

import edu.univ.erp.access.AccessControl;
import edu.univ.erp.access.MaintenanceChecker;
import edu.univ.erp.data.SettingsOps;
import edu.univ.erp.util.MessageUtil;
import java.sql.SQLException;

public class MaintenanceService {

    private SettingsOps settingsOps = new SettingsOps();

    public boolean toggleMaintenance(boolean enabled) {
        if (!AccessControl.requireAdmin()) return false;

        try {
            settingsOps.setMaintenanceMode(enabled);
            MaintenanceChecker.setMaintenance(enabled);
            if (enabled) {
                MessageUtil.success("Maintenance mode enabled - Students and Instructors can view only");
            } else {
                MessageUtil.success("Maintenance mode disabled - All users can perform write operations");
            }
            return true;
        } catch (SQLException e) {
            MessageUtil.error("Error updating maintenance mode: " + e.getMessage());
            return false;
        }
    }

    public boolean isMaintenanceMode() {
        try {
            return settingsOps.isMaintenanceMode();
        } catch (SQLException e) {
            MessageUtil.error("Error checking maintenance mode: " + e.getMessage());
            return true;
        }
    }
}
