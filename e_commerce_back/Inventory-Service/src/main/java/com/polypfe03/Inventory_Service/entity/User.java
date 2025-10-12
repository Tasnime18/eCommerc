package com.polypfe03.Inventory_Service.entity;

import java.util.UUID;

public class User {

    private UUID id;
    private String email;
    private Role role;

    public User() {}

    public User(UUID id, String email, Role role) {
        this.id = id;
        this.email = email;
        this.role = role;
    }

    // Getters and Setters

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public enum Role {
        CLIENT, ADMIN
    }
}