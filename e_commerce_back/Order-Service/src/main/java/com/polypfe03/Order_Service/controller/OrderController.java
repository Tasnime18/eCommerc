package com.polypfe03.Order_Service.controller;

import com.polypfe03.Order_Service.dto.OrderDetailResponse;
import com.polypfe03.Order_Service.dto.OrderResponse;
import com.polypfe03.Order_Service.entity.Order;
import com.polypfe03.Order_Service.entity.User;
import com.polypfe03.Order_Service.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        OrderResponse order = orderService.createOrder(user.getId());
        return ResponseEntity.ok(order);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getOrders(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        List<OrderResponse> orders = orderService.getOrders(user.getId());
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDetailResponse> getOrderDetail(Authentication authentication, @PathVariable UUID id) {
        User user = (User) authentication.getPrincipal();
        OrderDetailResponse order = orderService.getOrderDetail(user.getId(), id);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/admin/orders")
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        List<OrderResponse> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(@PathVariable UUID id, @RequestBody String status) {
        try {
            Order.Status orderStatus = Order.Status.valueOf(status.toUpperCase());
            OrderResponse order = orderService.updateOrderStatus(id, orderStatus);
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}