package org.stocktrading;

import org.stocktrading.initializer.StockDataInitializer;
import org.stocktrading.models.Holding;
import org.stocktrading.models.Stock;
import org.stocktrading.models.User;
import org.stocktrading.repository.HoldingRepository;
import org.stocktrading.repository.StockRepository;
import org.stocktrading.repository.UserRepository;
import org.stocktrading.services.AuthService;
import org.stocktrading.services.HoldingService;
import org.stocktrading.services.StockService;
import org.stocktrading.services.UserService;
import org.stocktrading.session.SessionManager;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    private static final UserRepository userRepository = new UserRepository();
    private static final SessionManager sessionManager = new SessionManager();
    private static final AuthService authService = new AuthService(userRepository, sessionManager);

    private static final StockRepository stockRepository = new StockRepository();
    private static final StockService stockService = new StockService(stockRepository);

    private static final HoldingRepository holdingRepository = new HoldingRepository();
    private static final UserService userService = new UserService(userRepository,holdingRepository);
    private static final HoldingService holdingService = new HoldingService(holdingRepository,userService,stockService);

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
                System.out.println("\n-----Stock Trading System ----");
                System.out.println("1. Register");
                System.out.println("2. login");
                System.out.println("3. Exit");
                System.out.print("Enter your choice: ");

                int choice = readInteger();

                switch (choice) {
                    case 1: {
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
                    case 2: {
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
                    case 3: {
                        return false;
                    }
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
                return true;
        }

        public static boolean dashboardMenu()
        {
            System.out.println("\n----DashBoard----");
            System.out.println("1. View Stocks");
            System.out.println("2. Add Funds");
            System.out.println("3. Buy Stock");
            System.out.println("4. Sell Stock");
            System.out.println("5. View Portfolio");
            System.out.println("6. Logout");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            int choice = readInteger();

            switch (choice){
                case 1 : {
                    viewStocks();
                    break;
                }
                case 2 : {
                    addFunds();
                    break;
                }
                case 3 : {
                    butStock();
                    break;
                }
                case 4 : {
                    sellStock();
                    break;
                }
                case 5 :{
                    viewPortfolio();
                    break;
                }
                case 6 :{
                    if (!sessionManager.isLoggedIn()) {
                        System.out.println("No user is currently logged in.");
                        break;
                    }

                    authService.logout();
                    System.out.println("Logged out successfully!");

                    break;
                }
                case 7 :
                    return false;

                default:
                    System.out.println("Invalid choice");

            }
            return true;
        }

    private static void viewPortfolio() {
        User user = sessionManager.getCurrentUser();
        BigDecimal availableFund = userService.getAvailableFunds(user);
        System.out.printf("Available Funds: ₹%.2f%n", availableFund);

        List<Holding> holdings = userService.getHoldings(user);
        if(holdings.isEmpty())
        {
            System.out.println("No Holdings yet");
            return;
        }

        for(Holding holding : holdings)
        {
            System.out.printf("%s %s %s %n",holding.getStockSymbol(),holding.getQuantity(),holding.getAverageBuyingPrice());
        }
    }

    private static void viewStocks() {

        List<Stock> stocks = stockService.getAll();

        if (stocks.isEmpty()) {
            System.out.println("No stocks available.");
            return;
        }

        System.out.println("\n----- Available Stocks ------");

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

    private static void addFunds()
    {
        User user = sessionManager.getCurrentUser();
        System.out.println("Enter Fund Amount: ");
        try
        {
            BigDecimal amount = new BigDecimal(scanner.nextLine().trim());
            if(userService.addFunds(user,amount))
            {
                System.out.println("Funds added successfully!");

                System.out.printf("Available Funds: ₹%.2f%n",
                        userService.getAvailableFunds(user));
            }
            else {
                System.out.println("Invalid amount.");
            }
        }
        catch (IllegalArgumentException e) {

            System.out.println("Please enter a valid amount.");
        }
    }

    private static void butStock()
    {
        User user = sessionManager.getCurrentUser();
        System.out.print("Enter stock symbol: ");
        String stockSymbol = scanner.nextLine().trim();

        System.out.println("Enter Stock Quantity: ");
        int quantity = readInteger();

        if (quantity <= 0) {
            System.out.println("Invalid quantity.");
            return;
        }

        BigDecimal buyingPrice = getStockPrice();

        if(holdingService.buyStock(user,stockSymbol,quantity,buyingPrice))
        {
            System.out.println("Stock purchased successfully!");
            System.out.printf("Available Funds: ₹%.2f%n",
                    userService.getAvailableFunds(user));
        }
        else {
            System.out.println("Invalid stock or insufficient funds.");
        }
    }

    private static void sellStock()
    {
        User user = sessionManager.getCurrentUser();
        System.out.print("Enter stock symbol: ");
        String stockSymbol = scanner.nextLine().trim();

        System.out.println("Enter Stock Quantity: ");
        int quantity = readInteger();

        BigDecimal sellingPrice = getStockPrice();

        if(holdingService.sellStock(user,stockSymbol,quantity,sellingPrice))
        {
            System.out.println("Stock sold successfully!");
            System.out.printf("Available Funds: ₹%.2f%n",
                    userService.getAvailableFunds(user));
        }
        else {
            System.out.println("Invalid stock or insufficient funds.");
        }

    }

    private static int readInteger() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static BigDecimal getStockPrice()
    {
        return BigDecimal.valueOf(500);
    }
}