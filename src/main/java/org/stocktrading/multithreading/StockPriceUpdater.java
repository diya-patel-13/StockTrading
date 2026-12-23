package org.stocktrading.multithreading;

import org.stocktrading.models.Stock;
import org.stocktrading.repository.StockPriceRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.ThreadLocalRandom;

public class StockPriceUpdater implements Runnable {

    private final Stock stock;
    private final StockPriceRepository stockPriceRepository;

    private volatile IOException failure;

    public StockPriceUpdater(Stock stock,
                             StockPriceRepository stockPriceRepository) {

        this.stock = stock;
        this.stockPriceRepository = stockPriceRepository;
    }

    private BigDecimal generatePrice() {
        BigDecimal initialPrice = stock.getInitialPrice();

        BigDecimal minimumPrice = initialPrice.multiply(new BigDecimal("0.90"));
        BigDecimal maximumPrice = initialPrice.multiply(new BigDecimal("1.10"));

        long minimumPaise = minimumPrice.movePointRight(2).setScale(0, RoundingMode.CEILING).longValueExact();
        long maximumPaise = maximumPrice.movePointRight(2).setScale(0, RoundingMode.FLOOR).longValueExact();
        long randomPaise = ThreadLocalRandom.current().nextLong(minimumPaise, maximumPaise + 1);

        return BigDecimal.valueOf(randomPaise, 2);
    }

    public void update() throws IOException {
        BigDecimal newPrice = generatePrice();
        stockPriceRepository.append(newPrice);
        failure = null;
    }

    @Override
    public void run() {
        try {
            update();
        } catch (IOException | RuntimeException e) {
            failure = new IOException("Price update failed for " + stock.getStockSymbol(), e);
            System.err.println("Unable to update stock price for " + stock.getStockSymbol() + ": " + e.getMessage());
        }
    }

    public BigDecimal readPrice() throws IOException {
        IOException problem = failure;
        if (problem != null) {
            throw problem;
        }

        return stockPriceRepository.readLatestPrice();
    }
}