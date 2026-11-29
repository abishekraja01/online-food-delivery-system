package com.fooddelivery.api_gateway.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ErrorResponse(
            LocalDateTime timestamp,
            int status,
            String error,
            String message,
            String path
    ) {}

    @ExceptionHandler(GatewayUnauthorizedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorized(
            GatewayUnauthorizedException ex,
            HttpServletRequest request) {
        return buildResponse(HttpStatus.UNAUTHORIZED, ex.getMessage(), request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            NoResourceFoundException ex,
            HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, "No route or endpoint matches " + request.getRequestURI(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAllExceptions(
            Exception ex,
            HttpServletRequest request) {
        if (isDownstreamUnavailable(ex)) {
            log.warn("Downstream service unavailable for [{}]: {}", request.getRequestURI(), ex.getMessage());
            return buildResponse(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Target downstream service is currently unavailable. Please try again shortly.",
                    request
            );
        }

        if (ex instanceof ResponseStatusException rse) {
            HttpStatus status = HttpStatus.resolve(rse.getStatusCode().value());
            if (status == null) {
                status = HttpStatus.INTERNAL_SERVER_ERROR;
            }
            String message = rse.getReason() != null ? rse.getReason() : status.getReasonPhrase();
            return buildResponse(status, message, request);
        }

        log.error("Unhandled gateway error for [{}]", request.getRequestURI(), ex);
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected gateway error occurred.",
                request
        );
    }

    private boolean isDownstreamUnavailable(Throwable ex) {
        Throwable current = ex;
        while (current != null) {
            if (current instanceof ResourceAccessException || current instanceof IllegalStateException) {
                return true;
            }
            if (current instanceof ResponseStatusException rse && rse.getStatusCode().value() == 503) {
                return true;
            }
            String msg = current.getMessage();
            if (msg != null && (msg.contains("Unable to find instance")
                    || msg.contains("No servers available")
                    || msg.contains("Connection refused")
                    || msg.contains("Service Unavailable"))) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request) {
        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(body);
    }
}