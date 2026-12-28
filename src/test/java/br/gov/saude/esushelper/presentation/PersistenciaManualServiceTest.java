package br.gov.saude.esushelper.presentation;

import br.gov.saude.esushelper.config.SqliteConfig;
import br.gov.saude.esushelper.config.SqlitePragmasConfig;
import br.gov.saude.esushelper.persistence.ConnectionFactory;
import br.gov.saude.esushelper.persistence.DatabaseBootstrap;
import br.gov.saude.esushelper.persistence.repository.PreenchimentoManualRepository;
import br.gov.saude.esushelper.presentation.dto.GestanteLinhaVM;
import br.gov.saude.esushelper.presentation.dto.GestanteResumoDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PersistenciaManualServiceTest {

    @TempDir
    Path tempDir;

    private PersistenciaManualService criarServico() throws Exception {
        SqliteConfig config = new SqliteConfig(
                tempDir.resolve("manual-test.db").toString(),
                new SqlitePragmasConfig(true, "WAL", "NORMAL", 5000, "MEMORY"));
        ConnectionFactory factory = new ConnectionFactory(config);
        new DatabaseBootstrap(factory).initialize();
        return new PersistenciaManualService(factory);
    }

    private static GestanteLinhaVM linha(String nome, String cpf) {
        return GestanteLinhaVM.from(new GestanteResumoDTO(
                nome, cpf, "01/01/1990", "(75) 99999-0000", "1",
                "01/01/2026", "08/10/2026", 32, 1, "GESTANTE_ATIVA", "Normal",
                "01/08/2026", "NÃO REAGENTE", "NÃO REAGENTE", "NÃO REAGENTE", "NÃO REAGENTE",
                "", "", 50, 100, 50.0, "BOM", "A", ""));
    }

    @Test
    @DisplayName("Salvar todas as gestantes (preenchidas ou não) e restaurar campos manuais do banco")
    void salvarTodosECarregarTodos_DevePersistirTodosOsCamposManuais() throws Exception {
        PersistenciaManualService service = criarServico();
        GestanteLinhaVM preenchida = linha("Maria Teste", "123.456.789-00");
        preenchida.acsResponsavelProperty().set("ACS João");
        preenchida.statusManualProperty().set("1 - Gestante");
        preenchida.setPendenciasManuais("Visita pendente");
        preenchida.c3DataProperty().set("15/09/2026");
        preenchida.c3PaProperty().set("120/80");
        preenchida.c3PesoProperty().set("68");
        preenchida.c3AlturaProperty().set("1,62");
        preenchida.c3ProfProperty().set("Enfermeira Ana");
        preenchida.visita2Property().set("20/09/2026");
        preenchida.odontoDataProperty().set("22/09/2026");

        GestanteLinhaVM emBranco = linha("Ana Sem Preenchimento", "987.654.321-00");

        service.salvarTodos(List.of(preenchida, emBranco));

        List<GestanteLinhaVM> carregadas = service.carregarTodos();
        assertEquals(2, carregadas.size());
        GestanteLinhaVM restaurada = carregadas.stream()
                .filter(v -> "Maria Teste".equals(v.getNome())).findFirst().orElseThrow();
        assertEquals("ACS João", restaurada.acsResponsavelProperty().get());
        assertEquals("1 - Gestante", restaurada.statusManualProperty().get());
        assertEquals("Visita pendente", restaurada.getPendenciasManuais());
        assertEquals("A | Visita pendente", restaurada.getPendencias());
        assertEquals("15/09/2026", restaurada.c3DataProperty().get());
        assertEquals("120/80", restaurada.c3PaProperty().get());
        assertEquals("68", restaurada.c3PesoProperty().get());
        assertEquals("1,62", restaurada.c3AlturaProperty().get());
        assertEquals("Enfermeira Ana", restaurada.c3ProfProperty().get());
        assertEquals("20/09/2026", restaurada.visita2Property().get());
        assertEquals("22/09/2026", restaurada.odontoDataProperty().get());
        assertEquals("50.0", restaurada.percentualProperty().get());

        GestanteLinhaVM vazia = carregadas.stream()
                .filter(v -> "Ana Sem Preenchimento".equals(v.getNome())).findFirst().orElseThrow();
        assertEquals("", vazia.acsResponsavelProperty().get());
    }

    @Test
    @DisplayName("Reimportação do CSV mescla apenas os campos manuais gravados")
    void mesclarManuaisSalvos_DeveRestaurarSemSobrescreverAutomaticos() throws Exception {
        PersistenciaManualService service = criarServico();
        GestanteLinhaVM original = linha("Maria Teste", "123.456.789-00");
        original.acsResponsavelProperty().set("ACS Antigo");
        original.odontoDataProperty().set("10/08/2026");
        service.salvarUm(original);

        GestanteLinhaVM reimportada = linha("Maria Teste", "123.456.789-00");
        reimportada.percentualProperty().set("77.7");
        assertEquals(1, service.mesclarManuaisSalvos(List.of(reimportada)));
        assertEquals("ACS Antigo", reimportada.acsResponsavelProperty().get());
        assertEquals("10/08/2026", reimportada.odontoDataProperty().get());
        assertEquals("77.7", reimportada.percentualProperty().get());
    }

    @Test
    @DisplayName("Upsert por CPF/CNS substitui registro anterior sem duplicar")
    void salvarUm_DeveAtualizarRegistroExistente() throws Exception {
        PersistenciaManualService service = criarServico();
        GestanteLinhaVM v = linha("Maria Teste", "123.456.789-00");
        v.acsResponsavelProperty().set("ACS Primeiro");
        service.salvarUm(v);

        v.acsResponsavelProperty().set("ACS Segundo");
        service.salvarUm(v);

        List<GestanteLinhaVM> carregadas = service.carregarTodos();
        assertEquals(1, carregadas.size());
        assertEquals("ACS Segundo", carregadas.get(0).acsResponsavelProperty().get());
        assertEquals("DOC:12345678900",
                PreenchimentoManualRepository.chavePaciente("123.456.789-00", "Maria Teste"));
    }
}
