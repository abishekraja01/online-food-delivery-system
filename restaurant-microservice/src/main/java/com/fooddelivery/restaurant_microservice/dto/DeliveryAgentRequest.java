// dto/DeliveryAgentRequest.java
package com.fooddelivery.restaurant_microservice.dto;

import jakarta.validation.constraints.NotBlank;

public record DeliveryAgentRequest(
        @NotBlank(message = "Agent name is required")
        String name,

        @NotBlank(message = "Phone number is required")
        String phoneNumber,

        @NotBlank(message = "Vehicle number is required")
        String vehicleNumber,

        Boolean available
) {}