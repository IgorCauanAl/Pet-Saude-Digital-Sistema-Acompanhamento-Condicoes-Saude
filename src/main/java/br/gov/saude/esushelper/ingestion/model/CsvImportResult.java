package br.gov.saude.esushelper.ingestion.model;

import java.util.List;

public record CsvImportResult(
        String nomeArquivoOriginal,
        String equipeNome,
        String equipeIne,
        String listaTematica,
        String dataGeracaoRelatorio,
        int offsetDetectado,
        List<String> cabecalho,
        List<CsvGestanteRow> registros,
        List<String> avisos
) {
}
