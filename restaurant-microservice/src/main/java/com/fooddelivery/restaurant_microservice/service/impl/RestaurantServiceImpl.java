// service/impl/RestaurantServiceImpl.java
package com.fooddelivery.restaurant_microservice.service.impl;

import com.fooddelivery.restaurant_microservice.dto.CreateRestaurantRequest;
import com.fooddelivery.restaurant_microservice.dto.RestaurantResponse;
import com.fooddelivery.restaurant_microservice.dto.UpdateRestaurantRequest;
import com.fooddelivery.restaurant_microservice.entity.Restaurant;
import com.fooddelivery.restaurant_microservice.exception.DuplicateResourceException;
import com.fooddelivery.restaurant_microservice.exception.ForbiddenOperationException;
import com.fooddelivery.restaurant_microservice.exception.ResourceNotFoundException;
import com.fooddelivery.restaurant_microservice.repository.RestaurantRepository;
import com.fooddelivery.restaurant_microservice.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;

    @Override
    @Transactional
    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();

        if (restaurantRepository.existsByOwnerId(request.ownerId())) {
            throw new DuplicateResourceException("Restaurant already exists for ownerId: " + request.ownerId());
        }
        if (restaurantRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Restaurant already exists with email: " + normalizedEmail);
        }

        Restaurant restaurant = Restaurant.builder()
                .ownerId(request.ownerId())
                .email(normalizedEmail)
                .name(request.name().trim())
                .description(request.description())
                .cuisineType(request.cuisineType().trim())
                .address(request.address().trim())
                .city(request.city().trim())
                .phoneNumber(request.phoneNumber())
                .open(request.open() == null || request.open())
                .build();

        return RestaurantResponse.fromEntity(restaurantRepository.save(restaurant));
    }

    @Override
    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        return RestaurantResponse.fromEntity(restaurant);
    }

    @Override
    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantByOwnerId(Long ownerId) {
        Restaurant restaurant = restaurantRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found for ownerId: " + ownerId));
        return RestaurantResponse.fromEntity(restaurant);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RestaurantResponse> getRestaurants(String city) {
        List<Restaurant> results = (city != null && !city.isBlank())
                ? restaurantRepository.findByCityIgnoreCase(city.trim())
                : restaurantRepository.findAll();

        return results.stream()
                .map(RestaurantResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public RestaurantResponse updateRestaurantByOwner(Long ownerId, String role, UpdateRestaurantRequest request) {
        if (!"RESTAURANT".equalsIgnoreCase(role)) {
            throw new ForbiddenOperationException("Only RESTAURANT accounts can update restaurant profiles.");
        }

        Restaurant restaurant = restaurantRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found for ownerId: " + ownerId));

        restaurant.setName(request.name().trim());
        restaurant.setDescription(request.description());
        restaurant.setCuisineType(request.cuisineType().trim());
        restaurant.setAddress(request.address().trim());
        restaurant.setCity(request.city().trim());
        restaurant.setPhoneNumber(request.phoneNumber());
        if (request.open() != null) {
            restaurant.setOpen(request.open());
        }

        return RestaurantResponse.fromEntity(restaurantRepository.save(restaurant));
    }
}