// exception/ForbiddenOperationException.java
package com.fooddelivery.restaurant_microservice.exception;

public class ForbiddenOperationException extends RuntimeException {
    public ForbiddenOperationException(String message) {
        super(message);
    }
}