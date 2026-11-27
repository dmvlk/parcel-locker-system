package ru.mirea.postamat.backend.dto;

import ru.mirea.postamat.backend.entity.enums.ParcelStatus;
import java.time.LocalDateTime;

public record ParcelDto(Integer id, String code, Integer userId, Integer cellId,
                        ParcelStatus status, LocalDateTime createdAt) {}