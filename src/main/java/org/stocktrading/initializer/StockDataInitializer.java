package org.stocktrading.initializer;

import org.stocktrading.services.StockService;

public class StockDataInitializer {
    private final StockService stockService;

    public StockDataInitializer(StockService stockService)
    {
        this.stockService = stockService;
    }

    public void initializeStocks()
    {
        stockService.addStock("REL","Reliance Industries","ENERGY");
        stockService.addStock("TCS","Tata Consultancy Services", "IT");
        stockService.addStock("INFY","Infosys","IT");
    }
}
