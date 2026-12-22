package org.stocktrading;

import org.stocktrading.models.User;
import org.stocktrading.repository.UserRepository;
import org.stocktrading.services.AuthService;
import org.stocktrading.session.SessionManager;

import java.util.Optional;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        UserRepository userRepository = new UserRepository();
        SessionManager sessionManager = new SessionManager();
        AuthService authService = new AuthService(userRepository, sessionManager);

        while (true) {
            System.out.println("\n===== Stock Trading System =====");
            System.out.println("1. Register");
            System.out.println("2. login");
            System.out.println("3. logout");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1": {
                    System.out.println("Enter Username");
                    String username = scanner.nextLine();

                    System.out.println("Enter password");
                    String password = scanner.nextLine();

                    if (authService.register(username, password)) {
                        System.out.println("Registration successful!");
                    } else {
                        System.out.println("Invalid details or username already exists.");
                    }
                    break;
                }
                case "2": {
                    if (sessionManager.isLoggedIn()) {
                        System.out.println("You are already logged in.");
                        break;
                    }

                    System.out.println("Enter Username");
                    String username = scanner.nextLine();

                    System.out.println("Enter password");
                    String password = scanner.nextLine();

                    if (authService.login(username, password)) {
                        System.out.println("Login successful!");
                        System.out.println("Welcome, " + sessionManager.getCurrentUser().getUsername());

                    } else {
                        System.out.println("Invalid username or password.");
                    }
                }

                break;
                case "3": {
                    if (!sessionManager.isLoggedIn()) {
                        System.out.println("No user is currently logged in.");
                        break;
                    }

                    authService.logout();
                    System.out.println("Logged out successfully!");

                    break;
                }
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}