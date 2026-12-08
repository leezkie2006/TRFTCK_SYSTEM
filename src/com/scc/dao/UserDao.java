package com.scc.dao;

import com.scc.model.User;
import com.scc.util.Passwords;
import java.sql.*;
import java.util.*;

public class UserDao {
    public boolean register(String username, String password, String role) {
        return execute("INSERT INTO users (username, password, role, status) VALUES (?, ?, ?, 'PENDING')",
                username, Passwords.hash(password), role);
    }

    public User login(String username, String password) {
        List<User> found = query("SELECT * FROM users WHERE username = ? AND password = ?",
                username, Passwords.hash(password));
        return found.isEmpty() ? null : found.get(0);
    }

    public List<User> getAll() {
        return query("SELECT * FROM users");
    }

    public boolean update(int id, String role, String status) {
        return execute("UPDATE users SET role = ?, status = ? WHERE id = ?", role, status, id);
    }

    public void log(int userId, String action, String description) {
        execute("INSERT INTO activity_logs (user_id, action_type, description) VALUES (?, ?, ?)",
                userId, action, description);
    }

    public List<String[]> getLogs(Integer userId) {
        List<String[]> logs = new ArrayList<>();
        String sql = "SELECT * FROM activity_logs" + (userId == null ? "" : " WHERE user_id = ?") + " ORDER BY id";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            if (userId != null) p.setInt(1, userId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) logs.add(new String[]{r.getString("id"), r.getString("user_id"),
                        r.getString("action_type"), r.getString("description"), r.getString("timestamp")});
            }
        } catch (SQLException e) {
            System.err.println("Error reading logs: " + e.getMessage());
        }
        return logs;
    }

    private boolean execute(String sql, Object... args) {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) p.setObject(i + 1, args[i]);
            return p.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            return false;
        }
    }

    private List<User> query(String sql, Object... args) {
        List<User> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) p.setObject(i + 1, args[i]);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) list.add(new User(r.getInt("id"), r.getString("username"),
                        r.getString("role"), r.getString("status")));
            }
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
        return list;
    }
}
