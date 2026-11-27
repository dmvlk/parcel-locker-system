package ru.mirea.postamat.backend.service;

import org.springframework.stereotype.Service;
import ru.mirea.postamat.backend.dto.CellDto;
import ru.mirea.postamat.backend.dto.CellRequest;
import ru.mirea.postamat.backend.entity.CellEntity;
import ru.mirea.postamat.backend.exception.BusinessException;
import ru.mirea.postamat.backend.exception.NotFoundException;
import ru.mirea.postamat.backend.mapper.DtoMapper;
import ru.mirea.postamat.backend.repository.CellJpaRepository;

import java.util.List;

@Service
public class CellService {
    private final CellJpaRepository repo;
    public CellService(CellJpaRepository repo) { this.repo = repo; }

    public List<CellDto> getAll() {
        return repo.findAll().stream().map(DtoMapper::toDto).toList();
    }

    public CellDto getById(Integer id) {
        return DtoMapper.toDto(repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Ячейка с ID=" + id + " не найдена")));
    }

    public CellDto create(CellRequest r) {
        if (r.lockerAddress() == null || r.lockerAddress().isBlank())
            throw new BusinessException("Адрес постамата не может быть пустым");
        CellEntity c = new CellEntity();
        c.setLockerAddress(r.lockerAddress().trim());
        c.setCellNumber(r.cellNumber());
        c.setSizeType(r.sizeType());
        c.setStatus(r.status());
        return DtoMapper.toDto(repo.save(c));
    }

    public CellDto update(Integer id, CellRequest r) {
        if (r.lockerAddress() == null || r.lockerAddress().isBlank())
            throw new BusinessException("Адрес постамата не может быть пустым");
        CellEntity c = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Ячейка с ID=" + id + " не найдена"));
        c.setLockerAddress(r.lockerAddress().trim());
        c.setCellNumber(r.cellNumber());
        c.setSizeType(r.sizeType());
        c.setStatus(r.status());
        return DtoMapper.toDto(repo.save(c));
    }

    public void delete(Integer id) {
        if (!repo.existsById(id))
            throw new NotFoundException("Ячейка с ID=" + id + " не найдена");
        repo.deleteById(id);
    }

    public List<String> getAllAddresses() { return repo.findAllDistinctAddresses(); }
}