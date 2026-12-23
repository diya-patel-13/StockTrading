package org.stocktrading;

import org.stocktrading.initializer.StockDataInitializer;
import org.stocktrading.models.Holding;
import org.stocktrading.models.Order;
import org.stocktrading.models.Stock;
import org.stocktrading.models.User;
import org.stocktrading.repository.HoldingRepository;
import org.stocktrading.repository.OrderRepository;
import org.stocktrading.repository.StockRepository;
import org.stocktrading.repository.UserRepository;
import org.stocktrading.services.*;
import org.stocktrading.session.SessionManager;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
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

    private static final OrderRepository orderRepository = new OrderRepository();
    private static final OrderService orderService = new OrderService(orderRepository);

    private static final StockPriceService stockPriceService = new StockPriceService(Path.of("stock-data"));
    private static final HoldingService holdingService = new HoldingService(holdingRepository,userService,stockService,orderService,stockPriceService);

    public static void main(String[] args) {
        StockDataInitializer stockDataInitializer = new StockDataInitializer(stockService);
        stockDataInitializer.initializeStocks();

        try (stockPriceService; scanner) {
            stockPriceService.startPriceUpdates(stockService.getAll());

            boolean running = true;

            while (running) {
                if (sessionManager.isLoggedIn()) {
                    running = dashboardMenu();
                } else {
                    running = authenticationMenu();
                }
            }
        }catch (IOException e) {

            System.out.println(
                    "Unable to initialize stock prices: "
                            + e.getMessage()
            );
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
            System.out.println("6. Order History");
            System.out.println("7. Logout");
            System.out.println("8. Exit");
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
                    viewOrderHistory();
                    break;
                }
                case 7 :{
                    if (!sessionManager.isLoggedIn()) {
                        System.out.println("No user is currently logged in.");
                        break;
                    }

                    authService.logout();
                    System.out.println("Logged out successfully!");

                    break;
                }
                case 8 :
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
            try {
                BigDecimal currentPrice =
                        stockPriceService.getCurrentPrice(stock.getStockSymbol());
                System.out.printf("%-15s %-35s %-15s %-15.2f%n",
                        stock.getStockSymbol(), stock.getCompanyName(), stock.getCategory(), currentPrice);
            } catch (IOException e) {
                System.out.printf("%-15s %-35s %-15s %-15s%n",
                        stock.getStockSymbol(), stock.getCompanyName(), stock.getCategory(), "Unavailable");
            }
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

        try {
            if (holdingService.buyStock(user, stockSymbol, quantity)) {
                System.out.println("Stock purchased successfully!");
                System.out.printf("Available Funds: ₹%.2f%n",
                        userService.getAvailableFunds(user));
            } else {
                System.out.println("Invalid stock or insufficient funds.");
            }
        }catch (IOException e) {

            System.out.println(
                    "Unable to fetch stock price. Purchase cancelled."
            );
        }
    }

    private static void sellStock()
    {
        User user = sessionManager.getCurrentUser();
        System.out.print("Enter stock symbol: ");
        String stockSymbol = scanner.nextLine().trim();

        System.out.println("Enter Stock Quantity: ");
        int quantity = readInteger();

        try {
            if (holdingService.sellStock(user, stockSymbol, quantity)) {
                System.out.println("Stock sold successfully!");
                System.out.printf("Available Funds: ₹%.2f%n",
                        userService.getAvailableFunds(user));
            } else {
                System.out.println("Invalid stock or insufficient funds.");
            }
        }catch (IOException e) {

            System.out.println(
                    "Unable to fetch stock price. Sale cancelled."
            );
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

    private static void viewOrderHistory() {
        User user = sessionManager.getCurrentUser();
        List<Order> orders = orderService.getOrderHistory(user.getUserId());

        System.out.println("\n----- Order History -----");

        if (orders.isEmpty()) {
            System.out.println("No orders found.");
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        System.out.printf("%-22s %-10s %-30s %-10s %-10s %-10s %-10s %-15s%n",
                "Date & Time", "Stock","CompanyName","Category", "Type", "Quantity", "Price", "Total Amount");

        System.out.println("-".repeat(120));

        for (Order order : orders) {
            System.out.printf("%-22s %-10s %-30s %-10s %-10s %-10s %-10s %-15s%n",
                    order.getOrderTime().format(formatter),
                    order.getStock().getStockSymbol(),
                    order.getStock().getCompanyName(),
                    order.getStock().getCategory(),
                    order.getOrderType(),
                    order.getQuantity(),
                    order.getStockPrice(),
                    order.getTotalAmount());
        }
    }
}