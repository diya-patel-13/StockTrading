package org.stocktrading.services;

import org.stocktrading.models.Stock;
import org.stocktrading.repository.StockRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class StockService {
    private final StockRepository stockRepository;

    public StockService(StockRepository stockRepository)
    {
        this.stockRepository = stockRepository;
    }

    public boolean addStock(String stockSymbol, String companyName, String category, BigDecimal initialPrice)
    {
        if(stockSymbol == null || stockSymbol.isEmpty() || companyName == null || companyName.isEmpty()
            || category == null || category.isEmpty()|| initialPrice == null || initialPrice.compareTo(BigDecimal.ZERO) <= 0
                || initialPrice.stripTrailingZeros().scale() > 2)
        {
            return false;
        }

        stockSymbol = stockSymbol.trim().toUpperCase();

        if(stockRepository.existsByStockSymbol(stockSymbol))
        {
            return false;
        }

        Stock stock = new Stock(stockSymbol,companyName,category,initialPrice);
        stockRepository.save(stock);
        return true;
    }

    public Optional<Stock> findStockBySymbol(String stockSymbol)
    {
        if(stockSymbol == null || stockSymbol.isEmpty())
        {
            return Optional.empty();
        }

        return stockRepository.findByStockSymbol(stockSymbol.trim().toUpperCase());
    }

    public List<Stock> getAll()
    {
        return stockRepository.findAll();
    }
}
