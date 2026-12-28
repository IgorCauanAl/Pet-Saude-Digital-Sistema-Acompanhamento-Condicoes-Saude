package br.gov.saude.esushelper.persistence.repository;

import java.sql.*;

public final class CidadaoRegistroRepository {

    public long inserir(Connection conn, long loteId, String tipoIndicador, String nome, String cpf, String cns,
                        String dataNascimentoIso, String microarea, Integer pontuacaoObtida, Integer pontuacaoMaxima,
                        Double percentualAtingido, String classificacao, String rastreioProfissionalJson) throws SQLException {
        String sql = "INSERT INTO cidadao_registro_base (lote_id,tipo_indicador,nome_cidada,cpf,cns,data_nascimento,microarea,pontuacao_obtida,pontuacao_maxima,percentual_atingido,classificacao_desempenho,rastreio_profissional_json) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, loteId);
            ps.setString(2, tipoIndicador);
            ps.setString(3, nome);
            ps.setString(4, cpf);
            ps.setString(5, cns);
            ps.setString(6, dataNascimentoIso);
            ps.setString(7, microarea);
            setInt(ps, 8, pontuacaoObtida);
            setInt(ps, 9, pontuacaoMaxima);
            if (percentualAtingido == null) ps.setNull(10, Types.REAL); else ps.setDouble(10, percentualAtingido);
            ps.setString(11, classificacao);
            ps.setString(12, rastreioProfissionalJson);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("Falha ao obter ID do cidadão.");
    }

    private static void setInt(PreparedStatement ps, int idx, Integer v) throws SQLException {
        if (v == null) ps.setNull(idx, Types.INTEGER); else ps.setInt(idx, v);
    }
}
