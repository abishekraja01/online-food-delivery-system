// service/impl/DeliveryAgentServiceImpl.java
package com.fooddelivery.restaurant_microservice.service.impl;

import com.fooddelivery.restaurant_microservice.dto.DeliveryAgentRequest;
import com.fooddelivery.restaurant_microservice.dto.DeliveryAgentResponse;
import com.fooddelivery.restaurant_microservice.entity.DeliveryAgent;
import com.fooddelivery.restaurant_microservice.entity.Restaurant;
import com.fooddelivery.restaurant_microservice.exception.ForbiddenOperationException;
import com.fooddelivery.restaurant_microservice.exception.ResourceNotFoundException;
import com.fooddelivery.restaurant_microservice.repository.DeliveryAgentRepository;
import com.fooddelivery.restaurant_microservice.repository.RestaurantRepository;
import com.fooddelivery.restaurant_microservice.service.DeliveryAgentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DeliveryAgentServiceImpl implements DeliveryAgentService {

    private final DeliveryAgentRepository deliveryAgentRepository;
    private final RestaurantRepository restaurantRepository;

    @Override
    @Transactional
    public DeliveryAgentResponse addDeliveryAgent(Long ownerId, String role, DeliveryAgentRequest request) {
        Restaurant restaurant = resolveOwnedRestaurant(ownerId, role);

        DeliveryAgent agent = DeliveryAgent.builder()
                .restaurant(restaurant)
                .name(request.name().trim())
                .phoneNumber(request.phoneNumber().trim())
                .vehicleNumber(request.vehicleNumber().trim())
                .available(request.available() == null || request.available())
                .build();

        return DeliveryAgentResponse.fromEntity(deliveryAgentRepository.save(agent));
    }

    @Override
    @Transactional(readOnly = true)
    public DeliveryAgentResponse getAgentById(Long agentId) {
        DeliveryAgent agent = deliveryAgentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery agent not found with id: " + agentId));
        return DeliveryAgentResponse.fromEntity(agent);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryAgentResponse> getAgentsByOwner(Long ownerId, String role) {
        Restaurant restaurant = resolveOwnedRestaurant(ownerId, role);
        return deliveryAgentRepository.findByRestaurantId(restaurant.getId()).stream()
                .map(DeliveryAgentResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryAgentResponse> getAvailableAgentsByRestaurant(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant not found with id: " + restaurantId);
        }
        return deliveryAgentRepository.findByRestaurantIdAndAvailableTrue(restaurantId).stream()
                .map(DeliveryAgentResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public DeliveryAgentResponse updateAvailability(Long agentId, Long ownerId, String role, boolean available) {
        DeliveryAgent agent = deliveryAgentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery agent not found with id: " + agentId));

        // Verify ownership when called by a restaurant user; allows internal Feign order assignment calls
        if (ownerId != null && "RESTAURANT".equalsIgnoreCase(role)
                && !agent.getRestaurant().getOwnerId().equals(ownerId)) {
            throw new ForbiddenOperationException("You do not have permission to update this delivery agent.");
        }

        agent.setAvailable(available);
        return DeliveryAgentResponse.fromEntity(deliveryAgentRepository.save(agent));
    }

    @Override
    @Transactional
    public void deleteDeliveryAgent(Long agentId, Long ownerId, String role) {
        Restaurant restaurant = resolveOwnedRestaurant(ownerId, role);

        DeliveryAgent agent = deliveryAgentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery agent not found with id: " + agentId));

        if (!agent.getRestaurant().getId().equals(restaurant.getId())) {
            throw new ForbiddenOperationException("You do not have permission to delete this delivery agent.");
        }

        deliveryAgentRepository.delete(agent);
    }

    private Restaurant resolveOwnedRestaurant(Long ownerId, String role) {
        if (!"RESTAURANT".equalsIgnoreCase(role)) {
            throw new ForbiddenOperationException("Only RESTAURANT accounts can manage delivery agents.");
        }
        return restaurantRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found for ownerId: " + ownerId));
    }
}