package br.gov.saude.esushelper.persistence.repository;

import br.gov.saude.esushelper.persistence.ConnectionFactory;
import br.gov.saude.esushelper.persistence.DataNormalizador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Persistência dos campos manuais preenchidos por paciente.
 * A identidade do registro é estável entre reimportações do CSV (CPF/CNS normalizado ou nome).
 */
public final class PreenchimentoManualRepository {

    public static final String TABELA = "preenchimento_manual_paciente";
    public static final String COLUNA_CHAVE = "chave_paciente";
    public static final String COLUNA_ATUALIZACAO = "data_atualizacao";

    public static final List<String> COLUNAS = List.of(
            COLUNA_CHAVE,
            "nome_cidada", "cpf_cns", "data_nascimento", "telefone", "microarea",
            "dum", "dpp", "ig_semanas", "status_ciclo", "risco_gestacional",
            "dtpa", "sifilis1", "hiv1", "hep_b1", "hep_c1", "sifilis3", "hiv3",
            "classificacao", "percentual", "pendencias_automaticas",
            "acs_responsavel", "status_manual", "pendencias_manuais",
            "c1_data", "c1_pa", "c1_peso", "c1_altura", "c1_profissional",
            "c2_data", "c2_pa", "c2_peso", "c2_altura", "c2_profissional",
            "c3_data", "c3_pa", "c3_peso", "c3_altura", "c3_profissional",
            "c4_data", "c4_pa", "c4_peso", "c4_altura", "c4_profissional",
            "c5_data", "c5_pa", "c5_peso", "c5_altura", "c5_profissional",
            "c6_data", "c6_pa", "c6_peso", "c6_altura", "c6_profissional",
            "c7_data", "c7_pa", "c7_peso", "c7_altura", "c7_profissional",
            "visita1", "visita2", "visita3", "odonto_data",
            // V3: overrides manuais com efeito no cálculo (C3)
            "dum_manual", "dpp_manual", "dtpa_manual",
            "sifilis1_manual", "hiv1_manual", "hep_b1_manual", "hep_c1_manual",
            "sifilis3_manual", "hiv3_manual",
            "qtd_consultas_pre_natal_manual", "qtd_consultas_12sem_manual", "data_primeira_consulta_manual",
            "qtd_pa_manual", "qtd_peso_altura_manual", "qtd_visitas_acs_manual", "qtd_odonto_manual",
            // V3/Fase C: origem efetiva rastreável
            "rastreabilidade",
            COLUNA_ATUALIZACAO
    );

    private final ConnectionFactory connectionFactory;
    private final LogAuditoriaLgpdRepository auditoria = new LogAuditoriaLgpdRepository();

    public PreenchimentoManualRepository(ConnectionFactory connectionFactory) {
        this.connectionFactory = Objects.requireNonNull(connectionFactory, "connectionFactory");
    }

    /** Chave estável: dígitos do CPF/CNS quando disponível; caso contrário, nome normalizado. */
    public static String chavePaciente(String cpfCns, String nome) {
        String documento = somenteDigitos(cpfCns);
        if (!documento.isEmpty()) {
            return "DOC:" + documento;
        }
        String nomeNormalizado = nome == null ? "" : nome.trim()
                .toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        return "NOME:" + nomeNormalizado;
    }

    public void salvarTodos(List<Map<String, String>> registros) throws SQLException {
        if (registros == null || registros.isEmpty()) {
            return;
        }
        executarUpsert(registros, "PREENCHIMENTO_MANUAL_SALVAR_TODOS",
                "Registros de preenchimento manual gravados: " + registros.size());
    }

    public void salvarUm(Map<String, String> registro) throws SQLException {
        if (registro == null) {
            return;
        }
        executarUpsert(List.of(registro), "PREENCHIMENTO_MANUAL_SALVAR_PACIENTE",
                "Registro individual de preenchimento manual atualizado");
    }

    public List<Map<String, String>> carregarTodos() throws SQLException {
        String sql = "SELECT * FROM " + TABELA + " ORDER BY nome_cidada ASC, " + COLUNA_CHAVE + " ASC";
        List<Map<String, String>> resultado = new ArrayList<>();
        try (Connection conn = connectionFactory.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData meta = rs.getMetaData();
            int colunas = meta.getColumnCount();
            while (rs.next()) {
                Map<String, String> linha = new LinkedHashMap<>();
                for (int i = 1; i <= colunas; i++) {
                    linha.put(meta.getColumnLabel(i).toLowerCase(Locale.ROOT), rs.getString(i));
                }
                resultado.add(linha);
            }
        }
        return resultado;
    }

    private void executarUpsert(List<Map<String, String>> registros, String acaoAuditoria, String detalhes)
            throws SQLException {
        String sql = sqlUpsert();
        String agora = DataNormalizador.toIsoDateTime(LocalDateTime.now());
        try (Connection conn = connectionFactory.openConnection()) {
            boolean autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Map<String, String> registro : registros) {
                    for (int i = 0; i < COLUNAS.size(); i++) {
                        String coluna = COLUNAS.get(i);
                        String valor = COLUNA_ATUALIZACAO.equals(coluna)
                                ? agora
                                : registro.getOrDefault(coluna, "");
                        if (valor == null) {
                            valor = "";
                        }
                        ps.setString(i + 1, valor);
                    }
                    ps.addBatch();
                }
                ps.executeBatch();
                auditoria.inserir(conn, acaoAuditoria, agora, detalhes);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommit);
            }
        }
    }

    private static String sqlUpsert() {
        StringBuilder sql = new StringBuilder("INSERT INTO ").append(TABELA).append(" (");
        for (int i = 0; i < COLUNAS.size(); i++) {
            if (i > 0) sql.append(", ");
            sql.append(COLUNAS.get(i));
        }
        sql.append(") VALUES (");
        for (int i = 0; i < COLUNAS.size(); i++) {
            if (i > 0) sql.append(", ");
            sql.append('?');
        }
        sql.append(") ON CONFLICT(").append(COLUNA_CHAVE).append(") DO UPDATE SET ");
        boolean primeiro = true;
        for (String coluna : COLUNAS) {
            if (COLUNA_CHAVE.equals(coluna)) {
                continue;
            }
            if (!primeiro) sql.append(", ");
            sql.append(coluna).append(" = excluded.").append(coluna);
            primeiro = false;
        }
        return sql.toString();
    }

    private static String somenteDigitos(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.replaceAll("\\D", "");
    }
}
