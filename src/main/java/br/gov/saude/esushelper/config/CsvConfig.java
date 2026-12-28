package br.gov.saude.esushelper.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

public record CsvConfig(
        String encoding,
        String delimitador,
        @JsonProperty("dtpa-regex") String dtpaRegex,
        @JsonProperty("detectar-offset-dtpa") boolean detectarOffsetDtpa,
        @JsonProperty("ancora-coluna-dtpa-cabecalho") Integer ancoraColunaDtpaCabecalho,
        @JsonProperty("linha-cabecalho-indice") Integer linhaCabecalhoIndice,
        @JsonProperty("linha-dados-inicio-indice") Integer linhaDadosInicioIndice,
        @JsonProperty("regex-equipe-ine") String regexEquipeIne,
        @JsonProperty("regex-lista-tematica") String regexListaTematica,
        @JsonProperty("regex-data-geracao") String regexDataGeracao,
        @JsonProperty("campos-gestacao") Map<String, Integer> camposGestacao
) {
    public CsvConfig {
        camposGestacao = camposGestacao == null ? Map.of() : Map.copyOf(camposGestacao);
    }
}
