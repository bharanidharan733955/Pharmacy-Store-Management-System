package com.pharmacy.practical.exception;

public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(String entityType, String id) {
        super(String.format("%s with ID '%s' was not found.", entityType, id));
    }
}
