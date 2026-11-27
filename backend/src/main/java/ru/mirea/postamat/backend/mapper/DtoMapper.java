package ru.mirea.postamat.backend.mapper;

import ru.mirea.postamat.backend.dto.*;
import ru.mirea.postamat.backend.entity.*;

public final class DtoMapper {
    public static UserDto toDto(UserEntity u) {
        return new UserDto(u.getId(), u.getFullName(), u.getPhone(), u.getEmail(), u.getRole());
    }
    public static CellDto toDto(CellEntity c) {
        return new CellDto(c.getId(), c.getLockerAddress(), c.getCellNumber(),
                c.getSizeType(), c.getStatus());
    }
    public static ParcelDto toDto(ParcelEntity p) {
        return new ParcelDto(p.getId(), p.getCode(), p.getUserId(), p.getCellId(),
                p.getStatus(), p.getCreatedAt());
    }
    private DtoMapper() {}
}