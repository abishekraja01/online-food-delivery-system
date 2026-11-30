// service/UserService.java
package com.fooddelivery.user_microservice.service;

import com.fooddelivery.user_microservice.dto.CreateUserProfileRequest;
import com.fooddelivery.user_microservice.dto.UpdateUserProfileRequest;
import com.fooddelivery.user_microservice.dto.UserProfileResponse;

import java.util.List;

public interface UserService {

    UserProfileResponse createProfile(CreateUserProfileRequest request);

    UserProfileResponse getProfileByUserId(Long userId);

    UserProfileResponse updateProfile(Long userId, UpdateUserProfileRequest request);

    List<UserProfileResponse> getAllProfiles();
}