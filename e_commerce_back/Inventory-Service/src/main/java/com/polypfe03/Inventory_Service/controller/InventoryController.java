package com.polypfe03.Inventory_Service.controller;

import com.polypfe03.Inventory_Service.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping("/reserve")
    public ResponseEntity<String> reserveStock(@RequestBody Map<String, Object> request) {
        UUID productId = UUID.fromString((String) request.get("productId"));
        int quantity = (Integer) request.get("quantity");
        boolean success = inventoryService.reserveStock(productId, quantity);
        if (success) {
            return ResponseEntity.ok("Stock reserved");
        } else {
            return ResponseEntity.badRequest().body("Insufficient stock");
        }
    }

    @GetMapping("/{productId}")
    public ResponseEntity<Integer> getStock(@PathVariable UUID productId) {
        int stock = inventoryService.getStock(productId);
        return ResponseEntity.ok(stock);
    }
}