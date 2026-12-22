package org.stocktrading.services;

import org.stocktrading.models.OrderType;
import org.stocktrading.models.Order;
import org.stocktrading.models.Stock;
import org.stocktrading.repository.OrderRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order recordOrder(UUID userId, Stock stock, OrderType orderType, int quantity, BigDecimal executionPrice) {

        BigDecimal totalAmount = executionPrice.multiply(BigDecimal.valueOf(quantity));
        Order order = new Order(userId, stock, orderType, quantity, executionPrice, totalAmount);

        return orderRepository.save(order);
    }

    public List<Order> getOrderHistory(UUID userId) {
        return orderRepository.findByUserId(userId);
    }
}