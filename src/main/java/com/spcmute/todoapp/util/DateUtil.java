package com.spcmute.todoapp.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DateUtil {

    public static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private DateUtil() {
    }

    public static String format(LocalDate date) {
        return date == null ? "" : date.format(DISPLAY_FORMAT);
    }

    /**
     * Converte texto no formato dd/MM/yyyy para LocalDate. Retorna null para
     * texto em branco e lanca IllegalArgumentException para texto invalido.
     */
    public static LocalDate parse(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim(), DISPLAY_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data invalida. Use o formato dd/MM/yyyy.", e);
        }
    }
}
