// dto/RestaurantResponse.java
package com.fooddelivery.restaurant_microservice.dto;

import com.fooddelivery.restaurant_microservice.entity.Restaurant;

import java.time.LocalDateTime;

public record RestaurantResponse(
        Long id,
        Long ownerId,
        String email,
        String name,
        String description,
        String cuisineType,
        String address,
        String city,
        String phoneNumber,
        Double rating,
        boolean open,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static RestaurantResponse fromEntity(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getOwnerId(),
                restaurant.getEmail(),
                restaurant.getName(),
                restaurant.getDescription(),
                restaurant.getCuisineType(),
                restaurant.getAddress(),
                restaurant.getCity(),
                restaurant.getPhoneNumber(),
                restaurant.getRating(),
                restaurant.isOpen(),
                restaurant.getCreatedAt(),
                restaurant.getUpdatedAt()
        );
    }
}