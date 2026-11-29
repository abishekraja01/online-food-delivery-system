// DuplicateEmailException.java
package com.fooddelivery.authentication_microservice.exception;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String message) {
        super(message);
    }
}