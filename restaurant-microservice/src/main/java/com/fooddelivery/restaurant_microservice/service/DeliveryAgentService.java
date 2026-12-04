// service/DeliveryAgentService.java
package com.fooddelivery.restaurant_microservice.service;

import com.fooddelivery.restaurant_microservice.dto.DeliveryAgentRequest;
import com.fooddelivery.restaurant_microservice.dto.DeliveryAgentResponse;

import java.util.List;

public interface DeliveryAgentService {

    DeliveryAgentResponse addDeliveryAgent(Long ownerId, String role, DeliveryAgentRequest request);

    DeliveryAgentResponse getAgentById(Long agentId);

    List<DeliveryAgentResponse> getAgentsByOwner(Long ownerId, String role);

    List<DeliveryAgentResponse> getAvailableAgentsByRestaurant(Long restaurantId);

    DeliveryAgentResponse updateAvailability(Long agentId, Long ownerId, String role, boolean available);

    void deleteDeliveryAgent(Long agentId, Long ownerId, String role);
}