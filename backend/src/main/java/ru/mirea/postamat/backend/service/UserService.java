package ru.mirea.postamat.backend.service;

import org.springframework.stereotype.Service;
import ru.mirea.postamat.backend.dto.UserCreateRequest;
import ru.mirea.postamat.backend.dto.UserDto;
import ru.mirea.postamat.backend.dto.UserUpdateRequest;
import ru.mirea.postamat.backend.entity.UserEntity;
import ru.mirea.postamat.backend.entity.enums.Role;
import ru.mirea.postamat.backend.exception.BusinessException;
import ru.mirea.postamat.backend.exception.NotFoundException;
import ru.mirea.postamat.backend.mapper.DtoMapper;
import ru.mirea.postamat.backend.repository.UserJpaRepository;
import ru.mirea.postamat.backend.util.PasswordUtil;

import java.util.List;
import java.util.regex.Pattern;

@Service
public class UserService {
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9]{10,15}$");
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UserJpaRepository repo;
    public UserService(UserJpaRepository repo) { this.repo = repo; }

    public List<UserDto> getAll() {
        return repo.findAll().stream().map(DtoMapper::toDto).toList();
    }

    public UserDto getById(Integer id) {
        return DtoMapper.toDto(repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь с ID=" + id + " не найден")));
    }

    public UserDto create(UserCreateRequest r) {
        String name  = validateName(r.fullName());
        String phone = validatePhone(r.phone());
        String email = validateEmail(r.email());
        validatePassword(r.password(), true);

        if (repo.existsByPhone(phone))
            throw new BusinessException("Пользователь с телефоном " + phone + " уже существует");
        if (email != null && repo.existsByEmail(email))
            throw new BusinessException("Пользователь с email " + email + " уже существует");

        UserEntity u = new UserEntity();
        u.setFullName(name);
        u.setPhone(phone);
        u.setEmail(email);
        u.setPasswordHash(PasswordUtil.hash(r.password()));
        u.setRole(r.role() == null ? Role.USER : r.role());
        return DtoMapper.toDto(repo.save(u));
    }

    public UserDto update(Integer id, UserUpdateRequest r) {
        UserEntity u = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь с ID=" + id + " не найден"));
        String name = validateName(r.fullName());
        String phone = validatePhone(r.phone());
        String email = validateEmail(r.email());

        if (repo.existsByPhoneAndIdNot(phone, id))
            throw new BusinessException("Телефон " + phone + " уже занят");
        if (email != null && repo.existsByEmailAndIdNot(email, id))
            throw new BusinessException("Email " + email + " уже занят");

        u.setFullName(name);
        u.setPhone(phone);
        u.setEmail(email);
        if (r.password() != null && !r.password().isBlank()) {
            validatePassword(r.password(), false);
            u.setPasswordHash(PasswordUtil.hash(r.password()));
        }
        if (r.role() != null) u.setRole(r.role());
        return DtoMapper.toDto(repo.save(u));
    }

    public void delete(Integer id) {
        UserEntity u = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь с ID=" + id + " не найден"));
        if (u.getRole() == Role.ADMIN) {
            long admins = repo.findAll().stream().filter(x -> x.getRole() == Role.ADMIN).count();
            if (admins <= 1) throw new BusinessException("Нельзя удалить последнего администратора");
        }
        repo.delete(u);
    }

    public List<UserDto> search(String q) {
        if (q == null || q.isBlank()) return getAll();
        var byPhone = repo.findByPhoneContainingIgnoreCase(q.trim());
        if (!byPhone.isEmpty()) return byPhone.stream().map(DtoMapper::toDto).toList();
        return repo.findByFullNameContainingIgnoreCase(q.trim()).stream().map(DtoMapper::toDto).toList();
    }

    private String validateName(String v) {
        if (v == null || v.isBlank()) throw new BusinessException("ФИО не может быть пустым");
        String t = v.trim();
        if (t.length() > 100) throw new BusinessException("ФИО длиннее 100 символов");
        return t;
    }
    private String validatePhone(String v) {
        if (v == null || v.isBlank()) throw new BusinessException("Телефон не может быть пустым");
        String t = v.trim();
        if (t.length() > 20) throw new BusinessException("Телефон длиннее 20 символов");
        if (!PHONE.matcher(t).matches())
            throw new BusinessException("Телефон: 10–15 цифр, возможно с '+'");
        return t;
    }
    private String validateEmail(String v) {
        if (v == null) return null;
        String t = v.trim();
        if (t.isEmpty()) return null;
        if (t.length() > 100) throw new BusinessException("Email длиннее 100 символов");
        if (!EMAIL.matcher(t).matches()) throw new BusinessException("Некорректный email: " + t);
        return t;
    }
    private void validatePassword(String p, boolean required) {
        if (p == null || p.isEmpty()) {
            if (required) throw new BusinessException("Пароль не может быть пустым");
            return;
        }
        if (p.length() < 6) throw new BusinessException("Пароль короче 6 символов");
        if (p.length() > 100) throw new BusinessException("Пароль длиннее 100 символов");
    }
}