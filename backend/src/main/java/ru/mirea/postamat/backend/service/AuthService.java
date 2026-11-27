package ru.mirea.postamat.backend.service;

import org.springframework.stereotype.Service;
import ru.mirea.postamat.backend.dto.LoginRequest;
import ru.mirea.postamat.backend.dto.LoginResponse;
import ru.mirea.postamat.backend.entity.UserEntity;
import ru.mirea.postamat.backend.exception.BusinessException;
import ru.mirea.postamat.backend.mapper.DtoMapper;
import ru.mirea.postamat.backend.repository.UserJpaRepository;
import ru.mirea.postamat.backend.security.JwtService;
import ru.mirea.postamat.backend.util.PasswordUtil;

@Service
public class AuthService {
    private final UserJpaRepository users;
    private final JwtService jwt;

    public AuthService(UserJpaRepository users, JwtService jwt) {
        this.users = users; this.jwt = jwt;
    }

    public LoginResponse login(LoginRequest req) {
        if (req.phone() == null || req.phone().isBlank())
            throw new BusinessException("Введите телефон");
        if (req.password() == null || req.password().isBlank())
            throw new BusinessException("Введите пароль");

        UserEntity u = users.findByPhone(req.phone().trim())
                .orElseThrow(() -> new BusinessException("Пользователь не найден"));
        if (u.getPasswordHash() == null || u.getPasswordHash().isBlank())
            throw new BusinessException("Пароль не задан. Обратитесь к администратору");
        if (!PasswordUtil.verify(req.password(), u.getPasswordHash()))
            throw new BusinessException("Неверный пароль");

        return new LoginResponse(jwt.generate(u), DtoMapper.toDto(u));
    }
}