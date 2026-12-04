// dto/MenuItemResponse.java
package com.fooddelivery.restaurant_microservice.dto;

import com.fooddelivery.restaurant_microservice.entity.MenuItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MenuItemResponse(
        Long id,
        Long restaurantId,
        String restaurantName,
        String name,
        String description,
        BigDecimal price,
        String category,
        boolean vegetarian,
        boolean available,
        String imageUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static MenuItemResponse fromEntity(MenuItem item) {
        return new MenuItemResponse(
                item.getId(),
                item.getRestaurant().getId(),
                item.getRestaurant().getName(),
                item.getName(),
                item.getDescription(),
                item.getPrice(),
                item.getCategory(),
                item.isVegetarian(),
                item.isAvailable(),
                item.getImageUrl(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}