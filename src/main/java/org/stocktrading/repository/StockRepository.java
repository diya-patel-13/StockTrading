package org.stocktrading.repository;

import org.stocktrading.models.Stock;

import java.util.*;

public class StockRepository {
    private final Map<String, Stock> stocks= new LinkedHashMap<>();

    public Stock save(Stock stock)
    {
        stocks.put(stock.getStockSymbol(),stock);
        return stock;
    }

    public Optional<Stock> findByStockSymbol(String stockSymbol)
    {
        return Optional.ofNullable(stocks.get(stockSymbol));
    }

    public List<Stock> findAll()
    {
        return new ArrayList<>(stocks.values());
    }

    public boolean existsByStockSymbol(String stockSymbol) {
        return stocks.containsKey(stockSymbol);
    }
}
