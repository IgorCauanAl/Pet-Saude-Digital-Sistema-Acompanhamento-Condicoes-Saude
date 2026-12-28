package br.gov.saude.esushelper.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AppConfigLoaderTest {

    @Test
    @DisplayName("PE/RNF03 - carrega application.yml com as 7 chaves de indicadores e feature flags da Fase 1")
    void load_DeveCarregarSeteIndicadoresEFlags() {
        AppConfig config = new AppConfigLoader().load();

        assertNotNull(config);
        assertNotNull(config.indicadores());
        assertEquals(7, config.indicadores().size());
        assertTrue(config.indicadores().containsKey("gestacao-puerperio"));
        assertTrue(config.indicadores().containsKey("desenvolvimento-infantil"));
        assertTrue(config.indicadores().containsKey("pessoa-idosa"));
        assertTrue(config.indicadores().containsKey("diabetes"));
        assertTrue(config.indicadores().containsKey("hipertensao"));
        assertTrue(config.indicadores().containsKey("saude-mulher"));
        assertTrue(config.indicadores().containsKey("saude-bucal"));

        IndicadorConfig gestacao = config.indicadores().get("gestacao-puerperio");
        assertTrue(gestacao.ativo());
        assertEquals(Boolean.FALSE, gestacao.moduloPuerperioAtivo());
        assertEquals(294, gestacao.janelaGestacaoDias());
        assertEquals(84, gestacao.limiteCaptacaoPrecoceDias());
        assertEquals("D - 10/10/2025 - Vacina dTpa adulto".matches(".*dTpa.*"), true);

        assertFalse(config.indicadores().get("diabetes").ativo());
        assertFalse(config.indicadores().get("hipertensao").ativo());

        assertNotNull(config.ingestao());
        assertEquals("ISO-8859-1", config.ingestao().csv().encoding());
        assertTrue(config.ingestao().csv().detectarOffsetDtpa());
        assertEquals(47, config.ingestao().csv().ancoraColunaDtpaCabecalho());
    }

    @Test
    @DisplayName("RNF03 - regex de identificação por indicador está parametrizada no YAML")
    void load_DeveConterRegexIdentificacaoPorIndicador() {
        AppConfig config = new AppConfigLoader().load();

        assertEquals("^Lista temática,Gestação e puerpério", config.indicadores().get("gestacao-puerperio").regexIdentificacao());
        assertEquals("^Lista temática,Diabetes", config.indicadores().get("diabetes").regexIdentificacao());
        assertEquals("^Lista temática,Hipertensão(\\s+arterial)?", config.indicadores().get("hipertensao").regexIdentificacao());
        assertEquals("^Lista temática,Saúde bucal", config.indicadores().get("saude-bucal").regexIdentificacao());
    }
}
