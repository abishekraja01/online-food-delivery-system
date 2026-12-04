// exception/ResourceNotFoundException.java
package com.fooddelivery.restaurant_microservice.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}