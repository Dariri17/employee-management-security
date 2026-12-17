package com.example.employees.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String entity, Long id) {
        super(entity + " з id=" + id + " не знайдено");
    }
}
