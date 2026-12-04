// service/MenuItemService.java
package com.fooddelivery.restaurant_microservice.service;

import com.fooddelivery.restaurant_microservice.dto.MenuItemRequest;
import com.fooddelivery.restaurant_microservice.dto.MenuItemResponse;

import java.util.List;

public interface MenuItemService {

    MenuItemResponse addMenuItem(Long ownerId, String role, MenuItemRequest request);

    MenuItemResponse getMenuItemById(Long itemId);

    List<MenuItemResponse> getMenuByRestaurant(Long restaurantId, boolean onlyAvailable);

    MenuItemResponse updateMenuItem(Long itemId, Long ownerId, String role, MenuItemRequest request);

    void deleteMenuItem(Long itemId, Long ownerId, String role);
}