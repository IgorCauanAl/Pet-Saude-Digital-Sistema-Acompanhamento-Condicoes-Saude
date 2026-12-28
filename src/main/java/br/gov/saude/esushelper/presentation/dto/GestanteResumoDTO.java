package br.gov.saude.esushelper.presentation.dto;

public record GestanteResumoDTO(
        String nome,
        String cpfCns,
        String dataNascimento,
        String telefone,
        String microarea,
        String dum,
        String dpp,
        Integer igSemanas,
        Integer igDias,
        String statusCiclo,
        String riscoGestacional,
        String dtpa,
        String sifilis1Tri,
        String hiv1Tri,
        String hepB1Tri,
        String hepC1Tri,
        String sifilis3Tri,
        String hiv3Tri,
        int pontuacaoObtida,
        int pontuacaoMaxima,
        double percentualAtingido,
        String classificacao,
        String pendencias,
        String alertas
) {
}
