package br.gov.saude.esushelper.domain.indicadores.gestacao;

import br.gov.saude.esushelper.config.AppConfig;
import br.gov.saude.esushelper.config.AppConfigLoader;
import br.gov.saude.esushelper.domain.model.*;
import br.gov.saude.esushelper.ingestion.model.CsvGestanteRow;
import br.gov.saude.esushelper.ingestion.model.CsvImportResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GestacaoPuerperioStrategyTest {

    private final AppConfig config = new AppConfigLoader().load();
    private final GestacaoPuerperioStrategy strategy = new GestacaoPuerperioStrategy(config);

    private CsvImportResult wrap(CsvGestanteRow row, String ine) {
        return new CsvImportResult("teste.csv", "Equipe Teste", ine, "Gestação e puerpério", "16/03/2026", 0, List.of(), List.of(row), List.of());
    }

    private CsvGestanteRow baseRow(String dum, int consultas, int consultas12, int odonto, int pa, int pesoAltura, int visitas,
                                   String dtpa, String s1, String h1, String hb1, String hc1, String s3, String h3) {
        return new CsvGestanteRow(27, "Gestante Teste", "00000000001", "70000000000001", "01/01/1990", "01", "1", "120/80", "Habitual",
                dum, "2026-07-08", String.valueOf(consultas), String.valueOf(consultas12), "2026-03-10", dtpa, String.valueOf(odonto),
                String.valueOf(pa), String.valueOf(pesoAltura), s1, h1, hb1, hc1, s3, h3, String.valueOf(visitas), Map.of());
    }

    private GestanteAvaliacao avaliar(CsvGestanteRow row, LocalDate ref, String ine) {
        ResultadoIndicador r = strategy.processar(wrap(row, ine), new ContextoExecucao(ref));
        assertEquals(1, r.gestantes().size());
        return r.gestantes().get(0);
    }

    private AvaliacaoCriterio criterio(GestanteAvaliacao g, String codigo) {
        return g.criterios().stream().filter(c -> c.codigoCriterio().equals(codigo)).findFirst().orElseThrow();
    }

    @Test
    @DisplayName("AVL/RF01 - IG 294 dias => GESTANTE_ATIVA; 295 dias => CICLO_ENCERRADO")
    void rf01_limite294_295() {
        var ativa = avaliar(baseRow("2026-02-21",7,1,1,7,7,3,"D - 10/12/2025 - Vacina dTpa adulto","SIM","SIM","SIM","SIM","NAO_SE_APLICA","NAO_SE_APLICA"),
                LocalDate.of(2026,12,12), "0000123456");
        assertEquals(294, ativa.igDias());
        assertEquals(42, ativa.igSemanas());
        assertEquals(StatusCicloGestacao.GESTANTE_ATIVA, ativa.statusCiclo());

        var encerrada = avaliar(baseRow("2026-02-20",7,1,1,7,7,3,"D - 10/12/2025 - Vacina dTpa adulto","SIM","SIM","SIM","SIM","NAO_SE_APLICA","NAO_SE_APLICA"),
                LocalDate.of(2026,12,12), "0000123456");
        assertEquals(295, encerrada.igDias());
        assertEquals(StatusCicloGestacao.CICLO_ENCERRADO, encerrada.statusCiclo());
    }

    @Test
    @DisplayName("AVL/RF03 - Prática A: 1 consulta até 12 sem => concluída; 0 => pendente")
    void rf03_praticaA() {
        var ok = avaliar(baseRow("2025-10-01",7,1,1,7,7,3,"D - 10/02/2026 - Vacina dTpa adulto","SIM","SIM","SIM","SIM","NAO_SE_APLICA","NAO_SE_APLICA"),
                LocalDate.of(2026,1,10), "0000123456");
        assertEquals(StatusAvaliacao.CONCLUIDO, criterio(ok, "A").statusAvaliacao());
        assertEquals(10, criterio(ok, "A").pontosObtidos());

        var pend = avaliar(baseRow("2025-10-01",7,0,1,7,7,3,"D - 10/02/2026 - Vacina dTpa adulto","SIM","SIM","SIM","SIM","NAO_SE_APLICA","NAO_SE_APLICA"),
                LocalDate.of(2026,1,10), "0000123456");
        assertEquals(StatusAvaliacao.PENDENTE, criterio(pend, "A").statusAvaliacao());
        assertEquals(0, criterio(pend, "A").pontosObtidos());
    }

    @Test
    @DisplayName("AVL/RF04-06/RF11 - limites 6 vs 7 consultas/PA/peso-altura e 0 vs 1 odonto")
    void rf04_05_06_11_limites() {
        var seis = avaliar(baseRow("2025-10-01",6,1,0,6,6,3,"D - 10/02/2026 - Vacina dTpa adulto","SIM","SIM","SIM","SIM","NAO_SE_APLICA","NAO_SE_APLICA"),
                LocalDate.of(2026,1,10), "0000123456");
        assertEquals(StatusAvaliacao.PENDENTE, criterio(seis, "B").statusAvaliacao());
        assertEquals(StatusAvaliacao.PENDENTE, criterio(seis, "C").statusAvaliacao());
        assertEquals(StatusAvaliacao.PENDENTE, criterio(seis, "D").statusAvaliacao());
        assertEquals(StatusAvaliacao.PENDENTE, criterio(seis, "K").statusAvaliacao());

        var sete = avaliar(baseRow("2025-10-01",7,1,1,7,7,3,"D - 10/02/2026 - Vacina dTpa adulto","SIM","SIM","SIM","SIM","NAO_SE_APLICA","NAO_SE_APLICA"),
                LocalDate.of(2026,1,10), "0000123456");
        assertEquals(StatusAvaliacao.CONCLUIDO, criterio(sete, "B").statusAvaliacao());
        assertEquals(StatusAvaliacao.CONCLUIDO, criterio(sete, "C").statusAvaliacao());
        assertEquals(StatusAvaliacao.CONCLUIDO, criterio(sete, "D").statusAvaliacao());
        assertEquals(StatusAvaliacao.CONCLUIDO, criterio(sete, "K").statusAvaliacao());
    }

    @Test
    @DisplayName("AVL/RF08 - dTpa 139d inválida, 140d válida, 294d válida, 295d inválida")
    void rf08_dtpa_janela() {
        // DUM 2025-10-01 => 140 dias = 2026-02-18
        var d139 = avaliar(baseRow("2025-10-01",7,1,1,7,7,3,"D - 17/02/2026 - Vacina dTpa adulto","SIM","SIM","SIM","SIM","NAO_SE_APLICA","NAO_SE_APLICA"),
                LocalDate.of(2026,3,1), "0000123456");
        assertEquals(StatusAvaliacao.PENDENTE, criterio(d139, "F").statusAvaliacao());

        var d140 = avaliar(baseRow("2025-10-01",7,1,1,7,7,3,"D - 18/02/2026 - Vacina dTpa adulto","SIM","SIM","SIM","SIM","NAO_SE_APLICA","NAO_SE_APLICA"),
                LocalDate.of(2026,3,1), "0000123456");
        assertEquals(StatusAvaliacao.CONCLUIDO, criterio(d140, "F").statusAvaliacao());

        var d294 = avaliar(baseRow("2025-10-01",7,1,1,7,7,3,"D - 22/07/2026 - Vacina dTpa adulto","SIM","SIM","SIM","SIM","NAO_SE_APLICA","NAO_SE_APLICA"),
                LocalDate.of(2026,7,22), "0000123456");
        assertEquals(StatusAvaliacao.CONCLUIDO, criterio(d294, "F").statusAvaliacao());

        var d295 = avaliar(baseRow("2025-10-01",7,1,1,7,7,3,"D - 23/07/2026 - Vacina dTpa adulto","SIM","SIM","SIM","SIM","NAO_SE_APLICA","NAO_SE_APLICA"),
                LocalDate.of(2026,7,23), "0000123456");
        assertEquals(StatusAvaliacao.PENDENTE, criterio(d295, "F").statusAvaliacao());
    }

    @Test
    @DisplayName("AVL/RF10 - 195d aguarda janela 3º tri; 196d avalia e pode ficar pendente")
    void rf10_janela3Tri() {
        var d195 = avaliar(baseRow("2025-10-01",7,1,1,7,7,3,"D - 10/02/2026 - Vacina dTpa adulto","SIM","SIM","SIM","SIM","NAO","SIM"),
                LocalDate.of(2026,4,14), "0000123456"); // 195 dias
        assertEquals(195, d195.igDias());
        assertEquals(StatusAvaliacao.AGUARDANDO_JANELA, criterio(d195, "H").statusAvaliacao());
        assertTrue(criterio(d195, "H").justificativaRegra().contains("AGUARDANDO JANELA (3º TRI)"));

        var d196 = avaliar(baseRow("2025-10-01",7,1,1,7,7,3,"D - 10/02/2026 - Vacina dTpa adulto","SIM","SIM","SIM","SIM","NAO","SIM"),
                LocalDate.of(2026,4,15), "0000123456"); // 196 dias
        assertEquals(196, d196.igDias());
        assertEquals(StatusAvaliacao.PENDENTE, criterio(d196, "H").statusAvaliacao());
        assertTrue(criterio(d196, "H").justificativaRegra().contains("Sífilis 3º tri"));
    }

    @Test
    @DisplayName("PE/RF07 - eAP 76 => NAO_SE_APLICA e não penaliza denominador")
    void rf07_eap76_naoSeAplica() {
        AppConfig cfgComEap = new AppConfig(
                config.app(),
                config.indicadores(),
                new br.gov.saude.esushelper.config.EquipesConfig(java.util.Map.of("0000654321", "eAP_76")),
                config.ingestao(),
                config.sqlite()
        );
        GestacaoPuerperioStrategy st = new GestacaoPuerperioStrategy(cfgComEap);
        CsvGestanteRow row = baseRow("2025-10-01",7,1,1,7,7,0,"D - 10/02/2026 - Vacina dTpa adulto","SIM","SIM","SIM","SIM","NAO_SE_APLICA","NAO_SE_APLICA");
        ResultadoIndicador r = st.processar(wrap(row, "0000654321"), new ContextoExecucao(LocalDate.of(2026,3,1)));
        GestanteAvaliacao g = r.gestantes().get(0);
        var e = criterio(g, "E");
        assertEquals("eAP_76", g.tipoEquipe());
        assertEquals(StatusAvaliacao.NAO_SE_APLICA, e.statusAvaliacao());
        assertEquals(0, e.pontosObtidos());
        assertEquals(0, e.pontosPossiveis());
        // denominador não deve incluir E
        assertFalse(g.criterios().stream().filter(c -> c.codigoCriterio().equals("E")).anyMatch(c -> c.pontosPossiveis() > 0));
        assertTrue(g.pontuacaoMaxima() < 82); // 73 quando E não se aplica
    }

    @Test
    @DisplayName("PE/RF09 - exames 1º tri incompletos informam faltantes")
    void rf09_exames1Tri_incompleto() {
        var g = avaliar(baseRow("2025-10-01",7,1,1,7,7,3,"D - 10/02/2026 - Vacina dTpa adulto","SIM","NAO","SIM","-","NAO_SE_APLICA","NAO_SE_APLICA"),
                LocalDate.of(2026,3,1), "0000123456");
        var c = criterio(g, "G");
        assertEquals(StatusAvaliacao.PENDENTE, c.statusAvaliacao());
        assertTrue(c.justificativaRegra().contains("HIV 1º tri"));
        assertTrue(c.justificativaRegra().contains("Hepatite C 1º tri"));
    }

    @Test
    @DisplayName("PE/RF07 - visitas >=3 com captação tardia => ATENÇÃO / REVISAR PRONTUÁRIO")
    void rf07_visitasComCaptacaoTardia() {
        var g = avaliar(baseRow("2025-10-01",7,0,1,7,7,4,"D - 10/02/2026 - Vacina dTpa adulto","SIM","SIM","SIM","SIM","NAO_SE_APLICA","NAO_SE_APLICA"),
                LocalDate.of(2026,3,1), "0000123456");
        var e = criterio(g, "E");
        assertEquals(StatusAvaliacao.ATENCAO_REVISAR, e.statusAvaliacao());
        assertTrue(e.justificativaRegra().contains("ATENÇÃO / REVISAR PRONTUÁRIO"));
        assertTrue(e.justificativaRegra().contains("captação tardia"));
    }

    @Test
    @DisplayName("Abuso - DUM futura/inválida não deve calcular IG nem quebrar")
    void abuso_dumFutura() {
        var g = avaliar(baseRow("2099-01-01",7,1,1,7,7,3,"D - 10/02/2026 - Vacina dTpa adulto","SIM","SIM","SIM","SIM","NAO_SE_APLICA","NAO_SE_APLICA"),
                LocalDate.of(2026,3,1), "0000123456");
        assertTrue(g.igDias() == null || g.igDias() < 0);
        assertFalse(g.elegivelPontuacaoAtiva());
        assertTrue(g.alertas().stream().anyMatch(a -> a.toLowerCase().contains("dum")));
    }
}
