// service/impl/UserServiceImpl.java
package com.fooddelivery.user_microservice.service.impl;

import com.fooddelivery.user_microservice.dto.CreateUserProfileRequest;
import com.fooddelivery.user_microservice.dto.UpdateUserProfileRequest;
import com.fooddelivery.user_microservice.dto.UserProfileResponse;
import com.fooddelivery.user_microservice.entity.UserProfile;
import com.fooddelivery.user_microservice.exception.DuplicateResourceException;
import com.fooddelivery.user_microservice.exception.ResourceNotFoundException;
import com.fooddelivery.user_microservice.repository.UserProfileRepository;
import com.fooddelivery.user_microservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserProfileRepository userProfileRepository;

    @Override
    @Transactional
    public UserProfileResponse createProfile(CreateUserProfileRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();

        if (userProfileRepository.existsByUserId(request.userId())) {
            throw new DuplicateResourceException("Profile already exists for userId: " + request.userId());
        }
        if (userProfileRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Profile already exists for email: " + normalizedEmail);
        }

        UserProfile profile = UserProfile.builder()
                .userId(request.userId())
                .email(normalizedEmail)
                .fullName(request.fullName().trim())
                .phoneNumber(request.phoneNumber())
                .address(request.address())
                .city(request.city())
                .pincode(request.pincode())
                .build();

        return UserProfileResponse.fromEntity(userProfileRepository.save(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getProfileByUserId(Long userId) {
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found for userId: " + userId));
        return UserProfileResponse.fromEntity(profile);
    }

    @Override
    @Transactional
    public UserProfileResponse updateProfile(Long userId, UpdateUserProfileRequest request) {
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found for userId: " + userId));

        profile.setFullName(request.fullName().trim());
        profile.setPhoneNumber(request.phoneNumber());
        profile.setAddress(request.address());
        profile.setCity(request.city());
        profile.setPincode(request.pincode());

        return UserProfileResponse.fromEntity(userProfileRepository.save(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserProfileResponse> getAllProfiles() {
        return userProfileRepository.findAll().stream()
                .map(UserProfileResponse::fromEntity)
                .toList();
    }
}