package br.gov.saude.esushelper.domain.indicadores.infantil;

import br.gov.saude.esushelper.config.AppConfig;
import br.gov.saude.esushelper.domain.model.*;
import br.gov.saude.esushelper.domain.strategy.IndicadorStrategy;
import br.gov.saude.esushelper.ingestion.model.CsvImportResult;
import java.util.List;
import java.util.regex.Pattern;

public final class DesenvolvimentoInfantilStrategy implements IndicadorStrategy {
    private final AppConfig appConfig; private final Pattern pattern;
    public DesenvolvimentoInfantilStrategy(AppConfig appConfig) { this.appConfig = appConfig; this.pattern = br.gov.saude.esushelper.domain.strategy.ListaTematicaMatcher.compilar(appConfig.indicadores().get("desenvolvimento-infantil").regexIdentificacao()); }
    public String chaveYaml() { return "desenvolvimento-infantil"; }
    public boolean ativo() { return false; }
    public boolean suportaListaTematica(String listaTematica) { return br.gov.saude.esushelper.domain.strategy.ListaTematicaMatcher.corresponde(pattern, listaTematica); }
    public ResultadoIndicador processar(CsvImportResult csv, ContextoExecucao contexto) { return stub(csv, TipoIndicador.DESENVOLVIMENTO_INFANTIL, "Desenvolvimento Infantil"); }
    public static ResultadoIndicador stub(CsvImportResult csv, TipoIndicador tipo, String nome) { return new ResultadoIndicador(tipo, "NAO_ATIVO_FASE_ATUAL", "Indicador '" + nome + "' reconhecido, mas não está ativo na Fase 1. Nenhum cálculo foi executado.", csv.equipeNome(), csv.equipeIne(), "NAO_INFORMADO", csv.offsetDetectado(), List.of(), List.of("Importação reconhecida como " + nome + " (stub/inativo na Fase 1).")); }
}
