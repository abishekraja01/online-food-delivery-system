// CreateUserProfileRequest.java
package com.fooddelivery.user_microservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateUserProfileRequest(
        @NotNull(message = "User ID is required")
        Long userId,

        @NotBlank(message = "Email is required")
        @Email(message = "Must be a valid email address")
        String email,

        @NotBlank(message = "Full name is required")
        String fullName,

        String phoneNumber,
        String address,
        String city,
        String pincode
) {}