package com.scc.ui;

import com.scc.dao.ScenarioDao;
import com.scc.dao.UserDao;
import com.scc.model.User;
import java.util.Scanner;

public class Authentication {
    private final UserDao userDao;
    private final Scanner scanner;

    public Authentication(UserDao userDao, Scanner scanner) {
        this.userDao = userDao;
        this.scanner = scanner;
    }

    public void start() {
        while (true) {
            System.out.println("\n[1] Login  [2] Register  [0] Exit");
            String choice = ask("Enter choice: ");
            if (choice.equals("0")) return;
            if (!choice.equals("1") && !choice.equals("2")) {
                System.out.println("Invalid choice.");
                continue;
            }
            String name = ask("Username: ");
            String pass = ask("Password: ");
            if (name.isEmpty() || pass.isEmpty()) {
                System.out.println("Fields cannot be empty.");
            } else if (choice.equals("2")) {
                String role = ask("Select role [1] OFFICER  [2] ADMIN: ");
                if (!role.equals("1") && !role.equals("2")) {
                    System.out.println("Invalid role. Registration cancelled.");
                    continue;
                }
                System.out.println(userDao.register(name, pass, role.equals("2") ? "ADMIN" : "OFFICER")
                        ? "Registered. Status: PENDING (wait for admin approval)."
                        : "Registration failed. Username may be taken.");
            } else {
                login(name, pass);
            }
        }
    }

    private void login(String name, String pass) {
        User user = userDao.login(name, pass);
        if (user == null) {
            System.out.println("Wrong username or password.");
        } else if (!user.getStatus().equals("APPROVED")) {
            System.out.println("Login blocked. Account status: " + user.getStatus());
        } else {
            userDao.log(user.getId(), "USER_LOGIN", user.getUsername() + " logged in");
            if (user.getRole().equals("ADMIN")) new AdminMenu(userDao, scanner, user).start();
            else new ScenarioMenu(new ScenarioDao(), scanner, userDao, user).start();
        }
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
