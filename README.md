# Stock Trading

A Java command-line application for simulated stock trading. Register an account, add funds, and trade predefined stocks using prices that update every second.

## Features

- Register, log in with a username and password, and log out.
- View each stock's symbol, company name, category, and latest price.
- Buy and sell shares at the latest price read from the stock's file.
- View available funds, shares owned, and the average buying price in your portfolio.
- Review **Order History** for each trade's stock, buy or sell type, quantity, execution price, total amount, and time.
- Simulate deposits and withdrawals through UPI or card. **Transaction History** shows only these fund transfers.

## Project layout

```text
src/main/java/org/stocktrading/
├── Main.java       # CLI menus and application startup
├── initializer/    # Predefined stocks and initial prices
├── models/         # User, Stock, Holding, Order, Transaction, and enums
├── payment/        # PaymentProvider interface and UPI and card implementations
├── repository/     # In-memory collections and stock price file access
├── services/       # Login, trading, portfolio, payments, and price scheduling
├── session/        # Currently logged-in user
└── threads/        # Background stock price updates
```

## Requirements

- JDK 17 or newer
- Maven, or the Maven Wrapper if your checkout includes it

## Build

Run the commands from the project root, where `pom.xml` is located.

With Maven installed, use the same command on macOS, Linux, or Windows.

```bash
mvn clean package
```

If you have the Maven Wrapper, use `./mvnw clean package` on macOS or Linux, or `.\mvnw.cmd clean package` in Windows PowerShell.

## Run

After building, start the CLI on any platform.

```bash
java -cp target/classes org.stocktrading.Main
```

To compile and run without packaging a JAR, use these two commands.

```bash
mvn compile
java -cp target/classes org.stocktrading.Main
```

Register with a dummy password, then log in. Select **Add Funds**, open **View Stocks**, and buy a share. Check **View Portfolio** and **Order History** to see the result.

## Stock prices and storage

At startup, the application creates `stock-data/` in the working directory. Background threads append a timestamp and a simulated price to each stock's file every second, even before login. Prices stay within 10% of the initial price.

Examples include `tcs_stock_values.txt`, `infy_stock_values.txt`, and `rel_stock_values.txt`. Each line contains the date, time, and price.

```text
2026-12-23 13:26:15 3350.31
2026-12-23 13:26:16 3420.50
```

**View Stocks** shows a snapshot. The price can change before you submit a trade. The application reads the latest price from the file when you buy or sell and records it in the order.

**Only stock price files persist after exit.** Accounts, funds, holdings, orders, and payment history are stored in memory. Choose **Exit** to stop the background threads.
