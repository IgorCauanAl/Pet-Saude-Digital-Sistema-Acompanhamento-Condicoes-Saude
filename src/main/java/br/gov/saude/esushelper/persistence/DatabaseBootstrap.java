package br.gov.saude.esushelper.persistence;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.stream.Collectors;

public final class DatabaseBootstrap {

    private static final List<String> SCHEMA_RESOURCES = List.of(
            "db/migration/V1__init_schema.sql",
            "db/migration/V2__preenchimento_manual.sql"
    );
    private final ConnectionFactory connectionFactory;

    public DatabaseBootstrap(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void initialize() throws SQLException, IOException {
        try (Connection connection = connectionFactory.openConnection();
             Statement statement = connection.createStatement()) {
            for (String resource : SCHEMA_RESOURCES) {
                String sql = loadSchemaSql(resource);
                for (String raw : sql.split(";")) {
                    String stmt = raw.trim();
                    if (stmt.isEmpty()) {
                        continue;
                    }
                    // Skip standalone PRAGMA/BEGIN/COMMIT when executed as script fragments; keep idempotent behavior.
                    // But our script contains them; executing is harmless. We'll execute non-empty statements.
                    statement.execute(stmt);
                }
            }
        }
    }

    private String loadSchemaSql(String resource) throws IOException {
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IOException("Schema SQL não encontrado: " + resource);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }
}
