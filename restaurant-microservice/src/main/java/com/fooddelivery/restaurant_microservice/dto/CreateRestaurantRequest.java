// dto/CreateRestaurantRequest.java
package com.fooddelivery.restaurant_microservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateRestaurantRequest(
        @NotNull(message = "Owner ID is required")
        Long ownerId,

        @NotBlank(message = "Email is required")
        @Email(message = "Must be a valid email address")
        String email,

        @NotBlank(message = "Restaurant name is required")
        String name,

        String description,

        @NotBlank(message = "Cuisine type is required")
        String cuisineType,

        @NotBlank(message = "Address is required")
        String address,

        @NotBlank(message = "City is required")
        String city,

        String phoneNumber,
        Boolean open
) {}