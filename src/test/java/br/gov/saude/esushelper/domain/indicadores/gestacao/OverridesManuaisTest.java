package br.gov.saude.esushelper.domain.indicadores.gestacao;

import br.gov.saude.esushelper.config.AppConfig;
import br.gov.saude.esushelper.config.AppConfigLoader;
import br.gov.saude.esushelper.domain.model.*;
import br.gov.saude.esushelper.ingestion.model.CsvGestanteRow;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OverridesManuaisTest {

    private static CsvGestanteRow rowSemEvidencia() {
        return new CsvGestanteRow(1, "Gestante Teste", "00000000001", "70000000000001", "01/01/1990", "01", "1", "", "Habitual",
                "2026-10-20", "2027-07-27", "", "", "", "", "", "", "", "", "", "", "", "", "", "", Map.of());
    }

    @Test
    @DisplayName("Fase B/C - override manual complementa CSV e rastreia origem efetiva")
    void overrideManual_DeveMudarScoreERastrearOrigem() {
        AppConfig cfg = new AppConfigLoader().load();
        GestacaoPuerperioStrategy strategy = new GestacaoPuerperioStrategy(cfg);
        LocalDate ref = LocalDate.of(2026, 12, 28);
        GestanteAvaliacao base = strategy.avaliar(rowSemEvidencia(), ref, "eSF_70");
        assertEquals(0, base.pontuacaoObtida());
        assertTrue(base.pontuacaoMaxima() > 0);

        GestanteManualOverrides overrides = new GestanteManualOverrides(
                "", "", "", "SIM", "SIM", "SIM", "SIM", "", "",
                "7", "1", "2026-11-10", "7", "7", "3", "1");

        GestanteAvaliacao efetiva = strategy.reavaliarComOverrides(base, overrides, ref);
        assertTrue(efetiva.pontuacaoObtida() > base.pontuacaoObtida(),
                "Preenchimento manual deve elevar pontuação quando completa evidência ausente");
        assertEquals(efetiva.pontuacaoMaxima(), base.pontuacaoMaxima());
        assertTrue(efetiva.alertas().stream().anyMatch(a -> a.contains("Fonte efetiva:") && a.contains("MANUAL")),
                "Deve rastrear origem efetiva dos campos manuais");
        assertTrue(efetiva.alertas().stream().anyMatch(a -> a.contains("SEM EVIDÊNCIA (CSV/manual)")),
                "Deve evidenciar campos sem comprovação no CSV nem no manual");
        assertEquals(StatusAvaliacao.CONCLUIDO, efetiva.criterios().stream()
                .filter(c -> "A".equals(c.codigoCriterio())).findFirst().orElseThrow().statusAvaliacao());
        assertEquals(StatusAvaliacao.CONCLUIDO, efetiva.criterios().stream()
                .filter(c -> "G".equals(c.codigoCriterio())).findFirst().orElseThrow().statusAvaliacao());
        assertEquals(StatusAvaliacao.CONCLUIDO, efetiva.criterios().stream()
                .filter(c -> "K".equals(c.codigoCriterio())).findFirst().orElseThrow().statusAvaliacao());
    }

    @Test
    @DisplayName("Fase C - H antes de 28 semanas não entra no denominador")
    void hAntesDaJanela_NaoPenalizaDenominador() {
        AppConfig cfg = new AppConfigLoader().load();
        GestacaoPuerperioStrategy strategy = new GestacaoPuerperioStrategy(cfg);
        LocalDate ref = LocalDate.of(2026, 12, 28);
        GestanteAvaliacao g = strategy.avaliar(rowSemEvidencia(), ref, "eSF_70");
        AvaliacaoCriterio h = g.criterios().stream().filter(c -> "H".equals(c.codigoCriterio())).findFirst().orElseThrow();
        assertEquals(StatusAvaliacao.AGUARDANDO_JANELA, h.statusAvaliacao());
        int somaSemH = g.criterios().stream()
                .filter(c -> !"H".equals(c.codigoCriterio()) && c.statusAvaliacao() != StatusAvaliacao.NAO_SE_APLICA)
                .mapToInt(AvaliacaoCriterio::pontosPossiveis).sum();
        assertEquals(somaSemH, g.pontuacaoMaxima(), "H fora da janela não deve compor o denominador");
    }
}
