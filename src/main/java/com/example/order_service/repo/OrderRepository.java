package com.example.order_service.repo;


import com.example.order_service.base.InMemoryRepository;
import com.example.order_service.model.Order;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class OrderRepository extends InMemoryRepository<Order, String> {
    public OrderRepository() { super(Order::getId); }

    public Optional<Order> findByIdempotencyKey(String key) {
        return findAll().stream()
                .filter(o -> key != null && key.equals(o.getIdempotencyKey()))
                .findFirst();
    }
}