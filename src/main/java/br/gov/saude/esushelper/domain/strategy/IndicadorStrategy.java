package br.gov.saude.esushelper.domain.strategy;

import br.gov.saude.esushelper.domain.model.ContextoExecucao;
import br.gov.saude.esushelper.domain.model.ResultadoIndicador;
import br.gov.saude.esushelper.ingestion.model.CsvImportResult;

public interface IndicadorStrategy {
    String chaveYaml();
    boolean ativo();
    boolean suportaListaTematica(String listaTematica);
    ResultadoIndicador processar(CsvImportResult csv, ContextoExecucao contexto);
}
