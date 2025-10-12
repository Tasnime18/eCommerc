package com.polypfe03.Order_Service.dto;

import java.util.UUID;

public class AddToCartRequest {

    private UUID productId;
    private int quantity;

    public AddToCartRequest() {}

    public AddToCartRequest(UUID productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    // Getters and Setters

    public UUID getProductId() {
        return productId;
    }

    public void setProductId(UUID productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}