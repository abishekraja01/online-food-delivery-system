// service/RestaurantService.java
package com.fooddelivery.restaurant_microservice.service;

import com.fooddelivery.restaurant_microservice.dto.CreateRestaurantRequest;
import com.fooddelivery.restaurant_microservice.dto.RestaurantResponse;
import com.fooddelivery.restaurant_microservice.dto.UpdateRestaurantRequest;

import java.util.List;

public interface RestaurantService {

    RestaurantResponse createRestaurant(CreateRestaurantRequest request);

    RestaurantResponse getRestaurantById(Long id);

    RestaurantResponse getRestaurantByOwnerId(Long ownerId);

    List<RestaurantResponse> getRestaurants(String city);

    RestaurantResponse updateRestaurantByOwner(Long ownerId, String role, UpdateRestaurantRequest request);
}