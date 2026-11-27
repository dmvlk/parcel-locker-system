package ru.mirea.postamat.backend.web;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.mirea.postamat.backend.dto.CellDto;
import ru.mirea.postamat.backend.dto.CellRequest;
import ru.mirea.postamat.backend.service.CellService;

import java.util.List;

@RestController
@RequestMapping("/api/cells")
public class CellController {
    private final CellService service;
    public CellController(CellService service) { this.service = service; }

    @GetMapping
    public List<CellDto> getAll() { return service.getAll(); }

    @GetMapping("/{id}")
    public CellDto getById(@PathVariable Integer id) { return service.getById(id); }

    @GetMapping("/addresses")
    public List<String> addresses() { return service.getAllAddresses(); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public CellDto create(@RequestBody CellRequest req) { return service.create(req); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CellDto update(@PathVariable Integer id, @RequestBody CellRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Integer id) { service.delete(id); }
}