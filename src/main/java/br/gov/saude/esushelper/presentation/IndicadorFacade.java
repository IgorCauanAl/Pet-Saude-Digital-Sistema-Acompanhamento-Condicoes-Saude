package br.gov.saude.esushelper.presentation;

import br.gov.saude.esushelper.config.AppConfig;
import br.gov.saude.esushelper.domain.model.AvaliacaoCriterio;
import br.gov.saude.esushelper.domain.model.GestanteAvaliacao;
import br.gov.saude.esushelper.domain.model.ResultadoIndicador;
import br.gov.saude.esushelper.domain.service.EquipeScoreService;
import br.gov.saude.esushelper.domain.strategy.IndicadorStrategyFactory;
import br.gov.saude.esushelper.ingestion.CsvIngestionService;
import br.gov.saude.esushelper.persistence.ConnectionFactory;
import br.gov.saude.esushelper.persistence.DatabaseBootstrap;
import br.gov.saude.esushelper.persistence.PersistenciaLoteService;
import br.gov.saude.esushelper.presentation.dto.GestanteResumoDTO;
import br.gov.saude.esushelper.presentation.dto.ImportacaoResumoDTO;
import br.gov.saude.esushelper.reporting.BuscaAtivaPdfExporter;
import br.gov.saude.esushelper.reporting.BuscaAtivaXlsxExporter;
import br.gov.saude.esushelper.service.IndicadorService;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class IndicadorFacade {

    private final IndicadorService indicadorService;
    private final PersistenciaManualService persistenciaManual;
    private final EquipeScoreService equipeScoreService = new EquipeScoreService();
    private final BuscaAtivaXlsxExporter xlsxExporter = new BuscaAtivaXlsxExporter();
    private final BuscaAtivaPdfExporter pdfExporter = new BuscaAtivaPdfExporter();

    public IndicadorFacade(IndicadorService indicadorService) {
        this(indicadorService, null);
    }

    public IndicadorFacade(IndicadorService indicadorService, PersistenciaManualService persistenciaManual) {
        this.indicadorService = indicadorService;
        this.persistenciaManual = persistenciaManual;
    }

    public PersistenciaManualService persistenciaManual() { return persistenciaManual; }

    public static IndicadorFacade criarPadrao(AppConfig config) {
        CsvIngestionService ingestion = new CsvIngestionService(config.ingestao().csv());
        IndicadorStrategyFactory factory = new IndicadorStrategyFactory(List.of(
                new br.gov.saude.esushelper.domain.indicadores.gestacao.GestacaoPuerperioStrategy(config),
                new br.gov.saude.esushelper.domain.indicadores.infantil.DesenvolvimentoInfantilStrategy(config),
                new br.gov.saude.esushelper.domain.indicadores.idosa.PessoaIdosaStrategy(config),
                new br.gov.saude.esushelper.domain.indicadores.diabetes.DiabetesStrategy(config),
                new br.gov.saude.esushelper.domain.indicadores.hipertensao.HipertensaoStrategy(config),
                new br.gov.saude.esushelper.domain.indicadores.mulher.SaudeDaMulherStrategy(config),
                new br.gov.saude.esushelper.domain.indicadores.bucal.SaudeBucalStrategy(config)
        ));
        ConnectionFactory connectionFactory = new ConnectionFactory(config.sqlite());
        DatabaseBootstrap bootstrap = new DatabaseBootstrap(connectionFactory);
        try {
            bootstrap.initialize();
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Falha ao inicializar banco local: " + e.getMessage(), e);
        }
        PersistenciaLoteService persistencia = new PersistenciaLoteService(config);
        IndicadorService service = new IndicadorService(config, ingestion, factory, connectionFactory, persistencia);
        return new IndicadorFacade(service, new PersistenciaManualService(connectionFactory));
    }

    public ImportacaoResumoDTO importarCsv(Path csvPath) {
        ResultadoIndicador resultado = indicadorService.importarEProcessar(csvPath, false);
        return toDto(resultado);
    }

    public Path exportarBuscaAtivaXlsx(ImportacaoResumoDTO resumo, ResultadoIndicadorCache cache, Path destino) throws IOException {
        return xlsxExporter.exportar(cache.resultado, destino);
    }

    public Path exportarBuscaAtivaPdf(ImportacaoResumoDTO resumo, ResultadoIndicadorCache cache, Path destino) throws IOException {
        return pdfExporter.exportar(cache.resultado, destino);
    }

    public ResultadoComResumo importarCsvComCache(Path csvPath) {
        return importarCsvComCache(csvPath, br.gov.saude.esushelper.domain.model.ContextoExecucao.padrao());
    }

    public ResultadoComResumo importarCsvComCache(Path csvPath, br.gov.saude.esushelper.domain.model.ContextoExecucao contexto) {
        ResultadoIndicador resultado = indicadorService.importarEProcessar(csvPath, false, contexto);
        return new ResultadoComResumo(toDto(resultado), new ResultadoIndicadorCache(resultado));
    }

    /** Recalcula score, percentual, classificação e pendências da equipe a partir do resultado em cache. */
    public ImportacaoResumoDTO recalcularEquipe(ResultadoIndicadorCache cache) {
        return cache == null || cache.resultado == null ? null : toDto(cache.resultado);
    }

    private ImportacaoResumoDTO toDto(ResultadoIndicador r) {
        EquipeScoreService.ScoreEquipe score = equipeScoreService.calcular(r.gestantes());
        List<GestanteResumoDTO> gestantes = r.gestantes().stream()
                .sorted(Comparator.comparingDouble(GestanteAvaliacao::percentualAtingido)
                        .thenComparing(g -> g.nome() == null ? "" : g.nome()))
                .map(this::toResumo)
                .collect(Collectors.toList());
        return new ImportacaoResumoDTO(
                r.tipoIndicador().name(),
                r.statusProcessamento(),
                r.mensagem(),
                r.equipeNome(),
                r.equipeIne(),
                r.tipoEquipeAplicado(),
                r.offsetDetectado(),
                r.gestantes().size(),
                score.pontuacaoObtida(),
                score.pontuacaoMaxima(),
                score.percentual(),
                score.classificacao().name(),
                gestantes,
                r.avisos()
        );
    }

    private GestanteResumoDTO toResumo(GestanteAvaliacao g) {
        String cpfCns = notBlank(g.cpf()) ? g.cpf() : nz(g.cns());
        String pendencias = g.criterios().stream()
                .filter(c -> c.statusAvaliacao() != null && "PENDENTE".equals(c.statusAvaliacao().name()))
                .map(AvaliacaoCriterio::codigoCriterio)
                .collect(Collectors.joining(", "));
        String alertas = String.join(" | ", g.alertas());
        return new GestanteResumoDTO(
                nz(g.nome()), cpfCns, nz(g.dataNascimento()), nz(g.telefone()), nz(g.microarea()),
                nz(g.dum()), nz(g.dpp()), g.igSemanas(), g.igDias(),
                g.statusCiclo() == null ? "" : g.statusCiclo().name(),
                nz(g.riscoGestacional()), nz(g.dtpa()),
                nz(g.sifilis1Tri()), nz(g.hiv1Tri()), nz(g.hepB1Tri()), nz(g.hepC1Tri()),
                nz(g.sifilis3Tri()), nz(g.hiv3Tri()),
                g.pontuacaoObtida(), g.pontuacaoMaxima(), g.percentualAtingido(),
                g.classificacaoDesempenho() == null ? "" : g.classificacaoDesempenho().name(),
                pendencias, alertas
        );
    }

    private static String nz(String s) { return s == null ? "" : s; }
    private static boolean notBlank(String s) { return s != null && !s.trim().isEmpty(); }

    public record ResultadoComResumo(ImportacaoResumoDTO resumo, ResultadoIndicadorCache cache) {}
    public static final class ResultadoIndicadorCache { final ResultadoIndicador resultado; public ResultadoIndicadorCache(ResultadoIndicador resultado) { this.resultado = resultado; } }
}
