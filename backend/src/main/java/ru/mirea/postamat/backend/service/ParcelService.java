package ru.mirea.postamat.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mirea.postamat.backend.dto.*;
import ru.mirea.postamat.backend.entity.CellEntity;
import ru.mirea.postamat.backend.entity.ParcelEntity;
import ru.mirea.postamat.backend.entity.UserEntity;
import ru.mirea.postamat.backend.entity.enums.CellStatus;
import ru.mirea.postamat.backend.entity.enums.ParcelStatus;
import ru.mirea.postamat.backend.exception.BusinessException;
import ru.mirea.postamat.backend.exception.NotFoundException;
import ru.mirea.postamat.backend.mapper.DtoMapper;
import ru.mirea.postamat.backend.repository.CellJpaRepository;
import ru.mirea.postamat.backend.repository.ParcelJpaRepository;
import ru.mirea.postamat.backend.repository.UserJpaRepository;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ParcelService {
    private final ParcelJpaRepository parcels;
    private final CellJpaRepository cells;
    private final UserJpaRepository users;
    private final SecureRandom rnd = new SecureRandom();

    public ParcelService(ParcelJpaRepository parcels, CellJpaRepository cells, UserJpaRepository users) {
        this.parcels = parcels; this.cells = cells; this.users = users;
    }

    public List<ParcelDto> getAll() {
        return parcels.findAll().stream().map(DtoMapper::toDto).toList();
    }

    @Transactional
    public PutParcelResponse putParcel(PutParcelRequest r) {
        if (r.phone() == null || r.phone().isBlank())
            throw new BusinessException("Телефон не может быть пустым");
        if (r.lockerAddress() == null || r.lockerAddress().isBlank())
            throw new BusinessException("Адрес постамата не может быть пустым");
        if (r.size() == null)
            throw new BusinessException("Размер ячейки не указан");

        UserEntity user = users.findByPhone(r.phone().trim())
                .orElseThrow(() -> new NotFoundException("Пользователь с телефоном " + r.phone() + " не найден"));

        CellEntity cell = cells.findFirstByLockerAddressAndSizeTypeAndStatusOrderByCellNumberAsc(
                        r.lockerAddress().trim(), r.size(), CellStatus.FREE)
                .orElseThrow(() -> new BusinessException(
                        "Нет свободных ячеек размера " + r.size() + " в постамате " + r.lockerAddress()));

        cell.setStatus(CellStatus.OCCUPIED);
        cells.save(cell);

        ParcelEntity p = new ParcelEntity();
        p.setCode(generateCode());
        p.setUserId(user.getId());
        p.setCellId(cell.getId());
        p.setStatus(ParcelStatus.WAITING);
        p.setCreatedAt(LocalDateTime.now());
        parcels.save(p);
        return new PutParcelResponse(p.getCode(), DtoMapper.toDto(p));
    }

    @Transactional
    public ParcelDto takeParcel(String code) {
        if (code == null || code.isBlank())
            throw new BusinessException("Код не может быть пустым");
        ParcelEntity p = parcels.findByCode(code.trim())
                .orElseThrow(() -> new NotFoundException("Посылка с кодом " + code + " не найдена"));
        if (p.getStatus() == ParcelStatus.PICKED_UP)
            throw new BusinessException("Эта посылка уже получена");
        if (p.getCellId() != null) {
            cells.findById(p.getCellId()).ifPresent(c -> {
                c.setStatus(CellStatus.FREE);
                cells.save(c);
            });
        }
        p.setStatus(ParcelStatus.PICKED_UP);
        p.setCellId(null);
        parcels.save(p);
        return DtoMapper.toDto(p);
    }

    private String generateCode() {
        for (int i = 0; i < 100; i++) {
            String code = String.valueOf(10000 + rnd.nextInt(90000));
            if (!parcels.existsByCode(code)) return code;
        }
        throw new BusinessException("Не удалось сгенерировать уникальный код");
    }
}