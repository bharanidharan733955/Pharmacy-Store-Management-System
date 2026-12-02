package com.pharmacy.practical.exception;

/**
 * Unchecked exception thrown when a referenced catalog or supplier entity does not exist.
 */
public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(String entityType, String id) {
        super(String.format("%s with ID '%s' was not found.", entityType, id));
    }
}

