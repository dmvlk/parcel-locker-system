package ru.mirea.postamat.backend.dto;

public record LoginResponse(String token, UserDto user) {}