// repository/DeliveryAgentRepository.java
package com.fooddelivery.restaurant_microservice.repository;

import com.fooddelivery.restaurant_microservice.entity.DeliveryAgent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryAgentRepository extends JpaRepository<DeliveryAgent, Long> {

    List<DeliveryAgent> findByRestaurantId(Long restaurantId);

    List<DeliveryAgent> findByRestaurantIdAndAvailableTrue(Long restaurantId);

    Optional<DeliveryAgent> findFirstByRestaurantIdAndAvailableTrue(Long restaurantId);
}