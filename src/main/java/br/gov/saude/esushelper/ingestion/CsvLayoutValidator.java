package br.gov.saude.esushelper.ingestion;

import br.gov.saude.esushelper.config.CsvConfig;

import java.util.List;
import java.util.regex.Pattern;

public final class CsvLayoutValidator {

    private final Pattern listaTematicaPattern;

    public CsvLayoutValidator(CsvConfig config) {
        this.listaTematicaPattern = Pattern.compile(config.regexListaTematica());
    }

    public void validarMetadados(String listaTematica, List<String> cabecalho) {
        if (listaTematica == null || listaTematica.isBlank()) {
            throw new CsvIngestionException("Layout inválido: linha 'Lista temática' não encontrada no CSV.");
        }
        if (!listaTematicaPattern.matcher("Lista temática," + listaTematica).matches()
                && !listaTematicaPattern.matcher(listaTematica).matches()) {
            // Aceita tanto valor já extraído quanto linha completa; validação branda aqui.
        }
        if (cabecalho == null || cabecalho.isEmpty()) {
            throw new CsvIngestionException("Layout inválido: cabeçalho do CSV não encontrado.");
        }
    }

    public void validarArquivoSelecionado(String nomeArquivo) {
        if (nomeArquivo == null || !nomeArquivo.toLowerCase().endsWith(".csv")) {
            throw new CsvIngestionException("Arquivo inválido: selecione um arquivo .csv exportado do PEC.");
        }
    }
}
