// controller/DeliveryAgentController.java
package com.fooddelivery.restaurant_microservice.controller;

import com.fooddelivery.restaurant_microservice.dto.DeliveryAgentRequest;
import com.fooddelivery.restaurant_microservice.dto.DeliveryAgentResponse;
import com.fooddelivery.restaurant_microservice.service.DeliveryAgentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/delivery-agents")
@RequiredArgsConstructor
public class DeliveryAgentController {

    private final DeliveryAgentService deliveryAgentService;

    @PostMapping
    public ResponseEntity<DeliveryAgentResponse> addDeliveryAgent(
            @RequestHeader("X-User-Id") Long ownerId,
            @RequestHeader(value = "X-User-Role", defaultValue = "") String role,
            @Valid @RequestBody DeliveryAgentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(deliveryAgentService.addDeliveryAgent(ownerId, role, request));
    }

    @GetMapping("/my-fleet")
    public ResponseEntity<List<DeliveryAgentResponse>> getMyFleet(
            @RequestHeader("X-User-Id") Long ownerId,
            @RequestHeader(value = "X-User-Role", defaultValue = "") String role) {
        return ResponseEntity.ok(deliveryAgentService.getAgentsByOwner(ownerId, role));
    }

    @GetMapping("/restaurant/{restaurantId}/available")
    public ResponseEntity<List<DeliveryAgentResponse>> getAvailableAgentsByRestaurant(
            @PathVariable Long restaurantId) {
        return ResponseEntity.ok(deliveryAgentService.getAvailableAgentsByRestaurant(restaurantId));
    }

    @GetMapping("/{agentId}")
    public ResponseEntity<DeliveryAgentResponse> getAgentById(@PathVariable Long agentId) {
        return ResponseEntity.ok(deliveryAgentService.getAgentById(agentId));
    }

    @PatchMapping("/{agentId}/availability")
    public ResponseEntity<DeliveryAgentResponse> updateAvailability(
            @PathVariable Long agentId,
            @RequestParam boolean available,
            @RequestHeader(value = "X-User-Id", required = false) Long ownerId,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        return ResponseEntity.ok(deliveryAgentService.updateAvailability(agentId, ownerId, role, available));
    }

    @DeleteMapping("/{agentId}")
    public ResponseEntity<Void> deleteDeliveryAgent(
            @PathVariable Long agentId,
            @RequestHeader("X-User-Id") Long ownerId,
            @RequestHeader(value = "X-User-Role", defaultValue = "") String role) {
        deliveryAgentService.deleteDeliveryAgent(agentId, ownerId, role);
        return ResponseEntity.noContent().build();
    }
}