package br.gov.saude.esushelper.reporting;

import br.gov.saude.esushelper.domain.model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BuscaAtivaExportersTest {

    private ResultadoIndicador sample() {
        AvaliacaoCriterio pend = new AvaliacaoCriterio("B", ">=7 consultas", StatusAvaliacao.PENDENTE, 0, 9, "qtdConsultasPreNatal=5", "Faltam 2 consultas.");
        AvaliacaoCriterio ok = new AvaliacaoCriterio("A", "Captação precoce", StatusAvaliacao.CONCLUIDO, 10, 10, "qtdConsultasAte12Sem=1", "ok");
        GestanteAvaliacao g = new GestanteAvaliacao("Gestante 01", "00000000001", "70000000000001", "1990-01-01", "(75) 99999-0000", "01", "2025-10-01", "2026-07-08", 100, 14, "Habitual", StatusCicloGestacao.GESTANTE_ATIVA, "eSF_70", true, 10, 19, 52.63, ClassificacaoDesempenho.BOM, "{}", "-", "SIM", "SIM", "SIM", "SIM", "-", "-", "7","1","2026-03-10","7","7","3","1","0", List.of(ok, pend), List.of());
        return new ResultadoIndicador(TipoIndicador.GESTACAO_PUERPERIO, "PROCESSADO", "ok", "Equipe Teste", "0000123456", "eSF_70", 2, List.of(g), List.of());
    }

    @Test
    @DisplayName("Regressão/RF14 - exporta XLSX de busca ativa com arquivo válido")
    void exportarXlsx_DeveGerarArquivo(@TempDir Path tempDir) throws Exception {
        Path out = tempDir.resolve("busca-ativa.xlsx");
        new BuscaAtivaXlsxExporter().exportar(sample(), out);
        assertTrue(Files.exists(out));
        assertTrue(Files.size(out) > 1000);
        // assinatura PK zip (xlsx)
        byte[] bytes = Files.readAllBytes(out);
        assertEquals('P', bytes[0]);
        assertEquals('K', bytes[1]);
    }

    @Test
    @DisplayName("Regressão/RF14 - exporta PDF de busca ativa com arquivo válido")
    void exportarPdf_DeveGerarArquivo(@TempDir Path tempDir) throws Exception {
        Path out = tempDir.resolve("busca-ativa.pdf");
        new BuscaAtivaPdfExporter().exportar(sample(), out);
        assertTrue(Files.exists(out));
        assertTrue(Files.size(out) > 500);
        byte[] bytes = Files.readAllBytes(out);
        assertEquals('%', (char) bytes[0]);
        assertEquals('P', (char) bytes[1]);
        assertEquals('D', (char) bytes[2]);
        assertEquals('F', (char) bytes[3]);
    }
}
