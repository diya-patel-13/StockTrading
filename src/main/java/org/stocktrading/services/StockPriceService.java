package org.stocktrading.services;

import org.stocktrading.models.Stock;
import org.stocktrading.repository.StockPriceRepository;
import org.stocktrading.multithreading.StockPriceUpdater;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class StockPriceService implements AutoCloseable {

    private final ScheduledExecutorService executorService = Executors.newScheduledThreadPool(3);
    private final Map<String, StockPriceUpdater> updaters = new HashMap<>();
    private final Path directory;

    public StockPriceService(Path directory) {
        this.directory = directory;
    }

    public void startPriceUpdates(List<Stock> stocks) throws IOException {
        for (Stock stock : stocks) {
            String stockSymbol = stock.getStockSymbol();
            if (updaters.containsKey(stockSymbol)) {
                continue;
            }

            StockPriceRepository stockPriceRepository = new StockPriceRepository(directory, stockSymbol);
            StockPriceUpdater updater = new StockPriceUpdater(stock, stockPriceRepository);
            updater.update();

            updaters.put(stockSymbol, updater);
            executorService.scheduleAtFixedRate(updater, 1, 1, TimeUnit.SECONDS);
        }
    }

    public BigDecimal getCurrentPrice(String stockSymbol) throws IOException {
        StockPriceUpdater updater = updaters.get(stockSymbol.trim().toUpperCase(Locale.ROOT));
        if (updater == null) {
            throw new IOException("Stock price unavailable.");
        }
        return updater.readPrice();
    }

    @Override
    public void close() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}