package ru.mirea.postamat.android.security;

import ru.mirea.postamat.android.model.UserDto;

public final class SessionManager {
    private static volatile String accessToken;
    private static volatile UserDto user;

    private SessionManager() {}

    public static synchronized void start(String token, UserDto currentUser) {
        if (token == null || token.trim().isEmpty() || currentUser == null) {
            throw new IllegalArgumentException("Для входа нужен токен и пользователь");
        }
        accessToken = token;
        user = currentUser;
    }

    public static String accessToken() {
        return accessToken;
    }

    public static UserDto user() {
        return user;
    }

    public static synchronized void clear() {
        accessToken = null;
        user = null;
    }
}
