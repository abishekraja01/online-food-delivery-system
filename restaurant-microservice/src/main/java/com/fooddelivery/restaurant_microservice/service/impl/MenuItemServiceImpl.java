// service/impl/MenuItemServiceImpl.java
package com.fooddelivery.restaurant_microservice.service.impl;

import com.fooddelivery.restaurant_microservice.dto.MenuItemRequest;
import com.fooddelivery.restaurant_microservice.dto.MenuItemResponse;
import com.fooddelivery.restaurant_microservice.entity.MenuItem;
import com.fooddelivery.restaurant_microservice.entity.Restaurant;
import com.fooddelivery.restaurant_microservice.exception.ForbiddenOperationException;
import com.fooddelivery.restaurant_microservice.exception.ResourceNotFoundException;
import com.fooddelivery.restaurant_microservice.repository.MenuItemRepository;
import com.fooddelivery.restaurant_microservice.repository.RestaurantRepository;
import com.fooddelivery.restaurant_microservice.service.MenuItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuItemServiceImpl implements MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    @Override
    @Transactional
    public MenuItemResponse addMenuItem(Long ownerId, String role, MenuItemRequest request) {
        Restaurant restaurant = resolveOwnedRestaurant(ownerId, role);

        MenuItem item = MenuItem.builder()
                .restaurant(restaurant)
                .name(request.name().trim())
                .description(request.description())
                .price(request.price())
                .category(request.category())
                .vegetarian(request.vegetarian() != null && request.vegetarian())
                .available(request.available() == null || request.available())
                .imageUrl(request.imageUrl())
                .build();

        return MenuItemResponse.fromEntity(menuItemRepository.save(item));
    }

    @Override
    @Transactional(readOnly = true)
    public MenuItemResponse getMenuItemById(Long itemId) {
        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + itemId));
        return MenuItemResponse.fromEntity(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getMenuByRestaurant(Long restaurantId, boolean onlyAvailable) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant not found with id: " + restaurantId);
        }

        List<MenuItem> items = onlyAvailable
                ? menuItemRepository.findByRestaurantIdAndAvailableTrue(restaurantId)
                : menuItemRepository.findByRestaurantId(restaurantId);

        return items.stream()
                .map(MenuItemResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public MenuItemResponse updateMenuItem(Long itemId, Long ownerId, String role, MenuItemRequest request) {
        Restaurant restaurant = resolveOwnedRestaurant(ownerId, role);

        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + itemId));

        if (!item.getRestaurant().getId().equals(restaurant.getId())) {
            throw new ForbiddenOperationException("You do not have permission to modify this menu item.");
        }

        item.setName(request.name().trim());
        item.setDescription(request.description());
        item.setPrice(request.price());
        item.setCategory(request.category());
        if (request.vegetarian() != null) {
            item.setVegetarian(request.vegetarian());
        }
        if (request.available() != null) {
            item.setAvailable(request.available());
        }
        item.setImageUrl(request.imageUrl());

        return MenuItemResponse.fromEntity(menuItemRepository.save(item));
    }

    @Override
    @Transactional
    public void deleteMenuItem(Long itemId, Long ownerId, String role) {
        Restaurant restaurant = resolveOwnedRestaurant(ownerId, role);

        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + itemId));

        if (!item.getRestaurant().getId().equals(restaurant.getId())) {
            throw new ForbiddenOperationException("You do not have permission to delete this menu item.");
        }

        menuItemRepository.delete(item);
    }

    private Restaurant resolveOwnedRestaurant(Long ownerId, String role) {
        if (!"RESTAURANT".equalsIgnoreCase(role)) {
            throw new ForbiddenOperationException("Only RESTAURANT accounts can manage menu items.");
        }
        return restaurantRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found for ownerId: " + ownerId));
    }
}