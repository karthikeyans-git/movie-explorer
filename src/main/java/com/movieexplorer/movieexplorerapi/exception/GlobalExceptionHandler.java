package com.movieexplorer.movieexplorerapi.exception;

import com.movieexplorer.movieexplorerapi.dto.ApiErrorDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDTO> handleValidationError(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }

        ApiErrorDTO body = new ApiErrorDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed. Please check the submitted fields.",
                LocalDateTime.now(),
                fieldErrors
        );

        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiErrorDTO> handleResponseStatus(ResponseStatusException ex) {
        int statusCode = ex.getStatusCode().value();
        String message = ex.getReason() != null ? ex.getReason() : "Request failed";
        ApiErrorDTO body = new ApiErrorDTO(statusCode, message, LocalDateTime.now(), null);

        return ResponseEntity.status(statusCode).body(body);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorDTO> handleBadCredentials(BadCredentialsException ex) {
        ApiErrorDTO body = new ApiErrorDTO(
                HttpStatus.UNAUTHORIZED.value(),
                "Invalid username/email or password",
                LocalDateTime.now(),
                null
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<ApiErrorDTO> handleTmdbResponseError(RestClientResponseException ex) {
        HttpStatus status = ex.getStatusCode().value() == 404
                ? HttpStatus.NOT_FOUND
                : HttpStatus.BAD_GATEWAY;
        String message = status == HttpStatus.NOT_FOUND
                ? "Movie not found on TMDB"
                : "TMDB API error: " + ex.getStatusCode().value();
        ApiErrorDTO body = new ApiErrorDTO(status.value(), message, LocalDateTime.now(), null);

        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<ApiErrorDTO> handleTmdbConnectionError(RestClientException ex) {
        ApiErrorDTO body = new ApiErrorDTO(
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                "Unable to connect to TMDB service right now",
                LocalDateTime.now(),
                null
        );

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorDTO> handleGenericError(Exception ex) {
        log.error("Unhandled exception in API request", ex);
        ApiErrorDTO body = new ApiErrorDTO(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected error occurred",
                LocalDateTime.now(),
                null
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
