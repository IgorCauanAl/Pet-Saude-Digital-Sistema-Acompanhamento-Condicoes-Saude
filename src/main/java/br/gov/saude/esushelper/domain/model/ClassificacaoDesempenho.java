package br.gov.saude.esushelper.domain.model;

public enum ClassificacaoDesempenho {
    OTIMO,
    BOM,
    SUFICIENTE,
    REGULAR;

    public static ClassificacaoDesempenho porPercentual(double percentual) {
        if (percentual > 75.0) return OTIMO;
        if (percentual > 50.0) return BOM;
        if (percentual > 25.0) return SUFICIENTE;
        return REGULAR;
    }
}
