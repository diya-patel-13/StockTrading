package org.stocktrading.models;

import java.math.BigDecimal;

public class  Holding {
    private final String stockSymbol;
    private int quantity;
    private BigDecimal averageBuyingPrice;

    public Holding(String stockSymbol ,int quantity,BigDecimal averageBuyingPrice)
    {
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.averageBuyingPrice = averageBuyingPrice;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getAverageBuyingPrice() {
        return averageBuyingPrice;
    }

    public void setAverageBuyingPrice(BigDecimal averageBuyingPrice) {
        this.averageBuyingPrice = averageBuyingPrice;
    }
}
