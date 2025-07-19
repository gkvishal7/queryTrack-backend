package com.vishal.queryTrack.exceptions;

public class AuthException extends RuntimeException {
    public AuthException(String message) {
        super(message);
    }

    public static class InvalidRefreshTokenException extends AuthException {
        public InvalidRefreshTokenException(String message) {
            super(message);
        }
    }

    public static class UserAlreadyExistsException extends AuthException {
        public UserAlreadyExistsException(String message) {
            super(message);
        }
    }

    public static class InvalidCredentialsException extends AuthException {
        public InvalidCredentialsException(String message) {
            super("Invalid credentials : " + message);
        }
    }

    public static class UserNotFoundException extends AuthException {
        public UserNotFoundException(String message) {
            super(message);
        }
    }
} 