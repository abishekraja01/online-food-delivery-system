// UserProfileResponse.java
package com.fooddelivery.user_microservice.dto;

import com.fooddelivery.user_microservice.entity.UserProfile;

import java.time.LocalDateTime;

public record UserProfileResponse(
        Long id,
        Long userId,
        String email,
        String fullName,
        String phoneNumber,
        String address,
        String city,
        String pincode,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static UserProfileResponse fromEntity(UserProfile profile) {
        return new UserProfileResponse(
                profile.getId(),
                profile.getUserId(),
                profile.getEmail(),
                profile.getFullName(),
                profile.getPhoneNumber(),
                profile.getAddress(),
                profile.getCity(),
                profile.getPincode(),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}