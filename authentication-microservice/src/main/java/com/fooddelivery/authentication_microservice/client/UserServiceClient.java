package com.fooddelivery.authentication_microservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "user-microservice")
public interface UserServiceClient {

    record CreateUserProfilePayload(
            Long userId,
            String email,
            String fullName,
            String phoneNumber,
            String address,
            String city,
            String pincode
    ) {}

    @PostMapping("/api/users")
    void createUserProfile(@RequestBody CreateUserProfilePayload payload);
}