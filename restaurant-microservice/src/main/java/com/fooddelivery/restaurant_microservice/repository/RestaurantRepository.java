// repository/RestaurantRepository.java
package com.fooddelivery.restaurant_microservice.repository;

import com.fooddelivery.restaurant_microservice.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    Optional<Restaurant> findByOwnerId(Long ownerId);

    boolean existsByOwnerId(Long ownerId);

    boolean existsByEmail(String email);

    List<Restaurant> findByCityIgnoreCase(String city);
}