package br.gov.saude.esushelper.persistence.repository;

import java.sql.*;

public final class ImportacaoLoteRepository {

    public long inserir(Connection conn, String nomeArquivo, String tipoIndicador, String statusProcessamento,
                        String dataGeracaoRelatorio, String unidadeSaude, String equipeNome, String equipeIne,
                        String tipoEquipeAplicado, String usuarioGerador, Integer offsetDetectado, String dataHoraImportacao) throws SQLException {
        String sql = "INSERT INTO importacao_lote (nome_arquivo_original,tipo_indicador,status_processamento,data_geracao_relatorio,unidade_saude,equipe_nome,equipe_ine,tipo_equipe_aplicado,usuario_gerador,offset_detectado,data_hora_importacao) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nomeArquivo);
            ps.setString(2, tipoIndicador);
            ps.setString(3, statusProcessamento);
            ps.setString(4, dataGeracaoRelatorio);
            ps.setString(5, unidadeSaude);
            ps.setString(6, equipeNome);
            ps.setString(7, equipeIne);
            ps.setString(8, tipoEquipeAplicado);
            ps.setString(9, usuarioGerador);
            if (offsetDetectado == null) ps.setNull(10, Types.INTEGER); else ps.setInt(10, offsetDetectado);
            ps.setString(11, dataHoraImportacao);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("Falha ao obter ID do lote importado.");
    }
}
