// exception/DuplicateResourceException.java
package com.fooddelivery.restaurant_microservice.exception;

public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}