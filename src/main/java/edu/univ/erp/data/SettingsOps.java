package edu.univ.erp.data;

import java.sql.*;

public class SettingsOps {

    public String getSetting(String key) throws SQLException {
        String sql = "SELECT value FROM settings WHERE key_name = ?";
        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, key);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("value");
                }
            }
        }
        return null;
    }

    public void updateSetting(String key, String value) throws SQLException {
        String sql = "INSERT INTO settings (key_name, value) VALUES (?, ?) ON DUPLICATE KEY UPDATE value = ?";
        try (Connection conn = DatabaseConnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, key);
            stmt.setString(2, value);
            stmt.setString(3, value);
            stmt.executeUpdate();
        }
    }

    public boolean isMaintenanceMode() throws SQLException {
        String value = getSetting("maintenance_mode");
        return parseMaintenance(value);
    }

    public void setMaintenanceMode(boolean enabled) throws SQLException {
        updateSetting("maintenance_mode", String.valueOf(enabled));
    }

    private static boolean parseMaintenance(String value) throws SQLException {
        if ("true".equals(value)) return true;
        if ("false".equals(value)) return false;
        throw new SQLException("Maintenance setting is missing or invalid.");
    }

    // Called inside a write transaction. Hold the shared lock until commit.
    public static void requireWritesEnabled(Connection conn) throws SQLException {
        String sql = "SELECT value FROM settings WHERE key_name = 'maintenance_mode' FOR SHARE";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (parseMaintenance(rs.next() ? rs.getString(1) : null)) {
                throw new SQLException("Maintenance mode is on. Changes are disabled.");
            }
        }
    }
}
