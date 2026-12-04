// controller/RestaurantController.java
package com.fooddelivery.restaurant_microservice.controller;

import com.fooddelivery.restaurant_microservice.dto.CreateRestaurantRequest;
import com.fooddelivery.restaurant_microservice.dto.RestaurantResponse;
import com.fooddelivery.restaurant_microservice.dto.UpdateRestaurantRequest;
import com.fooddelivery.restaurant_microservice.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;

    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody CreateRestaurantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(restaurantService.createRestaurant(request));
    }

    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getRestaurants(@RequestParam(required = false) String city) {
        return ResponseEntity.ok(restaurantService.getRestaurants(city));
    }

    @GetMapping("/me")
    public ResponseEntity<RestaurantResponse> getMyRestaurant(@RequestHeader("X-User-Id") Long ownerId) {
        return ResponseEntity.ok(restaurantService.getRestaurantByOwnerId(ownerId));
    }

    @PutMapping("/me")
    public ResponseEntity<RestaurantResponse> updateMyRestaurant(
            @RequestHeader("X-User-Id") Long ownerId,
            @RequestHeader(value = "X-User-Role", defaultValue = "") String role,
            @Valid @RequestBody UpdateRestaurantRequest request) {
        return ResponseEntity.ok(restaurantService.updateRestaurantByOwner(ownerId, role, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getRestaurantById(id));
    }
}