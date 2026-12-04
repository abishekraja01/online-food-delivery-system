package com.fooddelivery.authentication_microservice.service.impl;

import com.fooddelivery.authentication_microservice.client.RestaurantServiceClient;
import com.fooddelivery.authentication_microservice.client.UserServiceClient;
import com.fooddelivery.authentication_microservice.dto.AuthResponse;
import com.fooddelivery.authentication_microservice.dto.LoginRequest;
import com.fooddelivery.authentication_microservice.dto.RegisterRequest;
import com.fooddelivery.authentication_microservice.entity.AuthUser;
import com.fooddelivery.authentication_microservice.entity.Role;
import com.fooddelivery.authentication_microservice.exception.DuplicateEmailException;
import com.fooddelivery.authentication_microservice.exception.InvalidCredentialsException;
import com.fooddelivery.authentication_microservice.repository.AuthUserRepository;
import com.fooddelivery.authentication_microservice.security.JwtService;
import com.fooddelivery.authentication_microservice.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthUserRepository authUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserServiceClient userServiceClient;
    private final RestaurantServiceClient restaurantServiceClient;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();

        if (authUserRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException("Email is already registered: " + normalizedEmail);
        }

        Role assignedRole = (request.role() != null) ? request.role() : Role.CUSTOMER;

        AuthUser newUser = AuthUser.builder()
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.password()))
                .role(assignedRole)
                .build();

        AuthUser savedUser = authUserRepository.save(newUser);
        String defaultName = normalizedEmail.substring(0, normalizedEmail.indexOf('@'));

        if (assignedRole == Role.CUSTOMER) {
            String resolvedFullName = (request.fullName() != null && !request.fullName().isBlank())
                    ? request.fullName().trim()
                    : defaultName;

            userServiceClient.createUserProfile(new UserServiceClient.CreateUserProfilePayload(
                    savedUser.getId(),
                    savedUser.getEmail(),
                    resolvedFullName,
                    request.phoneNumber(),
                    request.address(),
                    request.city(),
                    request.pincode()
            ));
        } else if (assignedRole == Role.RESTAURANT) {
            String resolvedRestaurantName = (request.restaurantName() != null && !request.restaurantName().isBlank())
                    ? request.restaurantName().trim()
                    : defaultName;
            String resolvedCuisine = (request.cuisineType() != null && !request.cuisineType().isBlank())
                    ? request.cuisineType().trim()
                    : "Multi-Cuisine";
            String resolvedAddress = (request.address() != null && !request.address().isBlank())
                    ? request.address().trim()
                    : "Address Pending";
            String resolvedCity = (request.city() != null && !request.city().isBlank())
                    ? request.city().trim()
                    : "Chennai";

            restaurantServiceClient.createRestaurant(new RestaurantServiceClient.CreateRestaurantPayload(
                    savedUser.getId(),
                    savedUser.getEmail(),
                    resolvedRestaurantName,
                    request.description(),
                    resolvedCuisine,
                    resolvedAddress,
                    resolvedCity,
                    request.phoneNumber(),
                    true
            ));
        }

        String token = jwtService.generateToken(savedUser);
        return AuthResponse.of(savedUser.getId(), savedUser.getEmail(), savedUser.getRole().name(), token);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();

        AuthUser user = authUserRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!user.isEnabled() || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String token = jwtService.generateToken(user);
        return AuthResponse.of(user.getId(), user.getEmail(), user.getRole().name(), token);
    }
}