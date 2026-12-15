package ru.mirea.postamat.android.util;

public final class PhoneValidator {
    private PhoneValidator() {}

    public static boolean isValid(String phone) {
        if (phone == null) {
            return false;
        }
        String normalized = phone.trim();
        return normalized.matches("\\+?\\d{10,15}");
    }
}
