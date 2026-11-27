package ru.mirea.postamat.backend.dto;

import ru.mirea.postamat.backend.entity.enums.Role;

public record UserDto(Integer id, String fullName, String phone,
                      String email, Role role) {}