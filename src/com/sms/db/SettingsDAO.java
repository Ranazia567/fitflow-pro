package com.sms.db;

import com.sms.util.AppLogger;

import java.sql.*;

public class SettingsDAO {
    private final DatabaseManager db = DatabaseManager.getInstance();

    public String get(String key, String defaultValue) {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT value FROM settings WHERE key = ?")) {
            ps.setString(1, key);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getString("value") : defaultValue;
        } catch (SQLException e) {
            AppLogger.warn("Failed to read setting: " + key, e);
            return defaultValue;
        }
    }

    public void set(String key, String value) {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "INSERT OR REPLACE INTO settings (key, value) VALUES (?, ?)")) {
            ps.setString(1, key);
            ps.setString(2, value);
            ps.executeUpdate();
        } catch (SQLException e) {
            AppLogger.error("Failed to save setting: " + key, e);
        }
    }
}
