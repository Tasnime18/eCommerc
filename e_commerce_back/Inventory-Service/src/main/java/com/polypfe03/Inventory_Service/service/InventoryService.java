package com.polypfe03.Inventory_Service.service;

import com.polypfe03.Inventory_Service.entity.Inventory;
import com.polypfe03.Inventory_Service.repository.InventoryRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public boolean reserveStock(UUID productId, int quantity) {
        Optional<Inventory> inventoryOpt = inventoryRepository.findByProductId(productId);
        if (inventoryOpt.isPresent()) {
            Inventory inventory = inventoryOpt.get();
            if (inventory.getQuantity() >= quantity) {
                inventory.setQuantity(inventory.getQuantity() - quantity);
                inventoryRepository.save(inventory);
                if (inventory.getQuantity() <= inventory.getLowStockThreshold()) {
                    // Log alert
                    System.out.println("Low stock alert for product: " + productId);
                }
                return true;
            }
        }
        return false;
    }

    public int getStock(UUID productId) {
        Optional<Inventory> inventoryOpt = inventoryRepository.findByProductId(productId);
        return inventoryOpt.map(Inventory::getQuantity).orElse(0);
    }

    public void updateStock(UUID productId, int quantity) {
        Optional<Inventory> inventoryOpt = inventoryRepository.findByProductId(productId);
        if (inventoryOpt.isPresent()) {
            Inventory inventory = inventoryOpt.get();
            inventory.setQuantity(quantity);
            inventoryRepository.save(inventory);
        } else {
            Inventory inventory = new Inventory(productId, quantity);
            inventoryRepository.save(inventory);
        }
    }
}