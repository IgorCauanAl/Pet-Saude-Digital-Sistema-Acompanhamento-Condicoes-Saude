package br.gov.saude.esushelper.persistence;

import br.gov.saude.esushelper.config.SqliteConfig;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class ConnectionFactory {

    private final SqliteConfig config;

    public ConnectionFactory(SqliteConfig config) {
        this.config = config;
    }

    public Connection openConnection() throws SQLException {
        try {
            Path dbPath = Path.of(config.arquivo()).toAbsolutePath().normalize();
            Path parent = dbPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            String url = "jdbc:sqlite:" + dbPath;
            Connection connection = DriverManager.getConnection(url);
            applyPragmas(connection);
            return connection;
        } catch (Exception e) {
            if (e instanceof SQLException se) {
                throw se;
            }
            throw new SQLException("Falha ao abrir conexão SQLite: " + e.getMessage(), e);
        }
    }

    private void applyPragmas(Connection connection) throws SQLException {
        var pragmas = config.pragmas();
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA foreign_keys = " + (pragmas.foreignKeys() ? "ON" : "OFF"));
            st.execute("PRAGMA journal_mode = " + pragmas.journalMode());
            st.execute("PRAGMA synchronous = " + pragmas.synchronous());
            st.execute("PRAGMA busy_timeout = " + pragmas.busyTimeoutMs());
            st.execute("PRAGMA temp_store = " + pragmas.tempStore());
        }
    }
}
