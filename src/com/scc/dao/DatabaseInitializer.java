package com.scc.dao;

import com.scc.util.Passwords;
import java.sql.*;

public class DatabaseInitializer {
    public static void initialize() {
        try (Connection c = DatabaseConnection.getConnection(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY, username TEXT NOT NULL UNIQUE, "
                    + "password TEXT NOT NULL, role TEXT NOT NULL, status TEXT NOT NULL DEFAULT 'PENDING')");
            s.execute("CREATE TABLE IF NOT EXISTS activity_logs (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, "
                    + "action_type TEXT NOT NULL, description TEXT NOT NULL, timestamp DATETIME DEFAULT CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (user_id) REFERENCES users(id))");
            s.execute("CREATE TABLE IF NOT EXISTS violation (violation_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "driver_name TEXT NOT NULL, plate_number TEXT NOT NULL, violation_type TEXT NOT NULL, "
                    + "location TEXT NOT NULL, date_recorded TEXT NOT NULL, status TEXT NOT NULL)");
            s.execute("INSERT OR IGNORE INTO users (username, password, role, status) VALUES ('admin', '"
                    + Passwords.hash("admin123") + "', 'ADMIN', 'APPROVED')");
            System.out.println("[Database] Tables verified.");
        } catch (SQLException e) {
            throw new IllegalStateException("Database setup failed: " + e.getMessage(), e);
        }
    }
}
