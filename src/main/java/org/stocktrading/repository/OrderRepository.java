package org.stocktrading.repository;

import org.stocktrading.models.Order;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class OrderRepository {

    private final Map<UUID, List<Order>> orders = new HashMap<>();

    public Order save(Order order) {
        UUID userId = order.getUserId();
        orders.putIfAbsent(userId, new ArrayList<>());
        orders.get(userId).add(order);

        return order;
    }

    public List<Order> findByUserId(UUID userId) {
        return new ArrayList<>(orders.getOrDefault(userId, List.of()));
    }
}