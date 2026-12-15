package ru.mirea.postamat.android.util;

public final class StatusFormatter {
    private StatusFormatter() {}

    public static String parcel(String status) {
        if ("WAITING".equals(status)) return "Ожидает получения";
        if ("PICKED_UP".equals(status)) return "Получена";
        return status == null ? "Неизвестно" : status;
    }

    public static String cell(String status) {
        if ("FREE".equals(status)) return "Свободна";
        if ("OCCUPIED".equals(status)) return "Занята";
        if ("NOT_WORKING".equals(status)) return "Не работает";
        return status == null ? "Неизвестно" : status;
    }
}
