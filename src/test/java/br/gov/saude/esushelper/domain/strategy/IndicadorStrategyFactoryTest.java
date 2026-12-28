package br.gov.saude.esushelper.domain.strategy;

import br.gov.saude.esushelper.config.AppConfig;
import br.gov.saude.esushelper.config.AppConfigLoader;
import br.gov.saude.esushelper.domain.indicadores.bucal.SaudeBucalStrategy;
import br.gov.saude.esushelper.domain.indicadores.diabetes.DiabetesStrategy;
import br.gov.saude.esushelper.domain.indicadores.gestacao.GestacaoPuerperioStrategy;
import br.gov.saude.esushelper.domain.indicadores.hipertensao.HipertensaoStrategy;
import br.gov.saude.esushelper.domain.indicadores.idosa.PessoaIdosaStrategy;
import br.gov.saude.esushelper.domain.indicadores.infantil.DesenvolvimentoInfantilStrategy;
import br.gov.saude.esushelper.domain.indicadores.mulher.SaudeDaMulherStrategy;
import br.gov.saude.esushelper.domain.model.ResultadoIndicador;
import br.gov.saude.esushelper.ingestion.CsvIngestionService;
import br.gov.saude.esushelper.ingestion.model.CsvImportResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IndicadorStrategyFactoryTest {

    private final AppConfig config = new AppConfigLoader().load();
    private final IndicadorStrategyFactory factory = new IndicadorStrategyFactory(List.of(
            new GestacaoPuerperioStrategy(config),
            new DesenvolvimentoInfantilStrategy(config),
            new PessoaIdosaStrategy(config),
            new DiabetesStrategy(config),
            new HipertensaoStrategy(config),
            new SaudeDaMulherStrategy(config),
            new SaudeBucalStrategy(config)
    ));

    @Test
    @DisplayName("PE/RF15 - roteia os 7 indicadores pelo cabeçalho Lista temática")
    void resolverPorListaTematica_DeveRotearSeteIndicadores() {
        assertEquals("gestacao-puerperio", factory.resolverPorListaTematica("Gestação e puerpério").orElseThrow().chaveYaml());
        assertEquals("desenvolvimento-infantil", factory.resolverPorListaTematica("Desenvolvimento infantil").orElseThrow().chaveYaml());
        assertEquals("pessoa-idosa", factory.resolverPorListaTematica("Pessoa idosa").orElseThrow().chaveYaml());
        assertEquals("diabetes", factory.resolverPorListaTematica("Diabetes").orElseThrow().chaveYaml());
        assertEquals("hipertensao", factory.resolverPorListaTematica("Hipertensão").orElseThrow().chaveYaml());
        assertEquals("saude-mulher", factory.resolverPorListaTematica("Saúde da mulher").orElseThrow().chaveYaml());
        assertEquals("saude-bucal", factory.resolverPorListaTematica("Saúde bucal").orElseThrow().chaveYaml());
    }

    @Test
    @DisplayName("PE/RF15 - apenas Gestação e Puerpério fica ativo na Fase 1; demais 6 são stubs")
    void strategies_Fase1_ApenasGestacaoAtiva() {
        var gestacao = factory.resolverPorListaTematica("Gestação e puerpério").orElseThrow();
        assertTrue(gestacao.ativo());

        long ativos = factory.strategies().stream().filter(IndicadorStrategy::ativo).count();
        assertEquals(1, ativos);
        assertEquals(7, factory.strategies().size());

        var diabetes = factory.resolverPorListaTematica("Diabetes").orElseThrow();
        assertFalse(diabetes.ativo());
        CsvImportResult csv = new CsvIngestionService(config.ingestao().csv()).importar(Path.of("src/test/resources/fixtures/csv/gestacao_puerperio_base.csv"));
        // simula resultado de stub com um CSV qualquer já parseado; stub não calcula
        ResultadoIndicador resultado = diabetes.processar(csv, null);
        assertEquals("NAO_ATIVO_FASE_ATUAL", resultado.statusProcessamento());
        assertTrue(resultado.gestantes().isEmpty());
        assertTrue(resultado.mensagem().contains("não está ativo"));
    }
}
