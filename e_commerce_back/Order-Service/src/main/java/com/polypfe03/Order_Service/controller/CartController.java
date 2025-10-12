package com.polypfe03.Order_Service.controller;

import com.polypfe03.Order_Service.dto.AddToCartRequest;
import com.polypfe03.Order_Service.dto.CartItemResponse;
import com.polypfe03.Order_Service.entity.User;
import com.polypfe03.Order_Service.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/items")
    public ResponseEntity<Void> addToCart(Authentication authentication, @Valid @RequestBody AddToCartRequest request) {
        User user = (User) authentication.getPrincipal();
        cartService.addToCart(user.getId(), request);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<CartItemResponse>> getCart(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        List<CartItemResponse> cart = cartService.getCart(user.getId());
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Void> removeFromCart(Authentication authentication, @PathVariable UUID productId) {
        User user = (User) authentication.getPrincipal();
        cartService.removeFromCart(user.getId(), productId);
        return ResponseEntity.ok().build();
    }
}