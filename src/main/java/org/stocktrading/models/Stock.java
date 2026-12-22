package org.stocktrading.models;

import java.util.UUID;

public class Stock {
    private final String stockSymbol;
    private final String companyName;
    private final String category;

    public Stock(String stockSymbol,String companyName,String category)
    {
        this.stockSymbol = stockSymbol;
        this.companyName = companyName;
        this.category = category;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getCategory()
    {
        return category;
    }
}