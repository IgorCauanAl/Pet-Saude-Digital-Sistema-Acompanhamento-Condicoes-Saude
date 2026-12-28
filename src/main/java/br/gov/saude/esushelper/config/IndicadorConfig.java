package br.gov.saude.esushelper.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

public record IndicadorConfig(
        boolean ativo,
        @JsonProperty("modulo-puerperio-ativo") Boolean moduloPuerperioAtivo,
        String nome,
        @JsonProperty("diretorio-entrada") String diretorioEntrada,
        @JsonProperty("regex-identificacao") String regexIdentificacao,
        @JsonProperty("janela-gestacao-dias") Integer janelaGestacaoDias,
        @JsonProperty("janela-historico-dias") Integer janelaHistoricoDias,
        @JsonProperty("limite-captacao-precoce-dias") Integer limiteCaptacaoPrecoceDias,
        @JsonProperty("limite-3o-trimestre-dias") Integer limite3oTrimestreDias,
        @JsonProperty("dtpa-ig-min-dias") Integer dtpaIgMinDias,
        @JsonProperty("dtpa-ig-max-dias") Integer dtpaIgMaxDias,
        @JsonProperty("alerta-abandono-ig-semanas-min") Integer alertaAbandonoIgSemanasMin,
        @JsonProperty("alerta-abandono-dias-sem-contato") Integer alertaAbandonoDiasSemContato,
        @JsonProperty("visitas-acs-minimas") Integer visitasAcsMinimas,
        @JsonProperty("consultas-minimas") Integer consultasMinimas,
        @JsonProperty("pa-minimas") Integer paMinimas,
        @JsonProperty("peso-altura-minimos") Integer pesoAlturaMinimos,
        Map<String, Integer> pesos
) {
}
