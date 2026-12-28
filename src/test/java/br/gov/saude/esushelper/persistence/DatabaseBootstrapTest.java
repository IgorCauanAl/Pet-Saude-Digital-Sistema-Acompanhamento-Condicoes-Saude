package br.gov.saude.esushelper.persistence;

import br.gov.saude.esushelper.config.SqliteConfig;
import br.gov.saude.esushelper.config.SqlitePragmasConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseBootstrapTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("RNF01/RNF04/02-modelagem - cria schema SQLite V1 com tabelas e PRAGMAs esperados")
    void initialize_DeveCriarSchemaEPragmas() throws Exception {
        Path db = tempDir.resolve("esus-helper-test.db");
        SqliteConfig config = new SqliteConfig(
                db.toString(),
                new SqlitePragmasConfig(true, "WAL", "NORMAL", 5000, "MEMORY")
        );
        ConnectionFactory factory = new ConnectionFactory(config);
        new DatabaseBootstrap(factory).initialize();

        try (Connection conn = factory.openConnection(); Statement st = conn.createStatement()) {
            Set<String> tables = new HashSet<>();
            try (ResultSet rs = st.executeQuery("SELECT name FROM sqlite_master WHERE type='table'")) {
                while (rs.next()) {
                    tables.add(rs.getString("name"));
                }
            }
            assertTrue(tables.contains("importacao_lote"));
            assertTrue(tables.contains("cidadao_registro_base"));
            assertTrue(tables.contains("detalhe_gestacao_puerperio"));
            assertTrue(tables.contains("avaliacao_criterio_indicador"));
            assertTrue(tables.contains("log_auditoria_lgpd"));

            try (ResultSet rs = st.executeQuery("PRAGMA foreign_keys")) {
                assertTrue(rs.next());
                assertEquals(1, rs.getInt(1));
            }
            try (ResultSet rs = st.executeQuery("PRAGMA journal_mode")) {
                assertTrue(rs.next());
                assertEquals("wal", rs.getString(1).toLowerCase());
            }
            try (ResultSet rs = st.executeQuery("PRAGMA synchronous")) {
                assertTrue(rs.next());
                // NORMAL = 1
                assertEquals(1, rs.getInt(1));
            }

            // Verifica indice de busca ativa previsto na modelagem
            Set<String> indexes = new HashSet<>();
            try (ResultSet rs = st.executeQuery("SELECT name FROM sqlite_master WHERE type='index'")) {
                while (rs.next()) {
                    indexes.add(rs.getString("name"));
                }
            }
            assertTrue(indexes.contains("idx_cidadao_lote_indicador"));
            assertTrue(indexes.contains("idx_cidadao_microarea"));
            assertTrue(indexes.contains("idx_detalhe_gestacao_status"));
            assertTrue(indexes.contains("idx_criterio_cidadao"));
        }
    }
}
