package com.vishal.queryTrack.exceptions;

import com.vishal.queryTrack.dto.GenericResponse;
import com.vishal.queryTrack.exceptions.AuthException.InvalidCredentialsException;
import com.vishal.queryTrack.exceptions.AuthException.InvalidRefreshTokenException;
import com.vishal.queryTrack.exceptions.AuthException.UserAlreadyExistsException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<GenericResponse<?>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(GenericResponse.builder()
                        .message("Query Validation failed")
                        .data(errors)
                        .build());
    }

    @ExceptionHandler(QueryValidationException.class)
    public ResponseEntity<GenericResponse<?>> handleQueryValidationException(QueryValidationException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(GenericResponse.builder()
                        .message(ex.getMessage())
                        .build());
    }

    @ExceptionHandler(AuthException.class)
    public ResponseEntity<GenericResponse<?>> handleAuthException(AuthException ex) {
        GenericResponse<?> response = GenericResponse.builder()
            .message(ex.getMessage())
            .build();
        
        HttpStatus status = HttpStatus.UNAUTHORIZED;
        if (ex instanceof UserAlreadyExistsException) {
            status = HttpStatus.CONFLICT;
        }
        else if (ex instanceof InvalidCredentialsException || ex instanceof InvalidRefreshTokenException) {
            status = HttpStatus.BAD_REQUEST;
        }
        
        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<GenericResponse<?>> handleBadCredentialsException(BadCredentialsException ex) {
        GenericResponse<?> response = GenericResponse.builder()
            .message("Invalid Credentials")
            .build();
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<GenericResponse<?>> handleResponseStatusException(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode())
                .body(GenericResponse.builder()
                        .message(ex.getReason())
                        .build());
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<GenericResponse<?>> handleSpringUsernameNotFoundException(UsernameNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(GenericResponse.builder()
                        .message("Invalid credentials")
                        .build());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<GenericResponse<?>> handleIllegalArgumentException(IllegalArgumentException ex) {
        GenericResponse<?> response = GenericResponse.builder()
            .message(ex.getMessage())
            .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<GenericResponse<?>> handleAccessDeniedException(AccessDeniedException ex) {
        GenericResponse<?> response = GenericResponse.builder()
            .message("Access Denied: You do not have the necessary permissions.")
            .build();
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<GenericResponse<?>> handleNoHandlerFoundException(NoHandlerFoundException ex) {
        logger.warn("No handler found for request: {}", ex.getRequestURL());
        GenericResponse<?> response = GenericResponse.builder()
            .message("Resource not found: " + ex.getRequestURL())
            .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<GenericResponse<?>> handleNoResourceFoundException(NoResourceFoundException ex) {
        logger.warn("No resource found for request: {}", ex.getResourcePath());
        GenericResponse<?> response = GenericResponse.builder()
            .message("Resource not found: " + ex.getResourcePath())
            .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<GenericResponse<?>> handleGenericException(Exception ex) {
        logger.error("An unexpected error occurred: ", ex);
        GenericResponse<?> response = GenericResponse.builder()
            .message("An unexpected error occurred")
            .build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}