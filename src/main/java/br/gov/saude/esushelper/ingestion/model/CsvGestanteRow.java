package br.gov.saude.esushelper.ingestion.model;

import java.util.Map;

public record CsvGestanteRow(
        int linhaOrigem,
        String nome,
        String cpf,
        String cns,
        String dataNascimento,
        String microarea,
        String mesesDesdeUltimoAtendimento,
        String pa,
        String riscoGestacional,
        String dum,
        String dpp,
        String qtdConsultasPreNatal,
        String qtdConsultasAte12Sem,
        String dataUltimaConsultaPreNatal,
        String dtpa,
        String qtdAtendOdonto,
        String qtdAfericoesPa,
        String qtdPesoAlturaMesmoDia,
        String sifilis1Tri,
        String hiv1Tri,
        String hepatiteB1Tri,
        String hepatiteC1Tri,
        String sifilis3Tri,
        String hiv3Tri,
        String qtdVisitasAcsTacs,
        Map<String, String> evidenciasBrutas
) {
}
