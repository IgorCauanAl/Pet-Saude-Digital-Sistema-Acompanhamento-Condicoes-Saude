package br.gov.saude.esushelper.service;

import br.gov.saude.esushelper.config.AppConfig;
import br.gov.saude.esushelper.domain.model.ContextoExecucao;
import br.gov.saude.esushelper.domain.model.ResultadoIndicador;
import br.gov.saude.esushelper.domain.strategy.IndicadorStrategy;
import br.gov.saude.esushelper.domain.strategy.IndicadorStrategyFactory;
import br.gov.saude.esushelper.ingestion.CsvIngestionException;
import br.gov.saude.esushelper.ingestion.CsvIngestionService;
import br.gov.saude.esushelper.ingestion.model.CsvImportResult;
import br.gov.saude.esushelper.persistence.ConnectionFactory;
import br.gov.saude.esushelper.persistence.PersistenciaLoteService;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;

public final class IndicadorService {

    private final AppConfig config;
    private final CsvIngestionService ingestionService;
    private final IndicadorStrategyFactory factory;
    private final ConnectionFactory connectionFactory;
    private final PersistenciaLoteService persistenciaLoteService;

    public IndicadorService(AppConfig config, CsvIngestionService ingestionService,
                            IndicadorStrategyFactory factory, ConnectionFactory connectionFactory,
                            PersistenciaLoteService persistenciaLoteService) {
        this.config = config;
        this.ingestionService = ingestionService;
        this.factory = factory;
        this.connectionFactory = connectionFactory;
        this.persistenciaLoteService = persistenciaLoteService;
    }

    public ResultadoIndicador importarEProcessar(Path csvPath, boolean arquivoTemporario) {
        return importarEProcessar(csvPath, arquivoTemporario, ContextoExecucao.padrao());
    }

    public ResultadoIndicador importarEProcessar(Path csvPath, boolean arquivoTemporario, ContextoExecucao contexto) {
        CsvImportResult csv = ingestionService.importar(csvPath, arquivoTemporario);
        IndicadorStrategy strategy = factory.resolverPorListaTematica(csv.listaTematica())
                .orElseThrow(() -> new CsvIngestionException("Lista temática não suportada: " + csv.listaTematica()));

        ResultadoIndicador resultado = strategy.processar(csv, contexto);

        // Persistir apenas resultados processados/ativos conforme Fase 1 (gestação ativo). Stubs não persistem lote de cálculo.
        if ("PROCESSADO".equals(resultado.statusProcessamento())) {
            try (Connection conn = connectionFactory.openConnection()) {
                persistenciaLoteService.persistirResultado(conn, csv, resultado);
            } catch (SQLException e) {
                throw new CsvIngestionException("Falha ao persistir resultado no SQLite.", e);
            }
        }
        return resultado;
    }
}
