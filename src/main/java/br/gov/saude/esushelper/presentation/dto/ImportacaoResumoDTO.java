package br.gov.saude.esushelper.presentation.dto;

import java.util.List;

public record ImportacaoResumoDTO(
        String tipoIndicador,
        String statusProcessamento,
        String mensagem,
        String equipeNome,
        String equipeIne,
        String tipoEquipeAplicado,
        int offsetDetectado,
        int totalGestantes,
        int totalAvaliadas,
        int pontuacaoEquipeObtida,
        int pontuacaoEquipeMaxima,
        double percentualEquipe,
        String classificacaoEquipe,
        List<GestanteResumoDTO> gestantes,
        List<String> avisos
) {
}
