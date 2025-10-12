package com.polypfe03.Order_Service.service;

import com.polypfe03.Order_Service.dto.AddToCartRequest;
import com.polypfe03.Order_Service.dto.CartItemResponse;
import com.polypfe03.Order_Service.entity.CartItem;
import com.polypfe03.Order_Service.repository.CartItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final RestTemplate restTemplate;

    @Autowired
    public CartService(CartItemRepository cartItemRepository, RestTemplate restTemplate) {
        this.cartItemRepository = cartItemRepository;
        this.restTemplate = restTemplate;
    }

    public void addToCart(UUID userId, AddToCartRequest request) {
        Optional<CartItem> existing = cartItemRepository.findByUserIdAndProductId(userId, request.getProductId());
        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            cartItemRepository.save(item);
        } else {
            CartItem item = new CartItem(userId, request.getProductId(), request.getQuantity());
            cartItemRepository.save(item);
        }
    }

    public List<CartItemResponse> getCart(UUID userId) {
        List<CartItem> items = cartItemRepository.findByUserId(userId);
        return items.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    public void removeFromCart(UUID userId, UUID productId) {
        Optional<CartItem> item = cartItemRepository.findByUserIdAndProductId(userId, productId);
        item.ifPresent(cartItemRepository::delete);
    }

    private CartItemResponse convertToResponse(CartItem item) {
        // Call Product Service to get product details
        String productUrl = "http://localhost:8082/api/products/" + item.getProductId();
        ResponseEntity<ProductResponse> response = restTemplate.getForEntity(productUrl, ProductResponse.class);
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            ProductResponse product = response.getBody();
            return new CartItemResponse(item.getProductId(), product.getName(), product.getImageUrl(), item.getQuantity(), product.getPrice());
        } else {
            throw new RuntimeException("Product not found");
        }
    }

    // Inner class for ProductResponse
    private static class ProductResponse {
        private String name;
        private BigDecimal price;
        private String imageUrl;

        // Getters and Setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    }
}