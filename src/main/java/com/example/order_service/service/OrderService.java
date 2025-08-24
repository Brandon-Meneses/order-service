package com.example.order_service.service;


import com.example.order_service.base.BaseService;
import com.example.order_service.dto.OrderItem;
import com.example.order_service.dto.OrderRequest;
import com.example.order_service.model.Order;
import com.example.order_service.model.OrderStatus;
import com.example.order_service.repo.OrderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Service
public class OrderService extends BaseService<Order, String> {

    private final OrderRepository repo;
    private final RestClient inventoryClient;
    private final ExecutorService executor = Executors.newFixedThreadPool(4);

    public OrderService(OrderRepository repo, RestClient inventoryClient) {
        super(repo);
        this.repo = repo;
        this.inventoryClient = inventoryClient;
    }

    /** Flujo SINCRÓNICO: bloquea hasta confirmar */
    public Order checkoutSync(OrderRequest req) {
        var existing = repo.findByIdempotencyKey(req.idempotencyKey());
        if (existing.isPresent()) return existing.get();

        var order = toOrder(req);
        repo.save(order); // PENDING

        // 1) Reservar inventario
        var itemsMap = req.items().stream()
                .collect(Collectors.toMap(OrderItem::sku, OrderItem::qty));

        ResponseEntity<Void> resp = inventoryClient.post()
                .uri("/inventory/reserve")
                .body(itemsMap)
                .retrieve()
                .toBodilessEntity();

        if (!resp.getStatusCode().is2xxSuccessful()) {
            order.setStatus(OrderStatus.CANCELLED);
            return repo.save(order);
        }

        // 2) Simular autorización de pago OK
        order.setStatus(OrderStatus.CONFIRMED);
        return repo.save(order);
    }

    /** Flujo ASÍNCRONO: responde 202 y procesa en background */
    public String checkoutAsync(OrderRequest req) {
        var existing = repo.findByIdempotencyKey(req.idempotencyKey());
        if (existing.isPresent()) return existing.get().getId();

        var order = toOrder(req);
        repo.save(order); // PENDING

        executor.submit(() -> {
            try {
                var itemsMap = req.items().stream()
                        .collect(Collectors.toMap(OrderItem::sku, OrderItem::qty));

                var ok = inventoryClient.post()
                        .uri("/inventory/reserve")
                        .body(itemsMap)
                        .retrieve()
                        .toBodilessEntity()
                        .getStatusCode().is2xxSuccessful();

                if (!ok) {
                    order.setStatus(OrderStatus.CANCELLED);
                    repo.save(order);
                    return;
                }
                // simular pago OK
                order.setStatus(OrderStatus.CONFIRMED);
                repo.save(order);
            } catch (Exception ex) {
                order.setStatus(OrderStatus.CANCELLED);
                repo.save(order);
            }
        });

        return order.getId();
    }

    private Order toOrder(OrderRequest req){
        var o = new Order();
        o.setIdempotencyKey(req.idempotencyKey());
        o.setUserId(req.userId());
        o.setItems(req.items());
        return o;
    }
}