package com.assignment8.quality.exception;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String email) {
        super("Student email already exists: " + email);
    }
}
