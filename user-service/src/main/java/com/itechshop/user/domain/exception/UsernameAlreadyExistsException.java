package com.itechshop.user.domain.exception;

public class UsernameAlreadyExistsException extends RuntimeException {

    public UsernameAlreadyExistsException(String message) {
        super("Username already exists: " + message);
    }

}
