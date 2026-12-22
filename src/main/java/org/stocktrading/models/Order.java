package org.stocktrading.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Order {
    private final UUID orderId;
    private final UUID userId;
    private final Stock stock;
    private final OrderType orderType;
    private final int quantity;
    private final BigDecimal stockPrice;
    private final BigDecimal totalAmount;
    private final LocalDateTime orderTime;

    public Order(UUID userId, Stock stock, OrderType orderType, int quantity, BigDecimal stockPrice,BigDecimal totalAmount)
    {
        orderId = UUID.randomUUID();
        this.userId = userId;
        this.stock = stock;
        this.orderType = orderType;
        this.quantity = quantity;
        this.stockPrice = stockPrice;
        this.totalAmount = totalAmount;
        this.orderTime = LocalDateTime.now();
    }

    public UUID getOrderId() {
        return orderId;
    }

    public UUID getUserId() {
        return userId;
    }

    public Stock getStock() {
        return stock;
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getStockPrice() {
        return stockPrice;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getOrderTime() {
        return orderTime;
    }
}
