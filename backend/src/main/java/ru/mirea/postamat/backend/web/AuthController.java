package ru.mirea.postamat.backend.web;

import org.springframework.web.bind.annotation.*;
import ru.mirea.postamat.backend.dto.LoginRequest;
import ru.mirea.postamat.backend.dto.LoginResponse;
import ru.mirea.postamat.backend.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest req) { return auth.login(req); }
}