// service/AuthService.java
package com.fooddelivery.authentication_microservice.service;

import com.fooddelivery.authentication_microservice.dto.AuthResponse;
import com.fooddelivery.authentication_microservice.dto.LoginRequest;
import com.fooddelivery.authentication_microservice.dto.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}