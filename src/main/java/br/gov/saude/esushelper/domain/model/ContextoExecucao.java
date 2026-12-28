package br.gov.saude.esushelper.domain.model;

import java.time.LocalDate;

public record ContextoExecucao(LocalDate dataReferencia) {
    public static ContextoExecucao padrao() {
        return new ContextoExecucao(LocalDate.now());
    }
}
