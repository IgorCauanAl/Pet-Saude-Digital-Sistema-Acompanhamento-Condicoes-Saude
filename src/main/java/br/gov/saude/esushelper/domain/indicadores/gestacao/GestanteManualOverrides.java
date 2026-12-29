package br.gov.saude.esushelper.domain.indicadores.gestacao;

/**
 * Complementos/correções manuais (equipe) aplicados sobre a evidência automática do CSV.
 * Campo não vazio = confirmação/ajuste manual (prevalece no cálculo); vazio = usa automático.
 */
public record GestanteManualOverrides(
        String dum,
        String dpp,
        String dtpa,
        String sifilis1Tri,
        String hiv1Tri,
        String hepB1Tri,
        String hepC1Tri,
        String sifilis3Tri,
        String hiv3Tri,
        String qtdConsultasPreNatal,
        String qtdConsultasAte12Sem,
        String dataPrimeiraConsulta,
        String qtdAfericoesPa,
        String qtdPesoAlturaMesmoDia,
        String qtdVisitasAcsTacs,
        String qtdAtendOdonto
) {
    public static GestanteManualOverrides vazio() {
        return new GestanteManualOverrides("", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "");
    }

    public boolean temAlgumOverride() {
        return notBlank(dum) || notBlank(dpp) || notBlank(dtpa)
                || notBlank(sifilis1Tri) || notBlank(hiv1Tri) || notBlank(hepB1Tri) || notBlank(hepC1Tri)
                || notBlank(sifilis3Tri) || notBlank(hiv3Tri)
                || notBlank(qtdConsultasPreNatal) || notBlank(qtdConsultasAte12Sem) || notBlank(dataPrimeiraConsulta)
                || notBlank(qtdAfericoesPa) || notBlank(qtdPesoAlturaMesmoDia)
                || notBlank(qtdVisitasAcsTacs) || notBlank(qtdAtendOdonto);
    }

    private static boolean notBlank(String s) { return s != null && !s.isBlank(); }
}
