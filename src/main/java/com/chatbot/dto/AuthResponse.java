package com.chatbot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String tokenType = "Bearer";
    private String username;
    private String email;
    private String fullName;
    private boolean success;
    private String message;

    public static AuthResponse success(String token, String username, String email, String fullName) {
        AuthResponse resp = new AuthResponse();
        resp.setToken(token);
        resp.setTokenType("Bearer");
        resp.setUsername(username);
        resp.setEmail(email);
        resp.setFullName(fullName);
        resp.setSuccess(true);
        resp.setMessage("Authentication successful");
        return resp;
    }

    public static AuthResponse failure(String message) {
        AuthResponse resp = new AuthResponse();
        resp.setSuccess(false);
        resp.setMessage(message);
        return resp;
    }
}