package edu.univ.erp.access;

import edu.univ.erp.util.MessageUtil;

public class MaintenanceChecker {

    private static boolean maintenanceOn = false;

    public static void setMaintenance(boolean on) {
        maintenanceOn = on;
    }

    public static boolean isMaintenanceOn() {
        return maintenanceOn;
    }

    public static boolean canWrite() {
        if (!maintenanceOn || AccessControl.isAdmin()) {
            return true;
        }

        MessageUtil.warn("Maintenance mode is ON. Write operations are disabled.");
        return false;
    }
}
