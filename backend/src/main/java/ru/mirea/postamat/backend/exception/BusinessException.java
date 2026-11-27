package ru.mirea.postamat.backend.exception;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) { super(message); }
}