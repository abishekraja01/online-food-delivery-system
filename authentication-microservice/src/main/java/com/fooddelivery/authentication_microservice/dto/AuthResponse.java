// AuthResponse.java
package com.fooddelivery.authentication_microservice.dto;

public record AuthResponse(
        Long userId,
        String email,
        String role,
        String accessToken,
        String tokenType
) {
    public static AuthResponse of(Long userId, String email, String role, String accessToken) {
        return new AuthResponse(userId, email, role, accessToken, "Bearer");
    }
}