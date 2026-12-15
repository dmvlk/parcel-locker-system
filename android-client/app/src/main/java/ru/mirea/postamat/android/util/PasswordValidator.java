package ru.mirea.postamat.android.util;

public final class PasswordValidator {
    private PasswordValidator() {}

    public static boolean isValid(String password) {
        return password != null && password.length() >= 6 && password.length() <= 100;
    }
}
