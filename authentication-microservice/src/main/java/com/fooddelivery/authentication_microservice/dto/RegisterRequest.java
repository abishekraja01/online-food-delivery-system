package com.fooddelivery.authentication_microservice.dto;

import com.fooddelivery.authentication_microservice.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Must be a valid email address")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
        String password,

        Role role,

        // Shared contact & location fields
        String phoneNumber,
        String address,
        String city,

        // Customer-specific fields (routed to user-microservice)
        String fullName,
        String pincode,

        // Restaurant-specific fields (routed to restaurant-microservice)
        String restaurantName,
        String description,
        String cuisineType
) {}