package ru.mirea.postamat.client.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import ru.mirea.postamat.client.model.Cell;

import java.io.FileOutputStream;
import java.util.List;

public final class ExcelExport {

    public static void exportCells(List<Cell> cells, String path) throws Exception {
        try (Workbook wb = new XSSFWorkbook();
             FileOutputStream out = new FileOutputStream(path)) {
            Sheet sheet = wb.createSheet("Ячейки");
            String[] headers = {"ID", "Адрес", "Номер", "Размер", "Статус"};
            Row h = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) h.createCell(i).setCellValue(headers[i]);

            int r = 1;
            for (Cell c : cells) {
                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(c.getId());
                row.createCell(1).setCellValue(c.getLockerAddress());
                row.createCell(2).setCellValue(c.getCellNumber());
                row.createCell(3).setCellValue(String.valueOf(c.getSizeType()));
                row.createCell(4).setCellValue(String.valueOf(c.getStatus()));
            }
            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);
            wb.write(out);
        }
    }
    private ExcelExport() {}
}