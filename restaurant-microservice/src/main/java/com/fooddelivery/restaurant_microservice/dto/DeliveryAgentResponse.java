// dto/DeliveryAgentResponse.java
package com.fooddelivery.restaurant_microservice.dto;

import com.fooddelivery.restaurant_microservice.entity.DeliveryAgent;

import java.time.LocalDateTime;

public record DeliveryAgentResponse(
        Long id,
        Long restaurantId,
        String restaurantName,
        String name,
        String phoneNumber,
        String vehicleNumber,
        boolean available,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static DeliveryAgentResponse fromEntity(DeliveryAgent agent) {
        return new DeliveryAgentResponse(
                agent.getId(),
                agent.getRestaurant().getId(),
                agent.getRestaurant().getName(),
                agent.getName(),
                agent.getPhoneNumber(),
                agent.getVehicleNumber(),
                agent.isAvailable(),
                agent.getCreatedAt(),
                agent.getUpdatedAt()
        );
    }
}