package br.gov.saude.esushelper.persistence;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DataNormalizador {

    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter BR_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter ISO_DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private DataNormalizador() {}

    public static String toIsoDate(String value) {
        if (value == null) return null;
        String v = value.trim();
        if (v.isEmpty() || "-".equals(v)) return null;
        try { return LocalDate.parse(v, ISO_DATE).format(ISO_DATE); } catch (DateTimeParseException ignored) {}
        try { return LocalDate.parse(v, BR_DATE).format(ISO_DATE); } catch (DateTimeParseException ignored) {}
        return null; // inválido: não persiste formato desconhecido (evita violar CHECK)
    }

    public static String toIsoDateTime(LocalDateTime value) {
        if (value == null) return null;
        return value.format(ISO_DATETIME);
    }
}
