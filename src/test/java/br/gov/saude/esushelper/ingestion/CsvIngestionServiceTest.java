package br.gov.saude.esushelper.ingestion;

import br.gov.saude.esushelper.config.AppConfig;
import br.gov.saude.esushelper.config.AppConfigLoader;
import br.gov.saude.esushelper.ingestion.model.CsvGestanteRow;
import br.gov.saude.esushelper.ingestion.model.CsvImportResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvIngestionServiceTest {

    private final AppConfig config = new AppConfigLoader().load();
    private final CsvIngestionService service = new CsvIngestionService(config.ingestao().csv());

    private Path fixture() {
        return Path.of("src/test/resources/fixtures/csv/gestacao_puerperio_base.csv");
    }

    @Test
    @DisplayName("Regressão/RNF02 - lê fixture gestacao_puerperio_base.csv (ISO-8859-1) com offset +2 ancorado na dTpa")
    void importar_FixtureGestacaoComOffsetMais2_DeveExtrairCamposCorretos() {
        CsvImportResult result = service.importar(fixture());

        assertEquals("gestacao_puerperio_base.csv", result.nomeArquivoOriginal());
        assertEquals("Equipe Teste", result.equipeNome());
        assertEquals("0000123456", result.equipeIne());
        assertEquals("Gestação e puerpério", result.listaTematica());
        assertEquals("16/03/2026", result.dataGeracaoRelatorio());
        assertEquals(2, result.offsetDetectado(), "Offset dinâmico deve ser +2 por causa das vírgulas decimais em peso/altura");
        assertEquals(60, result.cabecalho().size());
        assertEquals(16, result.registros().size(), "Deve ler 16 linhas de dados (linhas 26-41 da fixture)");

        CsvGestanteRow r1 = result.registros().get(0);
        assertEquals(27, r1.linhaOrigem()); // 1-based (linha 27 no arquivo = índice 26)
        assertEquals("Gestante Completa 01", r1.nome());
        assertEquals("2025-10-01", r1.dum());
        assertEquals("2026-07-08", r1.dpp());
        assertEquals("120/80", r1.pa());
        assertEquals("D - 10/02/2026 - Vacina dTpa adulto", r1.dtpa());
        assertEquals("7", r1.qtdConsultasPreNatal());
        assertEquals("1", r1.qtdConsultasAte12Sem());
        assertEquals("1", r1.qtdAtendOdonto());
        assertEquals("7", r1.qtdAfericoesPa());
        assertEquals("7", r1.qtdPesoAlturaMesmoDia());
        assertEquals("SIM", r1.sifilis1Tri());
        assertEquals("SIM", r1.hiv1Tri());
        assertEquals("SIM", r1.hepatiteB1Tri());
        assertEquals("SIM", r1.hepatiteC1Tri());
        assertEquals("NAO_SE_APLICA", r1.sifilis3Tri());
        assertEquals("NAO_SE_APLICA", r1.hiv3Tri());
        assertEquals("3", r1.qtdVisitasAcsTacs());

        CsvGestanteRow r4 = result.registros().get(3);
        assertEquals("Gestante Exames Incompletos 04", r4.nome());
        assertEquals("NAO", r4.hiv1Tri());
        assertEquals("NAO", r4.hepatiteC1Tri());
        assertEquals("D - 10/02/2026 - Vacina dTpa adulto", r4.dtpa(), "dTpa deve permanecer correta mesmo com offset +2");
    }

    @Test
    @DisplayName("Regressão - valida linhas 26 a 41 (dados) e preserva acentuação ISO-8859-1")
    void importar_FixtureGestacao_DeveLerLinhas26a41EPreservarAcentos() {
        CsvImportResult result = service.importar(fixture());

        assertEquals(16, result.registros().size());
        assertEquals(27, result.registros().get(0).linhaOrigem());  // índice 26 => linha 27 1-based
        assertEquals(42, result.registros().get(15).linhaOrigem()); // índice 41 => linha 42 1-based
        assertEquals("Gestação e puerpério", result.listaTematica());
        // nomes com acentos preservados
        assertTrue(result.registros().stream().anyMatch(r -> r.nome().contains("Gestante Completa 01")));
    }

    @Test
    @DisplayName("PE - CSV com offset 0 (sem vírgula decimal quebrando colunas) deve ser lido corretamente")
    void importar_CsvSemOffset_DeveDetectarOffsetZero(@TempDir Path tempDir) throws Exception {
        String csv = buildCsvSemOffset();
        Path arquivo = tempDir.resolve("gestacao_offset_zero.csv");
        Files.writeString(arquivo, csv, Charset.forName("ISO-8859-1"));

        CsvImportResult result = service.importar(arquivo);

        assertEquals(0, result.offsetDetectado());
        assertEquals(1, result.registros().size());
        CsvGestanteRow r = result.registros().get(0);
        assertEquals("Gestante Offset Zero", r.nome());
        assertEquals("D - 10/02/2026 - Vacina dTpa adulto", r.dtpa());
        assertEquals("7", r.qtdConsultasPreNatal());
        assertEquals("3", r.qtdVisitasAcsTacs());
    }

    @Test
    @DisplayName("AVL - cabeçalho no índice 25 e dados a partir do índice 26 (primeira linha de dados é lida)")
    void importar_LimiteCabecalhoIndice25Dados26_DeveLerPrimeiroRegistro() {
        CsvImportResult result = service.importar(fixture());
        assertFalse(result.registros().isEmpty());
        assertEquals("Gestante Completa 01", result.registros().get(0).nome());
    }

    @Test
    @DisplayName("Abuso - CSV corrompido/binário deve falhar com erro amigável")
    void importar_CsvCorrompido_DeveLancarErroControlado(@TempDir Path tempDir) throws Exception {
        Path arquivo = tempDir.resolve("corrompido.csv");
        Files.write(arquivo, new byte[]{0x00, 0x01, 0x02, (byte) 0xFF, (byte) 0xFE, 0x10});

        CsvIngestionException ex = assertThrows(CsvIngestionException.class, () -> service.importar(arquivo));
        assertTrue(ex.getMessage().toLowerCase().contains("csv") || ex.getMessage().toLowerCase().contains("falha"));
    }

    @Test
    @DisplayName("Abuso/LGPD - arquivo temporário deve ser excluído após erro de importação")
    void importar_ArquivoTemporarioComErro_DeveExcluirArquivo(@TempDir Path tempDir) throws Exception {
        Path arquivo = tempDir.resolve("temporario.csv");
        Files.write(arquivo, new byte[]{0x00, 0x01, 0x02}); // corrompido
        assertTrue(Files.exists(arquivo));

        assertThrows(CsvIngestionException.class, () -> service.importar(arquivo, true));

        assertFalse(Files.exists(arquivo), "Arquivo temporário deve ser removido após falha (LGPD/RNF04)");
    }

    @Test
    @DisplayName("Abuso/LGPD - arquivo temporário deve ser excluído após importação com sucesso")
    void importar_ArquivoTemporarioComSucesso_DeveExcluirArquivo(@TempDir Path tempDir) throws Exception {
        Path origem = fixture();
        Path temp = tempDir.resolve("temp_gestacao.csv");
        Files.copy(origem, temp);
        assertTrue(Files.exists(temp));

        CsvImportResult result = service.importar(temp, true);

        assertNotNull(result);
        assertFalse(Files.exists(temp), "Arquivo temporário deve ser removido após sucesso (LGPD/RNF04)");
    }

    @Test
    @DisplayName("Abuso - arquivo com extensão inválida deve ser rejeitado")
    void importar_ExtensaoInvalida_DeveLancarErro(@TempDir Path tempDir) throws Exception {
        Path arquivo = tempDir.resolve("arquivo.txt");
        Files.writeString(arquivo, "nao eh csv");
        CsvIngestionException ex = assertThrows(CsvIngestionException.class, () -> service.importar(arquivo));
        assertTrue(ex.getMessage().contains(".csv"));
    }

    @Test
    @DisplayName("PE/Abuso - campos com caracteres especiais devem ser preservados como texto literal (sem execução)")
    void importar_CamposComCaracteresEspeciais_DevePreservarTexto(@TempDir Path tempDir) throws Exception {
        String csv = buildCsvComCaracteresEspeciais();
        Path arquivo = tempDir.resolve("gestacao_chars.csv");
        Files.writeString(arquivo, csv, Charset.forName("ISO-8859-1"));

        CsvImportResult result = service.importar(arquivo);
        assertEquals(1, result.registros().size());
        assertEquals("\"; DROP TABLE cidadao_registro_base; --", result.registros().get(0).nome());
        assertEquals("<script>alert(1)</script>", result.registros().get(0).microarea());
    }

    private String buildCsvSemOffset() {
        // Sem split decimal: peso/altura com ponto ou inteiro, então dTpa fica no índice 47 real.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 25; i++) sb.append("linha").append(i).append("\n");
        // header
        String[] header = new String[60];
        for (int i = 0; i < 60; i++) header[i] = "col" + i;
        header[0]="Nome"; header[1]="CPF"; header[2]="CNS"; header[3]="Data de nascimento"; header[4]="Microárea";
        header[28]="Meses desde o último atendimento"; header[35]="PA"; header[37]="Risco gestacional";
        header[38]="DUM"; header[41]="DPP"; header[44]="Qtd consultas pré-natal"; header[45]="Qtd consultas até 12 sem";
        header[46]="Data última consulta pré-natal"; header[47]="dTpa"; header[48]="Qtd atend odonto";
        header[49]="Qtd aferições PA"; header[50]="Qtd peso+altura mesmo dia"; header[51]="Sífilis 1º tri";
        header[52]="HIV 1º tri"; header[53]="Hepatite B 1º tri"; header[54]="Hepatite C 1º tri";
        header[55]="Sífilis 3º tri"; header[56]="HIV 3º tri"; header[57]="Qtd visitas ACS/TACS";
        sb.append(String.join(",", header)).append("\n");
        // data row (no decimal commas)
        String[] row = new String[60];
        for (int i = 0; i < 60; i++) row[i] = "";
        row[0]="Gestante Offset Zero"; row[1]="00000000001"; row[2]="70000000000001"; row[3]="01/01/1990"; row[4]="01";
        row[28]="2"; row[35]="120/80"; row[37]="Habitual"; row[38]="2025-10-01"; row[41]="2026-07-08";
        row[44]="7"; row[45]="1"; row[46]="2026-03-10"; row[47]="D - 10/02/2026 - Vacina dTpa adulto";
        row[48]="1"; row[49]="7"; row[50]="7"; row[51]="SIM"; row[52]="SIM"; row[53]="SIM"; row[54]="SIM";
        row[55]="NAO_SE_APLICA"; row[56]="NAO_SE_APLICA"; row[57]="3";
        sb.append(String.join(",", row)).append("\n");
        // metadata lines need to be valid-ish; put lista temática at line 11
        String out = sb.toString();
        String[] lines = out.split("\n", -1);
        lines[8] = "Equipe responsável,Equipe Teste,0000123456";
        lines[10] = "Lista temática,Gestação e puerpério";
        lines[22] = "Gerado em ,16/03/2026";
        return String.join("\n", lines);
    }

    private String buildCsvComCaracteresEspeciais() {
        String base = buildCsvSemOffset();
        // replace name and microarea (microarea is column 4 = value "01" after CNS)
        return base.replace("Gestante Offset Zero", "\"\"\"; DROP TABLE cidadao_registro_base; --\"")
                .replace(",01/01/1990,01,", ",01/01/1990,<script>alert(1)</script>,");
    }
}
