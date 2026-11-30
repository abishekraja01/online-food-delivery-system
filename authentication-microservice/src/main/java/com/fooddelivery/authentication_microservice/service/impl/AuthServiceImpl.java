// service/impl/AuthServiceImpl.java
package com.fooddelivery.authentication_microservice.service.impl;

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
        String derivedName = (request.fullName() != null && !request.fullName().isBlank())
                ? request.fullName().trim()
                : normalizedEmail.substring(0, normalizedEmail.indexOf('@'));

        userServiceClient.createUserProfile(new UserServiceClient.CreateUserProfilePayload(
                savedUser.getId(),
                savedUser.getEmail(),
                derivedName,
                request.phoneNumber(),
                request.address(),
                request.city(),
                request.pincode()
        ));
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