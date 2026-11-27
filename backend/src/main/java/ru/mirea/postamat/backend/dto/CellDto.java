package ru.mirea.postamat.backend.dto;

import ru.mirea.postamat.backend.entity.enums.CellStatus;
import ru.mirea.postamat.backend.entity.enums.SizeType;

public record CellDto(Integer id, String lockerAddress, Integer cellNumber,
                      SizeType sizeType, CellStatus status) {}