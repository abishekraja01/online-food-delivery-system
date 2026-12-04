package com.fooddelivery.authentication_microservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "restaurant-microservice")
public interface RestaurantServiceClient {

    record CreateRestaurantPayload(
            Long ownerId,
            String email,
            String name,
            String description,
            String cuisineType,
            String address,
            String city,
            String phoneNumber,
            Boolean open
    ) {}

    @PostMapping("/api/restaurants")
    void createRestaurant(@RequestBody CreateRestaurantPayload payload);
}