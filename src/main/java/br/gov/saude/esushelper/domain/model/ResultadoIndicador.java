package br.gov.saude.esushelper.domain.model;

import java.util.List;

public record ResultadoIndicador(
        TipoIndicador tipoIndicador,
        String statusProcessamento,
        String mensagem,
        String equipeNome,
        String equipeIne,
        String tipoEquipeAplicado,
        int offsetDetectado,
        List<GestanteAvaliacao> gestantes,
        List<String> avisos
) {
}
