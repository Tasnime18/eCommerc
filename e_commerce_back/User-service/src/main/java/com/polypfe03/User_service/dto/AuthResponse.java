package com.polypfe03.User_service.dto;

import com.polypfe03.User_service.entity.User;

public class AuthResponse {

    private String token;
    private UserResponse user;

    public AuthResponse() {}

    public AuthResponse(String token, User user) {
        this.token = token;
        this.user = UserResponse.fromUser(user);
    }

    // Getters and Setters

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public UserResponse getUser() {
        return user;
    }

    public void setUser(UserResponse user) {
        this.user = user;
    }
}