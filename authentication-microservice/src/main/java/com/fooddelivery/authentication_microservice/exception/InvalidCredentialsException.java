// InvalidCredentialsException.java
package com.fooddelivery.authentication_microservice.exception;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}