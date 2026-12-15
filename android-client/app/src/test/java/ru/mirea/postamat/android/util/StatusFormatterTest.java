package ru.mirea.postamat.android.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class StatusFormatterTest {
    @Test
    public void translatesKnownParcelAndCellStatuses() {
        assertEquals("Ожидает получения", StatusFormatter.parcel("WAITING"));
        assertEquals("Получена", StatusFormatter.parcel("PICKED_UP"));
        assertEquals("Свободна", StatusFormatter.cell("FREE"));
    }

    @Test
    public void preservesUnknownStatusAndHandlesMissingValue() {
        assertEquals("UNKNOWN", StatusFormatter.parcel("UNKNOWN"));
        assertEquals("Неизвестно", StatusFormatter.cell(null));
    }
}
