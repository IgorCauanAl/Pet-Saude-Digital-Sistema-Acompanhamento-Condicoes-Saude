package br.gov.saude.esushelper.domain.model;

public record AvaliacaoCriterio(
        String codigoCriterio,
        String descricaoCriterio,
        StatusAvaliacao statusAvaliacao,
        int pontosObtidos,
        int pontosPossiveis,
        String evidenciaBrutaCsv,
        String justificativaRegra
) {
}
