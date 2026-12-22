package org.stocktrading;

import org.stocktrading.initializer.StockDataInitializer;
import org.stocktrading.models.Stock;
import org.stocktrading.models.User;
import org.stocktrading.repository.StockRepository;
import org.stocktrading.repository.UserRepository;
import org.stocktrading.services.AuthService;
import org.stocktrading.services.StockService;
import org.stocktrading.session.SessionManager;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    private static final UserRepository userRepository = new UserRepository();
    private static final SessionManager sessionManager = new SessionManager();
    private static final AuthService authService = new AuthService(userRepository, sessionManager);

    private static final StockRepository stockRepository = new StockRepository();
    private static final StockService stockService = new StockService(stockRepository);


    public static void main(String[] args) {
        StockDataInitializer stockDataInitializer = new StockDataInitializer(stockService);
        stockDataInitializer.initializeStocks();

        boolean running = true;

        while (running) {
            if (sessionManager.isLoggedIn()) {
                running = dashboardMenu();
            } else {
                running = authenticationMenu();
            }
        }
        scanner.close();
        System.out.println("Exiting application");
    }

        private static boolean authenticationMenu(){
                System.out.println("\n===== Stock Trading System =====");
                System.out.println("1. Register");
                System.out.println("2. login");
                System.out.println("3. Exit");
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
                        return false;
                    }
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
                return true;
        }

        public static boolean dashboardMenu()
        {
            System.out.println("\n=====DashBoard====");
            System.out.println("1. View Stocks");
            System.out.println("2. Logout");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            switch (choice){
                case "1" : {
                    viewStocks();
                    break;
                }
                case "2" :{
                    if (!sessionManager.isLoggedIn()) {
                        System.out.println("No user is currently logged in.");
                        break;
                    }

                    authService.logout();
                    System.out.println("Logged out successfully!");

                    break;
                }
                case "3" :
                    return false;

                default:
                    System.out.println("Invalid choice");

            }
            return true;
        }

    private static void viewStocks() {

        List<Stock> stocks = stockService.getAll();

        if (stocks.isEmpty()) {
            System.out.println("No stocks available.");
            return;
        }

        System.out.println("\n===== Available Stocks =====");

        System.out.printf("%-15s %-35s %-15s%n",
                "Symbol", "Company Name", "Category");

        System.out.println("-".repeat(65));

        for (Stock stock : stocks) {

            System.out.printf("%-15s %-35s %-15s%n",
                    stock.getStockSymbol(),
                    stock.getCompanyName(),
                    stock.getCategory());
        }
    }
}