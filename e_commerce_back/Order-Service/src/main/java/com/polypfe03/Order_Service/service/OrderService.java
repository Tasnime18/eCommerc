package com.polypfe03.Order_Service.service;

import com.polypfe03.Order_Service.dto.CartItemResponse;
import com.polypfe03.Order_Service.dto.OrderDetailResponse;
import com.polypfe03.Order_Service.dto.OrderResponse;
import com.polypfe03.Order_Service.entity.Order;
import com.polypfe03.Order_Service.entity.OrderItem;
import com.polypfe03.Order_Service.repository.OrderItemRepository;
import com.polypfe03.Order_Service.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartService cartService;
    private final RestTemplate restTemplate;

    @Autowired
    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                        CartService cartService, RestTemplate restTemplate) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartService = cartService;
        this.restTemplate = restTemplate;
    }

    @Transactional
    public OrderResponse createOrder(UUID userId) {
        List<CartItemResponse> cartItems = cartService.getCart(userId);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        BigDecimal totalAmount = cartItems.stream()
                .map(CartItemResponse::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Reserve stock from Inventory Service
        for (CartItemResponse item : cartItems) {
            String reserveUrl = "http://localhost:8084/api/inventory/reserve";
            Map<String, Object> request = Map.of(
                "productId", item.getProductId().toString(),
                "quantity", item.getQuantity()
            );
            ResponseEntity<String> response = restTemplate.postForEntity(reserveUrl, request, String.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("Insufficient stock for product: " + item.getProductName());
            }
        }

        // Create order
        Order order = new Order(userId, totalAmount);
        Order savedOrder = orderRepository.save(order);

        // Create order items
        List<OrderItem> orderItems = cartItems.stream()
                .map(item -> new OrderItem(savedOrder.getId(), item.getProductId(), item.getProductName(), item.getQuantity(), item.getUnitPrice()))
                .collect(Collectors.toList());
        orderItemRepository.saveAll(orderItems);

        // Clear cart
        cartItems.forEach(item -> cartService.removeFromCart(userId, item.getProductId()));

        return new OrderResponse(savedOrder);
    }

    public List<OrderResponse> getOrders(UUID userId) {
        List<Order> orders = orderRepository.findByUserId(userId);
        return orders.stream().map(OrderResponse::new).collect(Collectors.toList());
    }

    public OrderDetailResponse getOrderDetail(UUID userId, UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .filter(o -> o.getUserId().equals(userId))
                .orElseThrow(() -> new RuntimeException("Order not found"));
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        return new OrderDetailResponse(order, items);
    }

    public List<OrderResponse> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        return orders.stream().map(OrderResponse::new).collect(Collectors.toList());
    }

    public OrderResponse updateOrderStatus(UUID orderId, Order.Status status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);
        Order savedOrder = orderRepository.save(order);
        return new OrderResponse(savedOrder);
    }
}