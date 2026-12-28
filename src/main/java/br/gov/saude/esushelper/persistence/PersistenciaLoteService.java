package br.gov.saude.esushelper.persistence;

import br.gov.saude.esushelper.config.AppConfig;
import br.gov.saude.esushelper.domain.model.*;
import br.gov.saude.esushelper.ingestion.model.CsvImportResult;
import br.gov.saude.esushelper.persistence.repository.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

public final class PersistenciaLoteService {

    private final AppConfig config;
    private final ImportacaoLoteRepository loteRepo = new ImportacaoLoteRepository();
    private final CidadaoRegistroRepository cidadaoRepo = new CidadaoRegistroRepository();
    private final DetalheGestacaoRepository detalheRepo = new DetalheGestacaoRepository();
    private final AvaliacaoCriterioRepository criterioRepo = new AvaliacaoCriterioRepository();
    private final LogAuditoriaLgpdRepository lgpdRepo = new LogAuditoriaLgpdRepository();

    public PersistenciaLoteService(AppConfig config) {
        this.config = config;
    }

    public long persistirResultado(Connection conn, CsvImportResult csv, ResultadoIndicador resultado) throws SQLException {
        boolean previousAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            String dataHora = DataNormalizador.toIsoDateTime(LocalDateTime.now());
            String dataGeracao = DataNormalizador.toIsoDate(csv.dataGeracaoRelatorio());
            long loteId = loteRepo.inserir(conn,
                    csv.nomeArquivoOriginal(),
                    resultado.tipoIndicador().name(),
                    resultado.statusProcessamento(),
                    dataGeracao,
                    null,
                    csv.equipeNome(),
                    csv.equipeIne(),
                    resultado.tipoEquipeAplicado(),
                    null,
                    csv.offsetDetectado(),
                    dataHora);

            for (GestanteAvaliacao g : resultado.gestantes()) {
                long cidadaoId = cidadaoRepo.inserir(conn,
                        loteId,
                        resultado.tipoIndicador().name(),
                        g.nome(), g.cpf(), g.cns(),
                        DataNormalizador.toIsoDate(g.dataNascimento()),
                        g.microarea(),
                        g.pontuacaoObtida(),
                        g.pontuacaoMaxima(),
                        g.percentualAtingido(),
                        g.classificacaoDesempenho() == null ? null : g.classificacaoDesempenho().name(),
                        g.rastreioProfissionalJson());

                detalheRepo.inserir(conn, cidadaoId,
                        DataNormalizador.toIsoDate(g.dum()),
                        DataNormalizador.toIsoDate(g.dpp()),
                        null,
                        g.igSemanas(),
                        g.igDias(),
                        g.riscoGestacional(),
                        g.statusCiclo() == null ? null : g.statusCiclo().name());

                for (AvaliacaoCriterio c : g.criterios()) {
                    criterioRepo.inserir(conn, cidadaoId, resultado.tipoIndicador().name(),
                            c.codigoCriterio(), c.descricaoCriterio(), c.statusAvaliacao().name(),
                            c.pontosObtidos(), c.pontosPossiveis(), c.evidenciaBrutaCsv(), c.justificativaRegra());
                }
            }

            lgpdRepo.inserir(conn, "IMPORTACAO_PERSISTIDA", dataHora,
                    "indicador=" + resultado.tipoIndicador().name() + ";registros=" + resultado.gestantes().size() + ";offset=" + csv.offsetDetectado());
            conn.commit();
            return loteId;
        } catch (Exception e) {
            conn.rollback();
            if (e instanceof SQLException se) throw se;
            throw new SQLException("Falha ao persistir lote de importação.", e);
        } finally {
            conn.setAutoCommit(previousAutoCommit);
        }
    }
}
