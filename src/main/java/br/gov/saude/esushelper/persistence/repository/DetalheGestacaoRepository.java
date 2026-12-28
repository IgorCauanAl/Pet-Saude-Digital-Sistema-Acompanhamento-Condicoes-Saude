package br.gov.saude.esushelper.persistence.repository;

import java.sql.*;

public final class DetalheGestacaoRepository {

    public void inserir(Connection conn, long cidadaoRegistroId, String dumIso, String dppDumIso, String dppEcoIso,
                        Integer igSemanas, Integer igDias, String riscoGestacional, String statusCiclo) throws SQLException {
        String sql = "INSERT INTO detalhe_gestacao_puerperio (cidadao_registro_id,dum,dpp_dum,dpp_eco,ig_semanas,ig_dias,risco_gestacional,status_ciclo) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, cidadaoRegistroId);
            ps.setString(2, dumIso);
            ps.setString(3, dppDumIso);
            ps.setString(4, dppEcoIso);
            setInt(ps, 5, igSemanas);
            setInt(ps, 6, igDias);
            ps.setString(7, riscoGestacional);
            ps.setString(8, statusCiclo);
            ps.executeUpdate();
        }
    }

    private static void setInt(PreparedStatement ps, int idx, Integer v) throws SQLException {
        if (v == null) ps.setNull(idx, Types.INTEGER); else ps.setInt(idx, v);
    }
}
