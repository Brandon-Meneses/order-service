package com.example.order_service.controller;


import com.example.order_service.dto.OrderRequest;
import com.example.order_service.model.Order;
import com.example.order_service.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService svc;

    public OrderController(OrderService svc) { this.svc = svc; }

    // STATELESS (anónimo) – SINCRÓNICO
    @PostMapping("/checkout/anon/sync")
    public Map<String,Object> anonSync(@Valid @RequestBody OrderRequest req){
        Order o = svc.checkoutSync(req);
        return Map.of("orderId", o.getId(), "status", o.getStatus());
    }

    // STATEFUL (con usuario) – SINCRÓNICO
    @PostMapping("/users/{userId}/checkout/sync")
    public Map<String,Object> userSync(@PathVariable String userId, @Valid @RequestBody OrderRequest req){
        Order o = svc.checkoutSync(new OrderRequest(
                req.idempotencyKey(), userId, req.items(), req.paymentToken(), req.currency()
        ));
        return Map.of("orderId", o.getId(), "status", o.getStatus());
    }

    // ASÍNCRONO – 202 Accepted y luego confirmará/cancelará
    @PostMapping("/checkout/async")
    public ResponseEntity<Map<String,Object>> async(@Valid @RequestBody OrderRequest req){
        String id = svc.checkoutAsync(req);
        return ResponseEntity.accepted().body(Map.of("orderId", id, "status", "PENDING"));
    }

    // Consultar estado
    @GetMapping("/{orderId}")
    public ResponseEntity<Map<String,Object>> get(@PathVariable String orderId){
        return svc.findById(orderId)
                .map(o -> ResponseEntity.ok(Map.<String,Object>of(
                        "orderId", o.getId(),
                        "status", o.getStatus()
                )))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}