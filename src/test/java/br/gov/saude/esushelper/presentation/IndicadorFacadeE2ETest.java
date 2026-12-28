package br.gov.saude.esushelper.presentation;

import br.gov.saude.esushelper.config.AppConfig;
import br.gov.saude.esushelper.config.AppConfigLoader;
import br.gov.saude.esushelper.config.SqliteConfig;
import br.gov.saude.esushelper.config.SqlitePragmasConfig;
import br.gov.saude.esushelper.domain.strategy.IndicadorStrategyFactory;
import br.gov.saude.esushelper.ingestion.CsvIngestionService;
import br.gov.saude.esushelper.persistence.ConnectionFactory;
import br.gov.saude.esushelper.persistence.DatabaseBootstrap;
import br.gov.saude.esushelper.persistence.PersistenciaLoteService;
import br.gov.saude.esushelper.presentation.dto.ImportacaoResumoDTO;
import br.gov.saude.esushelper.service.IndicadorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IndicadorFacadeE2ETest {

    @Test
    @DisplayName("E2E/Etapa5 - importa CSV fixture, processa gestação, persiste SQLite e exporta XLSX/PDF")
    void importarCsvComCache_FixtureGestacao_DeveProcessarPersistirEExportar(@TempDir Path tempDir) throws Exception {
        AppConfig base = new AppConfigLoader().load();
        SqliteConfig sqlite = new SqliteConfig(
                tempDir.resolve("e2e.db").toString(),
                new SqlitePragmasConfig(true, "WAL", "NORMAL", 5000, "MEMORY"));
        AppConfig cfg = new AppConfig(base.app(), base.indicadores(), base.equipes(), base.ingestao(), sqlite);

        ConnectionFactory cf = new ConnectionFactory(cfg.sqlite());
        new DatabaseBootstrap(cf).initialize();

        IndicadorStrategyFactory factory = new IndicadorStrategyFactory(List.of(
                new br.gov.saude.esushelper.domain.indicadores.gestacao.GestacaoPuerperioStrategy(cfg),
                new br.gov.saude.esushelper.domain.indicadores.infantil.DesenvolvimentoInfantilStrategy(cfg),
                new br.gov.saude.esushelper.domain.indicadores.idosa.PessoaIdosaStrategy(cfg),
                new br.gov.saude.esushelper.domain.indicadores.diabetes.DiabetesStrategy(cfg),
                new br.gov.saude.esushelper.domain.indicadores.hipertensao.HipertensaoStrategy(cfg),
                new br.gov.saude.esushelper.domain.indicadores.mulher.SaudeDaMulherStrategy(cfg),
                new br.gov.saude.esushelper.domain.indicadores.bucal.SaudeBucalStrategy(cfg)
        ));
        IndicadorService service = new IndicadorService(cfg, new CsvIngestionService(cfg.ingestao().csv()), factory, cf, new PersistenciaLoteService(cfg));
        IndicadorFacade facade = new IndicadorFacade(service);

        Path csv = Path.of("src/test/resources/fixtures/csv/gestacao_puerperio_base.csv");
        IndicadorFacade.ResultadoComResumo r = facade.importarCsvComCache(csv, new br.gov.saude.esushelper.domain.model.ContextoExecucao(java.time.LocalDate.of(2026, 3, 16)));
        ImportacaoResumoDTO dto = r.resumo();

        assertEquals("GESTACAO_PUERPERIO", dto.tipoIndicador());
        assertEquals("PROCESSADO", dto.statusProcessamento());
        assertEquals("Equipe Teste", dto.equipeNome());
        assertEquals("0000123456", dto.equipeIne());
        assertEquals(2, dto.offsetDetectado());
        assertEquals(16, dto.totalGestantes());
        assertFalse(dto.gestantes().isEmpty());
        assertTrue(dto.pontuacaoEquipeMaxima() > 0);
        assertNotNull(dto.classificacaoEquipe());

        try (Connection conn = cf.openConnection(); Statement st = conn.createStatement()) {
            try (ResultSet rs = st.executeQuery("select count(*) from importacao_lote")) { rs.next(); assertEquals(1, rs.getInt(1)); }
            try (ResultSet rs = st.executeQuery("select count(*) from cidadao_registro_base")) { rs.next(); assertEquals(16, rs.getInt(1)); }
            try (ResultSet rs = st.executeQuery("select count(*) from avaliacao_criterio_indicador")) { rs.next(); assertTrue(rs.getInt(1) > 0); }
        }

        Path xlsx = tempDir.resolve("busca-ativa.xlsx");
        Path pdf = tempDir.resolve("busca-ativa.pdf");
        facade.exportarBuscaAtivaXlsx(dto, r.cache(), xlsx);
        facade.exportarBuscaAtivaPdf(dto, r.cache(), pdf);
        assertTrue(Files.exists(xlsx));
        assertTrue(Files.size(xlsx) > 1000);
        assertTrue(Files.exists(pdf));
        assertTrue(Files.size(pdf) > 500);
    }
}
