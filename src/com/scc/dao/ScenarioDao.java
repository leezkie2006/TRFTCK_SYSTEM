package com.scc.dao;

import com.scc.model.ScenarioEntity;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ScenarioDao {

    /** Returns the new violation ID, or -1 on failure. */
    public int insertViolation(ScenarioEntity entity) {
        String sql = "INSERT INTO violation (driver_name, plate_number, violation_type, location, date_recorded, status) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, entity.getDriverName());
            pstmt.setString(2, entity.getPlateNumber());
            pstmt.setString(3, entity.getViolationType());
            pstmt.setString(4, entity.getLocation());
            pstmt.setString(5, entity.getDateRecorded());
            pstmt.setString(6, entity.getStatus());

            if (pstmt.executeUpdate() == 0) return -1;
            try (Statement s = conn.createStatement(); ResultSet key = s.executeQuery("SELECT last_insert_rowid()")) {
                return key.next() ? key.getInt(1) : -1;
            }
        } catch (SQLException e) {
            System.err.println("Error inserting traffic violation record: " + e.getMessage());
            return -1;
        }
    }

    public List<ScenarioEntity> getAllViolations() {
        List<ScenarioEntity> list = new ArrayList<>();
        String sql = "SELECT violation_id, driver_name, plate_number, violation_type, location, date_recorded, status FROM violation";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new ScenarioEntity(
                        rs.getInt("violation_id"),
                        rs.getString("driver_name"),
                        rs.getString("plate_number"),
                        rs.getString("violation_type"),
                        rs.getString("location"),
                        rs.getString("date_recorded"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching violation records: " + e.getMessage());
        }
        return list;
    }

    public boolean updateViolationStatus(int violationId, String newStatus) {
        String sql = "UPDATE violation SET status = ? WHERE violation_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newStatus.toUpperCase());
            pstmt.setInt(2, violationId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating violation status: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteViolation(int violationId) {
        String sql = "DELETE FROM violation WHERE violation_id = ? AND status <> 'UNPAID'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, violationId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting violation: " + e.getMessage());
            return false;
        }
    }
}
