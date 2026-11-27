package ru.mirea.postamat.backend.dto;

import ru.mirea.postamat.backend.entity.enums.Role;

public record UserUpdateRequest(String fullName, String phone,
                                String email, String password, Role role) {}