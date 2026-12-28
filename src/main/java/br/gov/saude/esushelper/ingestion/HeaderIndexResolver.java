package br.gov.saude.esushelper.ingestion;

import br.gov.saude.esushelper.domain.strategy.ListaTematicaMatcher;

import java.util.*;

public final class HeaderIndexResolver {

    private static final Map<String, List<String>> ALIASES = new LinkedHashMap<>();
    static {
        ALIASES.put("nome", List.of("nome"));
        ALIASES.put("cpf", List.of("cpf"));
        ALIASES.put("cns", List.of("cns"));
        ALIASES.put("data-nascimento", List.of("data de nascimento"));
        ALIASES.put("telefone", List.of("telefone celular", "telefone de contato", "telefone"));
        ALIASES.put("microarea", List.of("microarea", "microárea"));
        ALIASES.put("meses-desde-ultimo-atendimento", List.of("meses desde a ultima visita domiciliar", "meses desde a última visita domiciliar"));
        ALIASES.put("pa", List.of("ultima medicao de pressao arterial", "última medição de pressão arterial", "pa"));
        ALIASES.put("risco-gestacional", List.of("risco gestacional"));
        ALIASES.put("dum", List.of("dum"));
        ALIASES.put("dpp", List.of("dpp (dum)", "dpp"));
        ALIASES.put("qtd-consultas-pre-natal", List.of("quantidade de atendimentos no pre-natal", "quantidade de atendimentos no pré-natal", "qtd consultas pre-natal", "qtd consultas pré-natal"));
        ALIASES.put("qtd-consultas-ate-12-sem", List.of("quantidade de atendimentos ate 12 semanas no pre-natal", "quantidade de atendimentos até 12 semanas no pré-natal", "qtd consultas ate 12 sem", "qtd consultas até 12 sem"));
        ALIASES.put("data-ultima-consulta-pre-natal", List.of("ultima consulta de pre-natal", "última consulta de pré-natal", "data ultima consulta pre-natal", "data última consulta pré-natal"));
        ALIASES.put("dtpa", List.of("dtpa", "data da ultima vacinacao de dtpa", "data da última vacinação de dtpa"));
        ALIASES.put("qtd-atend-odonto", List.of("quantidade de atendimentos odontologicos no pre-natal", "quantidade de atendimentos odontológicos no pré-natal", "qtd atend odonto"));
        ALIASES.put("qtd-afericoes-pa", List.of("quantidade de medicoes de pressao arterial", "quantidade de medições de pressão arterial", "qtd afericoes pa", "qtd aferições pa"));
        ALIASES.put("qtd-peso-altura-mesmo-dia", List.of("quantidade de medicoes simultaneas de peso e altura", "quantidade de medições simultâneas de peso e altura", "qtd peso+altura mesmo dia", "qtd peso altura mesmo dia"));
        ALIASES.put("sifilis-1-tri", List.of("exame de sifilis no primeiro trimestre", "exame de sifilis no primeiro trimestre)", "exame de sífilis no primeiro trimestre", "exame de sífilis no primeiro trimestre)", "sifilis 1o tri", "sífilis 1º tri"));
        ALIASES.put("hiv-1-tri", List.of("exame de hiv no primeiro trimestre", "hiv 1o tri", "hiv 1º tri"));
        ALIASES.put("hepatite-b-1-tri", List.of("exame de hepatite b no primeiro trimestre", "hepatite b 1o tri", "hepatite b 1º tri"));
        ALIASES.put("hepatite-c-1-tri", List.of("exame de hepatite c no primeiro trimestre", "hepatite c 1o tri", "hepatite c 1º tri"));
        ALIASES.put("sifilis-3-tri", List.of("exame de sifilis no terceiro trimestre", "sifilis 3o tri", "sífilis 3º tri"));
        ALIASES.put("hiv-3-tri", List.of("exame de hiv no terceiro trimestre", "hiv 3o tri", "hiv 3º tri"));
        ALIASES.put("qtd-visitas-acs-tacs", List.of("quantidade de visitas domiciliares no pre-natal", "quantidade de visitas domiciliares no pré-natal", "qtd visitas acs/tacs", "qtd visitas acs tacs"));
    }

    private HeaderIndexResolver() {}

    public static Map<String, Integer> resolver(List<String> cabecalho, Map<String, Integer> fallbackConfig) {
        Map<String, Integer> resolved = new LinkedHashMap<>();
        if (fallbackConfig != null) resolved.putAll(fallbackConfig);
        if (cabecalho == null || cabecalho.isEmpty()) return resolved;

        Map<String, Integer> normalizedHeader = new HashMap<>();
        for (int i = 0; i < cabecalho.size(); i++) {
            String norm = ListaTematicaMatcher.normalizar(limpar(cabecalho.get(i)));
            if (!norm.isBlank() && !normalizedHeader.containsKey(norm)) {
                normalizedHeader.put(norm, i);
            }
        }

        for (Map.Entry<String, List<String>> e : ALIASES.entrySet()) {
            boolean matched = false;
            for (String alias : e.getValue()) {
                Integer idx = normalizedHeader.get(ListaTematicaMatcher.normalizar(alias));
                if (idx != null) {
                    resolved.put(e.getKey(), idx);
                    matched = true;
                    break;
                }
            }
            // Fallback seguro: somente para campos com cabeçalho sabidamente curto/variável.
            if (!matched && "dtpa".equals(e.getKey())) {
                for (Map.Entry<String, Integer> h : normalizedHeader.entrySet()) {
                    String hn = h.getKey();
                    if (hn.equals("dtpa") || hn.contains("vacina dtpa") || hn.contains("vacinacao de dtpa")) {
                        resolved.put(e.getKey(), h.getValue());
                        break;
                    }
                }
            }
        }
        return resolved;
    }

    private static String limpar(String s) {
        if (s == null) return "";
        return s.replace("\u00A0", " ").trim();
    }
}
