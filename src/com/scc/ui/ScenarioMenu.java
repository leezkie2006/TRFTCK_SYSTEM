package com.scc.ui;

import com.scc.dao.ScenarioDao;
import com.scc.dao.UserDao;
import com.scc.model.User;
import com.scc.model.ScenarioEntity;
import com.scc.util.DateUtil;
import com.scc.util.InputHelper;

import java.util.List;
import java.util.Scanner;

public class ScenarioMenu {
    private final ScenarioDao dao;
    private final Scanner scanner;
    private final UserDao userDao;
    private final User user;

    public ScenarioMenu(ScenarioDao dao, Scanner scanner, UserDao userDao, User user) {
        this.userDao = userDao;
        this.user = user;
        this.dao = dao;
        this.scanner = scanner;
    }

    public void start() {
        while (true) {
            System.out.println("==================================================");
            System.out.println("         TRAFFIC VIOLATION MANAGEMENT             ");
            System.out.println("==================================================");
            System.out.println("[1] Record New Violation");
            System.out.println("[2] View All Traffic Violations");
            System.out.println("[3] Update Violation Status");
            System.out.println("[4] Search Violations");
            System.out.println("[5] Delete Settled Violation");
            System.out.println("[6] Logout / Return to Portal");
            System.out.println("==================================================");
            System.out.print("Enter choice: ");

            String input = scanner.nextLine().trim();
            if (input.isEmpty()) continue;

            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Please enter a valid number.\n");
                continue;
            }

            switch (choice) {
                case 1 -> handleAddViolation();
                case 2 -> handleViewViolations();
                case 3 -> handleUpdateStatus();
                case 4 -> handleSearch();
                case 5 -> handleDelete();
                case 6 -> {
                    System.out.println("\nLogging out to main portal...\n");
                    return;
                }
                default -> System.out.println("Invalid option. Choose between 1 and 6.\n");
            }
        }
    }

    private void handleAddViolation() {
        System.out.println("\n--- RECORD NEW VIOLATION ---");
        System.out.print("Enter Driver Name: ");
        String driverName = scanner.nextLine().trim();

        System.out.print("Enter Plate Number: ");
        String plateNumber = scanner.nextLine().trim();

        System.out.print("Enter Violation Type (e.g., Speeding, No Helmet): ");
        String violationType = scanner.nextLine().trim();

        System.out.print("Enter Location: ");
        String location = scanner.nextLine().trim();

        System.out.print("Enter Date Recorded (YYYY-MM-DD): ");
        String dateRecorded = scanner.nextLine().trim();

        System.out.print("Enter Status (UNPAID / PAID / RESOLVED): ");
        String status = scanner.nextLine().trim().toUpperCase();

        if (driverName.isEmpty() || plateNumber.isEmpty() || violationType.isEmpty() || location.isEmpty()
                || !DateUtil.isValidDate(dateRecorded) || !status.matches("UNPAID|PAID|RESOLVED")) {
            System.out.println("\n[FAILED] Blank field, wrong date format, or invalid status.\n");
            return;
        }

        ScenarioEntity entity = new ScenarioEntity(0, driverName, plateNumber, violationType, location, dateRecorded, status);
        int newId = dao.insertViolation(entity);
        if (newId > 0) {
            userDao.log(user.getId(), "VIOLATION_CREATED", "Recorded violation for " + plateNumber);
            System.out.println("\n[SUCCESS] Violation record saved successfully!\n");
            System.out.println("---------- VIOLATION RECEIPT ----------");
            System.out.printf("Violation ID : %d%nDriver       : %s%nPlate No.    : %s%nViolation    : %s%n", newId, driverName, plateNumber, violationType);
            System.out.printf("Location     : %s%nDate         : %s%nStatus       : %s%n", location, dateRecorded, status);
            System.out.printf("Recorded by  : %s%nPrinted      : %s%n", user.getUsername(), DateUtil.now());
            System.out.println("---------------------------------------\n");
        } else {
            System.out.println("\n[FAILED] Could not record violation.\n");
        }
    }

    private void handleViewViolations() {
        List<ScenarioEntity> records = dao.getAllViolations();

        System.out.println("\n==========================================================================================");
        System.out.println("                              REGISTERED TRAFFIC VIOLATIONS                               ");
        System.out.println("==========================================================================================");
        System.out.println("+----+------------------+---------------+-----------------+-----------------+------------+------------+");
        System.out.printf("| %-2s | %-16s | %-13s | %-15s | %-15s | %-10s | %-10s |%n", "ID", "DRIVER NAME", "PLATE NO.", "VIOLATION", "LOCATION", "DATE", "STATUS");
        System.out.println("+----+------------------+---------------+-----------------+-----------------+------------+------------+");

        for (ScenarioEntity r : records) {
            System.out.printf("| %-2d | %-16s | %-13s | %-15s | %-15s | %-10s | %-10s |%n",
                    r.getViolationId(),
                    r.getDriverName(),
                    r.getPlateNumber(),
                    r.getViolationType(),
                    r.getLocation(),
                    r.getDateRecorded(),
                    r.getStatus());
        }

        System.out.println("+----+------------------+---------------+-----------------+-----------------+------------+------------+");
        if (records.isEmpty()) System.out.println("No records found.");
        System.out.println("Total Records Found: " + records.size());
        System.out.println("==========================================================================================\n");
    }

    private void handleUpdateStatus() {
        System.out.println("\n--- UPDATE VIOLATION STATUS ---");
        System.out.print("Enter Violation ID to update: ");

        int id;
        try {
            id = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format.\n");
            return;
        }

        System.out.print("Enter New Status (UNPAID / PAID / RESOLVED): ");
        String status = scanner.nextLine().trim().toUpperCase();

        if (!status.matches("UNPAID|PAID|RESOLVED")) {
            System.out.println("Invalid status.\n");
            return;
        }

        if (dao.updateViolationStatus(id, status)) {
            userDao.log(user.getId(), "VIOLATION_UPDATED", "Violation " + id + " set to " + status);
            System.out.println("\n[SUCCESS] Violation ID " + id + " status updated to " + status + "!\n");
        } else {
            System.out.println("\n[FAILED] Could not update violation status.\n");
        }
    }

    private void handleSearch() {
        System.out.print("Enter plate number, driver name, or status: ");
        String key = scanner.nextLine().trim().toUpperCase();
        if (key.isEmpty()) {
            System.out.println("Search text cannot be empty.\n");
            return;
        }
        boolean byStatus = key.matches("UNPAID|PAID|RESOLVED");
        int found = 0;
        for (ScenarioEntity r : dao.getAllViolations()) {
            boolean match = byStatus ? r.getStatus().equals(key)
                    : r.getPlateNumber().toUpperCase().contains(key) || r.getDriverName().toUpperCase().contains(key);
            if (match) {
                System.out.printf("%-4d | %-16s | %-13s | %-15s | %-15s | %-10s | %s%n", r.getViolationId(), r.getDriverName(),
                        r.getPlateNumber(), r.getViolationType(), r.getLocation(), r.getDateRecorded(), r.getStatus());
                found++;
            }
        }
        System.out.println(found == 0 ? "No records found.\n" : "Matches: " + found + "\n");
    }

    private void handleDelete() {
        int id = InputHelper.readInt(scanner, "Violation ID to delete (PAID/RESOLVED only): ");
        System.out.print("Type YES to confirm: ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("YES")) {
            System.out.println("Cancelled.\n");
        } else if (dao.deleteViolation(id)) {
            userDao.log(user.getId(), "VIOLATION_DELETED", "Deleted violation " + id);
            System.out.println("Deleted.\n");
        } else {
            System.out.println("Not deleted. ID not found or still UNPAID.\n");
        }
    }
}
