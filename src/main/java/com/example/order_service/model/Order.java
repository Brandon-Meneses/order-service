package com.example.order_service.model;

import com.example.order_service.dto.OrderItem;

import java.util.*;

public class Order {
    private final String id = UUID.randomUUID().toString();
    private OrderStatus status = OrderStatus.PENDING;
    private String userId;
    private String idempotencyKey;
    private List<OrderItem> items = List.of();

    public String getId(){ return id; }
    public OrderStatus getStatus(){ return status; }
    public void setStatus(OrderStatus s){ this.status = s; }

    public String getUserId(){ return userId; }
    public void setUserId(String u){ this.userId = u; }

    public String getIdempotencyKey(){ return idempotencyKey; }
    public void setIdempotencyKey(String k){ this.idempotencyKey = k; }

    public List<OrderItem> getItems(){ return items; }
    public void setItems(List<OrderItem> it){ this.items = it; }
}
