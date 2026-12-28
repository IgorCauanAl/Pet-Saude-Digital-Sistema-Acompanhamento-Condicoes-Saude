package br.gov.saude.esushelper.domain.model;

import java.util.List;

public record GestanteAvaliacao(
        String nome,
        String cpf,
        String cns,
        String dataNascimento,
        String telefone,
        String microarea,
        String dum,
        String dpp,
        Integer igDias,
        Integer igSemanas,
        String riscoGestacional,
        StatusCicloGestacao statusCiclo,
        String tipoEquipe,
        boolean elegivelPontuacaoAtiva,
        int pontuacaoObtida,
        int pontuacaoMaxima,
        double percentualAtingido,
        ClassificacaoDesempenho classificacaoDesempenho,
        String rastreioProfissionalJson,
        String dtpa,
        String sifilis1Tri,
        String hiv1Tri,
        String hepB1Tri,
        String hepC1Tri,
        String sifilis3Tri,
        String hiv3Tri,
        List<AvaliacaoCriterio> criterios,
        List<String> alertas
) {
}
