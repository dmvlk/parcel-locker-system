package ru.mirea.postamat.backend.dto;

import ru.mirea.postamat.backend.entity.enums.SizeType;

public record PutParcelRequest(String phone, SizeType size, String lockerAddress) {}