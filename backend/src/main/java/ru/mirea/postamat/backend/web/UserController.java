package ru.mirea.postamat.backend.web;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.mirea.postamat.backend.dto.*;
import ru.mirea.postamat.backend.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {
    private final UserService service;
    public UserController(UserService service) { this.service = service; }

    @GetMapping
    public List<UserDto> getAll(@RequestParam(required = false) String search) {
        return search == null ? service.getAll() : service.search(search);
    }

    @GetMapping("/{id}")
    public UserDto getById(@PathVariable Integer id) { return service.getById(id); }

    @PostMapping
    public UserDto create(@RequestBody UserCreateRequest req) { return service.create(req); }

    @PutMapping("/{id}")
    public UserDto update(@PathVariable Integer id, @RequestBody UserUpdateRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) { service.delete(id); }
}