package br.gov.saude.esushelper.persistence.repository;

import java.sql.*;

public final class AvaliacaoCriterioRepository {

    public void inserir(Connection conn, long cidadaoRegistroId, String tipoIndicador, String codigoCriterio,
                        String descricaoCriterio, String statusAvaliacao, int pontosObtidos, int pontosPossiveis,
                        String evidenciaBrutaCsv, String justificativaRegra) throws SQLException {
        String sql = "INSERT INTO avaliacao_criterio_indicador (cidadao_registro_id,tipo_indicador,codigo_criterio,descricao_criterio,status_avaliacao,pontos_obtidos,pontos_possiveis,evidencia_bruta_csv,justificativa_regra) VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, cidadaoRegistroId);
            ps.setString(2, tipoIndicador);
            ps.setString(3, codigoCriterio);
            ps.setString(4, descricaoCriterio);
            ps.setString(5, statusAvaliacao);
            ps.setInt(6, pontosObtidos);
            ps.setInt(7, pontosPossiveis);
            ps.setString(8, evidenciaBrutaCsv);
            ps.setString(9, justificativaRegra);
            ps.executeUpdate();
        }
    }
}
