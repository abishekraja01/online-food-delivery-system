// DuplicateResourceException.java
package com.fooddelivery.user_microservice.exception;

public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}