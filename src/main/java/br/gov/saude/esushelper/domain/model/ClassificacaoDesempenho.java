package br.gov.saude.esushelper.domain.model;

public enum ClassificacaoDesempenho {
    OTIMO,
    BOM,
    SUFICIENTE,
    REGULAR,
    NAO_AVALIADO;

    public static ClassificacaoDesempenho porPercentual(double percentual) {
        return porPercentual(percentual, true);
    }

    /**
     * Classifica o desempenho. Quando não há denominador (sem dados suficientes para avaliar),
     * retorna NAO_AVALIADO em vez de REGULAR (0% real permanece REGULAR).
     */
    public static ClassificacaoDesempenho porPercentual(double percentual, boolean avaliavel) {
        if (!avaliavel) return NAO_AVALIADO;
        if (percentual > 75.0) return OTIMO;
        if (percentual > 50.0) return BOM;
        if (percentual > 25.0) return SUFICIENTE;
        return REGULAR;
    }

    public String rotulo() {
        return switch (this) {
            case NAO_AVALIADO -> "NÃO AVALIADO";
            default -> name();
        };
    }
}
