package br.gov.saude.esushelper.domain.strategy;

import java.text.Normalizer;
import java.util.regex.Pattern;

public final class ListaTematicaMatcher {

    private ListaTematicaMatcher() {}

    public static Pattern compilar(String regex) {
        String normalizado = normalizar(regex);
        return Pattern.compile(normalizado, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    public static boolean corresponde(Pattern patternNormalizado, String listaTematica) {
        if (listaTematica == null) return false;
        String valor = normalizar(listaTematica).replaceAll(",+$", "").trim();
        return patternNormalizado.matcher("lista tematica," + valor).matches()
                || patternNormalizado.matcher(valor).matches()
                || patternNormalizado.matcher("lista tematica, " + valor).matches()
                || patternNormalizado.matcher("lista tematica," + valor + ",").matches();
    }

    public static String normalizar(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return n.toLowerCase().trim();
    }
}
