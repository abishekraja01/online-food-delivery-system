// UpdateUserProfileRequest.java
package com.fooddelivery.user_microservice.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateUserProfileRequest(
        @NotBlank(message = "Full name is required")
        String fullName,

        String phoneNumber,
        String address,
        String city,
        String pincode
) {}