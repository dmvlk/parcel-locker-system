package ru.mirea.postamat.client.util;

import ru.mirea.postamat.client.model.Cell;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class CsvExport {

    public static void exportCells(List<Cell> cells, String path) throws Exception {
        try (PrintWriter pw = new PrintWriter(path, StandardCharsets.UTF_8)) {
            pw.println("ID;Адрес;Номер;Размер;Статус");
            for (Cell c : cells) {
                pw.printf("%d;%s;%d;%s;%s%n",
                        c.getId(), esc(c.getLockerAddress()), c.getCellNumber(),
                        c.getSizeType(), c.getStatus());
            }
        }
    }

    private static String esc(String v) {
        if (v == null) return "";
        return v.replace(";", ",").replace("\n", " ");
    }
    private CsvExport() {}
}