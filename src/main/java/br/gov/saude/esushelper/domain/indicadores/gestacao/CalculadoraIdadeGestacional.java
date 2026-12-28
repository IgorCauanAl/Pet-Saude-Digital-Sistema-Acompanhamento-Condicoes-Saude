package br.gov.saude.esushelper.domain.indicadores.gestacao;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

public final class CalculadoraIdadeGestacional {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE; // yyyy-MM-dd
    private static final DateTimeFormatter BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public LocalDate parseDataFlexivel(String valor) {
        if (valor == null || valor.isBlank() || "-".equals(valor.trim())) return null;
        String v = valor.trim();
        try { return LocalDate.parse(v, ISO); } catch (DateTimeParseException ignored) {}
        try { return LocalDate.parse(v, BR); } catch (DateTimeParseException ignored) {}
        return null;
    }

    public Integer calcularDias(LocalDate dum, LocalDate referencia) {
        if (dum == null || referencia == null) return null;
        long dias = ChronoUnit.DAYS.between(dum, referencia);
        return (int) dias;
    }

    public Integer calcularSemanas(Integer igDias) {
        if (igDias == null) return null;
        if (igDias < 0) return 0;
        return Math.floorDiv(igDias, 7);
    }
}
