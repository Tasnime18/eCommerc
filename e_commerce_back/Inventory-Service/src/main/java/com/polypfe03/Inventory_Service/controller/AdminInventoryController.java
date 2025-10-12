package com.polypfe03.Inventory_Service.controller;

import com.polypfe03.Inventory_Service.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/inventory")
public class AdminInventoryController {

    private final InventoryService inventoryService;

    public AdminInventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PutMapping("/{productId}")
    public ResponseEntity<String> updateStock(@PathVariable UUID productId, @RequestBody Map<String, Integer> request) {
        int quantity = request.get("quantity");
        inventoryService.updateStock(productId, quantity);
        return ResponseEntity.ok("Stock updated");
    }
}