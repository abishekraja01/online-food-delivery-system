// dto/UpdateRestaurantRequest.java
package com.fooddelivery.restaurant_microservice.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateRestaurantRequest(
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