package ru.mirea.postamat.backend.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
}