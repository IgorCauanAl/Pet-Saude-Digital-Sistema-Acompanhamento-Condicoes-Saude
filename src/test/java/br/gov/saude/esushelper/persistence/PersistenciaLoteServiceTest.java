package br.gov.saude.esushelper.persistence;

import br.gov.saude.esushelper.config.AppConfig;
import br.gov.saude.esushelper.config.AppConfigLoader;
import br.gov.saude.esushelper.domain.model.*;
import br.gov.saude.esushelper.ingestion.model.CsvGestanteRow;
import br.gov.saude.esushelper.ingestion.model.CsvImportResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.*;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PersistenciaLoteServiceTest {

    @Test
    @DisplayName("Integração/RF13/RF16 - persiste lote, gestante, detalhe gestação e critérios no SQLite (datas ISO)")
    void persistirResultado_DeveGravarLoteGestanteCriterios(@TempDir Path tempDir) throws Exception {
        AppConfig base = new AppConfigLoader().load();
        br.gov.saude.esushelper.config.SqlitePragmasConfig pragmas = new br.gov.saude.esushelper.config.SqlitePragmasConfig(true, "WAL", "NORMAL", 5000, "MEMORY");
        AppConfig cfg = new AppConfig(base.app(), base.indicadores(), base.equipes(), base.ingestao(),
                new br.gov.saude.esushelper.config.SqliteConfig("jdbc:sqlite:" + tempDir.resolve("test.db"), pragmas));

        ConnectionFactory connectionFactory = new ConnectionFactory(cfg.sqlite());
        DatabaseBootstrap bootstrap = new DatabaseBootstrap(connectionFactory);
        bootstrap.initialize();

        CsvGestanteRow row = new CsvGestanteRow(27, "Gestante 01", "00000000001", "70000000000001", "01/01/1990", "01", "1", "120/80", "Habitual",
                "2025-10-01", "2026-07-08", "7", "1", "2026-03-10", "D - 10/02/2026 - Vacina dTpa adulto", "1", "7", "7", "SIM", "SIM", "SIM", "SIM", "NAO_SE_APLICA", "NAO_SE_APLICA", "3", Map.of());
        CsvImportResult csv = new CsvImportResult("gestacao_puerperio_base.csv", "Equipe Teste", "0000123456", "Gestação e puerpério", "16/03/2026", 2, List.of(), List.of(row), List.of());

        AvaliacaoCriterio cA = new AvaliacaoCriterio("A", "Captação precoce", StatusAvaliacao.CONCLUIDO, 10, 10, "qtdConsultasAte12Sem=1", "ok");
        AvaliacaoCriterio cH = new AvaliacaoCriterio("H", "3º tri", StatusAvaliacao.AGUARDANDO_JANELA, 0, 9, "sifilis3=NAO_SE_APLICA", "aguardando");
        GestanteAvaliacao g = new GestanteAvaliacao("Gestante 01", "00000000001", "70000000000001", "01/01/1990", "(75) 99999-0000", "01", "2025-10-01", "2026-07-08", 100, 14, "Habitual", StatusCicloGestacao.GESTANTE_ATIVA, "eSF_70", true, 10, 19, 52.63, ClassificacaoDesempenho.BOM, "{\"dum\":\"2025-10-01\"}", "-", "SIM", "SIM", "SIM", "SIM", "-", "-", "7", "1", "2026-03-10", "7", "7", "3", "1", "0", List.of(cA, cH), List.of());
        ResultadoIndicador resultado = new ResultadoIndicador(TipoIndicador.GESTACAO_PUERPERIO, "PROCESSADO", "ok", "Equipe Teste", "0000123456", "eSF_70", 2, List.of(g), List.of());

        PersistenciaLoteService service = new PersistenciaLoteService(cfg);
        try (Connection conn = connectionFactory.openConnection()) {
            long loteId = service.persistirResultado(conn, csv, resultado);
            assertTrue(loteId > 0);

            assertEquals(1, count(conn, "select count(*) from importacao_lote"));
            assertEquals(1, count(conn, "select count(*) from cidadao_registro_base"));
            assertEquals(1, count(conn, "select count(*) from detalhe_gestacao_puerperio"));
            assertEquals(2, count(conn, "select count(*) from avaliacao_criterio_indicador"));
            assertEquals(1, count(conn, "select count(*) from log_auditoria_lgpd"));

            assertEquals("2026-03-16", scalar(conn, "select data_geracao_relatorio from importacao_lote"));
            assertEquals("1990-01-01", scalar(conn, "select data_nascimento from cidadao_registro_base"));
            assertEquals("2025-10-01", scalar(conn, "select dum from detalhe_gestacao_puerperio"));
            assertEquals("2026-07-08", scalar(conn, "select dpp_dum from detalhe_gestacao_puerperio"));
            assertEquals("GESTANTE_ATIVA", scalar(conn, "select status_ciclo from detalhe_gestacao_puerperio"));
            assertEquals("A", scalar(conn, "select codigo_criterio from avaliacao_criterio_indicador order by id limit 1"));
        }
    }

    @Test
    @DisplayName("Integração/Abuso - falha em critério faz rollback (nenhum registro parcial)")
    void persistirResultado_ErroNoMeio_DeveFazerRollback(@TempDir Path tempDir) throws Exception {
        AppConfig base = new AppConfigLoader().load();
        br.gov.saude.esushelper.config.SqlitePragmasConfig pragmas = new br.gov.saude.esushelper.config.SqlitePragmasConfig(true, "WAL", "NORMAL", 5000, "MEMORY");
        AppConfig cfg = new AppConfig(base.app(), base.indicadores(), base.equipes(), base.ingestao(),
                new br.gov.saude.esushelper.config.SqliteConfig("jdbc:sqlite:" + tempDir.resolve("test2.db"), pragmas));
        ConnectionFactory connectionFactory = new ConnectionFactory(cfg.sqlite());
        DatabaseBootstrap bootstrap = new DatabaseBootstrap(connectionFactory);
        bootstrap.initialize();

        CsvImportResult csv = new CsvImportResult("gestacao.csv", "Equipe", "0000123456", "Gestação e puerpério", "16/03/2026", 2, List.of(), List.of(), List.of());
        // violação de UNIQUE duplicando critério (mesmo cidadao+tipo+codigo)
        AvaliacaoCriterio c1 = new AvaliacaoCriterio("A", "Captação", StatusAvaliacao.CONCLUIDO, 10, 10, "ev", "ok");
        AvaliacaoCriterio c2 = new AvaliacaoCriterio("A", "Captação duplicada", StatusAvaliacao.CONCLUIDO, 10, 10, "ev2", "ok2");
        GestanteAvaliacao g = new GestanteAvaliacao("Gestante 01", "1", "2", "1990-01-01", "", "01", "2025-10-01", "2026-07-08", 100, 14, "Habitual", StatusCicloGestacao.GESTANTE_ATIVA, "eSF_70", true, 10, 10, 100.0, ClassificacaoDesempenho.OTIMO, "{}", "", "", "", "", "", "", "", "7","1","2026-03-10","7","7","3","1","0", List.of(c1, c2), List.of());
        ResultadoIndicador resultado = new ResultadoIndicador(TipoIndicador.GESTACAO_PUERPERIO, "PROCESSADO", "ok", "Equipe", "0000123456", "eSF_70", 2, List.of(g), List.of());

        PersistenciaLoteService service = new PersistenciaLoteService(cfg);
        try (Connection conn = connectionFactory.openConnection()) {
            assertThrows(SQLException.class, () -> service.persistirResultado(conn, csv, resultado));
            assertEquals(0, count(conn, "select count(*) from importacao_lote"));
            assertEquals(0, count(conn, "select count(*) from cidadao_registro_base"));
            assertEquals(0, count(conn, "select count(*) from detalhe_gestacao_puerperio"));
            assertEquals(0, count(conn, "select count(*) from avaliacao_criterio_indicador"));
        }
    }

    private static long count(Connection conn, String sql) throws Exception {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) { rs.next(); return rs.getLong(1); }
    }
    private static String scalar(Connection conn, String sql) throws Exception {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) { rs.next(); return rs.getString(1); }
    }
}
