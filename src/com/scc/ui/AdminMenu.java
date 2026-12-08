package com.scc.ui;

import com.scc.dao.UserDao;
import com.scc.model.User;
import java.util.*;

public class AdminMenu {
    private final UserDao dao;
    private final Scanner scanner;
    private final User admin;

    public AdminMenu(UserDao dao, Scanner scanner, User admin) {
        this.dao = dao;
        this.scanner = scanner;
        this.admin = admin;
    }

    public void start() {
        while (true) {
            System.out.println("\n[1] Approve Pending Accounts  [2] Update Role/Status  [3] Audit Logs  [0] Logout");
            switch (ask("Enter choice: ")) {
                case "1" -> approve();
                case "2" -> update();
                case "3" -> logs();
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void approve() {
        List<User> pending = dao.getAll().stream().filter(u -> u.getStatus().equals("PENDING")).toList();
        if (pending.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        print(pending);
        int id = number("User ID to approve: ");
        for (User u : pending) {
            if (u.getId() == id && dao.update(id, u.getRole(), "APPROVED")) {
                dao.log(admin.getId(), "USER_APPROVED", "Approved user ID " + id);
                System.out.println("Approved.");
                return;
            }
        }
        System.out.println("That ID is not pending.");
    }

    private void update() {
        print(dao.getAll());
        int id = number("User ID to update: ");
        String role = ask("Role (ADMIN / OFFICER): ").toUpperCase();
        String status = ask("Status (APPROVED / REJECTED / BLOCKED): ").toUpperCase();
        if (id == admin.getId() || !List.of("ADMIN", "OFFICER").contains(role)
                || !List.of("APPROVED", "REJECTED", "BLOCKED").contains(status)) {
            System.out.println("Invalid input (you also cannot change your own account).");
        } else if (dao.update(id, role, status)) {
            dao.log(admin.getId(), "USER_UPDATED", "User ID " + id + " set to " + role + "/" + status);
            System.out.println("Updated.");
        } else {
            System.out.println("User not found.");
        }
    }

    private void logs() {
        String choice = ask("[1] View All  [2] Filter by User ID: ");
        if (!choice.equals("1") && !choice.equals("2")) return;
        List<String[]> logs = dao.getLogs(choice.equals("2") ? number("User ID: ") : null);
        if (logs.isEmpty()) System.out.println("No records found.");
        for (String[] l : logs) System.out.printf("%-4s | %-4s | %-18s | %-45s | %s UTC%n", (Object[]) l);
    }

    private void print(List<User> users) {
        for (User u : users) System.out.printf("%-4d | %-16s | %-8s | %s%n", u.getId(), u.getUsername(), u.getRole(), u.getStatus());
    }

    private int number(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(ask(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Enter a number.");
            }
        }
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
