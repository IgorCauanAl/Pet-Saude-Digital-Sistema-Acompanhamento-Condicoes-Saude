package br.gov.saude.esushelper.persistence.repository;

import java.sql.*;

public final class LogAuditoriaLgpdRepository {
    public void inserir(Connection conn, String acao, String dataHoraIso, String detalhesAnonimizados) throws SQLException {
        String sql = "INSERT INTO log_auditoria_lgpd (acao,data_hora,detalhes_anonimizados) VALUES (?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, acao);
            ps.setString(2, dataHoraIso);
            ps.setString(3, detalhesAnonimizados);
            ps.executeUpdate();
        }
    }
}
