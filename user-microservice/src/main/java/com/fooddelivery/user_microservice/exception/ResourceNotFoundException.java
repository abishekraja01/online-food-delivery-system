// ResourceNotFoundException.java
package com.fooddelivery.user_microservice.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}