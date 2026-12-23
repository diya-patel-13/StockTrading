package org.stocktrading.models;

import java.math.BigDecimal;

public class Stock {
    private final String stockSymbol;
    private final String companyName;
    private final String category;
    private final BigDecimal initialPrice;

    public Stock(String stockSymbol,String companyName,String category,BigDecimal initialPrice)
    {
        this.stockSymbol = stockSymbol;
        this.companyName = companyName;
        this.category = category;
        this.initialPrice = initialPrice;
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

    public BigDecimal getInitialPrice() {
        return initialPrice;
    }
}