package org.stocktrading.initializer;

import org.stocktrading.services.StockService;

import java.math.BigDecimal;

public class StockDataInitializer {
    private final StockService stockService;

    public StockDataInitializer(StockService stockService)
    {
        this.stockService = stockService;
    }

    public void initializeStocks()
    {
        stockService.addStock("REL","Reliance Industries","ENERGY",new BigDecimal("3500.00"));
        stockService.addStock("TCS","Tata Consultancy Services", "IT",new BigDecimal("2500.00"));
        stockService.addStock("INFY","Infosys","IT",new BigDecimal("1500.00"));
    }
}
