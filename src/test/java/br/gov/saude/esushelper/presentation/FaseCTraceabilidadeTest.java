package br.gov.saude.esushelper.presentation;

import br.gov.saude.esushelper.config.AppConfig;
import br.gov.saude.esushelper.config.AppConfigLoader;
import br.gov.saude.esushelper.config.SqliteConfig;
import br.gov.saude.esushelper.config.SqlitePragmasConfig;
import br.gov.saude.esushelper.domain.model.ContextoExecucao;
import br.gov.saude.esushelper.domain.strategy.IndicadorStrategyFactory;
import br.gov.saude.esushelper.ingestion.CsvIngestionService;
import br.gov.saude.esushelper.persistence.ConnectionFactory;
import br.gov.saude.esushelper.persistence.DatabaseBootstrap;
import br.gov.saude.esushelper.persistence.PersistenciaLoteService;
import br.gov.saude.esushelper.presentation.dto.GestanteLinhaVM;
import br.gov.saude.esushelper.presentation.dto.GestanteResumoDTO;
import br.gov.saude.esushelper.service.IndicadorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FaseCTraceabilidadeTest {

    private IndicadorFacade criarFacade(Path tempDir) throws Exception {
        AppConfig base = new AppConfigLoader().load();
        SqliteConfig sqlite = new SqliteConfig(
                tempDir.resolve("fase-c.db").toString(),
                new SqlitePragmasConfig(true, "WAL", "NORMAL", 5000, "MEMORY"));
        AppConfig cfg = new AppConfig(base.app(), base.indicadores(), base.equipes(), base.ingestao(), sqlite);
        ConnectionFactory cf = new ConnectionFactory(cfg.sqlite());
        new DatabaseBootstrap(cf).initialize();
        IndicadorStrategyFactory factory = new IndicadorStrategyFactory(List.of(
                new br.gov.saude.esushelper.domain.indicadores.gestacao.GestacaoPuerperioStrategy(cfg)
        ));
        IndicadorService service = new IndicadorService(cfg, new CsvIngestionService(cfg.ingestao().csv()),
                factory, cf, new PersistenciaLoteService(cfg));
        return new IndicadorFacade(service, new PersistenciaManualService(cf), cfg);
    }

    @Test
    @DisplayName("Fase C - origem efetiva (MANUAL/CSV/SEM EVIDÊNCIA), comparativo e limpeza sem acumular override")
    void rastreabilidade_DeveExibirOrigemEfetivaERestaurarAutomatico(@TempDir Path tempDir) throws Exception {
        IndicadorFacade facade = criarFacade(tempDir);
        LocalDate ref = LocalDate.of(2026, 3, 16);
        IndicadorFacade.ResultadoComResumo base = facade.importarCsvComCache(
                Path.of("src/test/resources/fixtures/csv/gestacao_puerperio_base.csv"),
                new ContextoExecucao(ref));
        int scoreBase = base.resumo().pontuacaoEquipeObtida();
        assertTrue(scoreBase > 0);

        GestanteResumoDTO primeiro = base.resumo().gestantes().get(0);
        GestanteLinhaVM vm = GestanteLinhaVM.from(primeiro);
        assertEquals("CSV", vm.getOrigemDados());
        assertFalse(vm.temOverrideManual());

        vm.qtdConsultasPreNatalManualProperty().set("7");
        vm.qtdConsultasAte12SemManualProperty().set("1");
        facade.aplicarOverrideManual(base.cache(), vm, ref);

        assertEquals(2, vm.contarOverridesManuais());
        assertTrue(vm.temOverrideManual());
        assertTrue(vm.getOrigemDados().contains("MANUAL (2)"),
                "Origem resumida deve evidenciar os campos manuais");
        assertTrue(vm.getRastreabilidade().contains("Fonte efetiva:"));
        assertTrue(vm.getRastreabilidade().contains("Consultas pré-natal=MANUAL"));
        assertTrue(vm.getRastreabilidade().contains("Consultas até 12 sem=MANUAL"));
        assertTrue(vm.getComparativoAutomatico().contains("Consultas pré-natal: CSV="));
        assertTrue(vm.getComparativoAutomatico().contains("→ MANUAL=7"));
        assertTrue(vm.baseAutomatica().containsKey("DUM"));
        assertTrue(base.resumo().pontuacaoEquipeObtida() >= scoreBase);

        // Limpeza do complemento restaura exatamente o estado automático (sem acumulação).
        vm.limparOverridesManuais();
        assertEquals("", vm.getComparativoAutomatico());
        assertEquals("CSV", vm.getOrigemDados());
        facade.aplicarOverrideManual(base.cache(), vm, ref);
        assertEquals(scoreBase, base.resumo().pontuacaoEquipeObtida(),
                "Ao limpar o manual, o score deve voltar ao valor automático exato");
        assertFalse(vm.getRastreabilidade().contains("=MANUAL"));

        // Reaplicação do mesmo valor não acumula pontos.
        vm.qtdConsultasPreNatalManualProperty().set("7");
        facade.aplicarOverrideManual(base.cache(), vm, ref);
        int scoreComManual = base.resumo().pontuacaoEquipeObtida();
        vm.qtdConsultasPreNatalManualProperty().set("");
        facade.aplicarOverrideManual(base.cache(), vm, ref);
        vm.qtdConsultasPreNatalManualProperty().set("7");
        facade.aplicarOverrideManual(base.cache(), vm, ref);
        assertEquals(scoreComManual, base.resumo().pontuacaoEquipeObtida(),
                "Reaplicar o mesmo override deve produzir o mesmo score");
    }

    @Test
    @DisplayName("Fase C - rastreabilidade e overrides manuais sobrevivem ao salvamento no SQLite")
    void persistenciaManual_DeveConservarRastreabilidadeEOverrides(@TempDir Path tempDir) throws Exception {
        IndicadorFacade facade = criarFacade(tempDir);
        IndicadorFacade.ResultadoComResumo res = facade.importarCsvComCache(
                Path.of("src/test/resources/fixtures/csv/gestacao_puerperio_base.csv"),
                new ContextoExecucao(LocalDate.of(2026, 3, 16)));
        GestanteLinhaVM vm = GestanteLinhaVM.from(res.resumo().gestantes().get(0));
        vm.qtdConsultasPreNatalManualProperty().set("7");
        facade.aplicarOverrideManual(res.cache(), vm, LocalDate.of(2026, 3, 16));

        facade.persistenciaManual().salvarUm(vm);
        List<GestanteLinhaVM> carregados = facade.persistenciaManual().carregarTodos();
        GestanteLinhaVM restaurado = carregados.stream()
                .filter(g -> vm.getCpfCns().equals(g.getCpfCns()))
                .findFirst().orElseThrow();

        assertEquals("7", restaurado.getQtdConsultasPreNatalManual());
        assertTrue(restaurado.getRastreabilidade().contains("Consultas pré-natal=MANUAL"));
        assertEquals(vm.getRastreabilidade(), restaurado.getRastreabilidade());
        assertTrue(restaurado.getOrigemDados().contains("MANUAL (1)"));
    }
}
