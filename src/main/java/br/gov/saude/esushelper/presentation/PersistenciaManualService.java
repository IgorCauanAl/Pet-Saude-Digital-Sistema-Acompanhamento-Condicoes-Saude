package br.gov.saude.esushelper.presentation;

import br.gov.saude.esushelper.persistence.ConnectionFactory;
import br.gov.saude.esushelper.persistence.repository.PreenchimentoManualRepository;
import br.gov.saude.esushelper.presentation.dto.GestanteLinhaVM;
import javafx.beans.property.StringProperty;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Converte GestanteLinhaVM <-> registros SQLite de preenchimento manual e
 * restaura os campos manuais após uma nova importação do CSV.
 */
public final class PersistenciaManualService {

    private final PreenchimentoManualRepository repositorio;

    public PersistenciaManualService(ConnectionFactory connectionFactory) {
        this.repositorio = new PreenchimentoManualRepository(
                Objects.requireNonNull(connectionFactory, "connectionFactory"));
    }

    public void salvarTodos(List<GestanteLinhaVM> linhas) throws SQLException {
        List<Map<String, String>> registros = new ArrayList<>();
        if (linhas != null) {
            for (GestanteLinhaVM linha : linhas) {
                if (linha != null) {
                    registros.add(paraRegistro(linha));
                }
            }
        }
        repositorio.salvarTodos(registros);
    }

    public void salvarUm(GestanteLinhaVM linha) throws SQLException {
        if (linha != null) {
            repositorio.salvarUm(paraRegistro(linha));
        }
    }

    public List<GestanteLinhaVM> carregarTodos() throws SQLException {
        List<GestanteLinhaVM> linhas = new ArrayList<>();
        for (Map<String, String> registro : repositorio.carregarTodos()) {
            GestanteLinhaVM vm = new GestanteLinhaVM();
            aplicarAutomatico(vm, registro);
            aplicarManual(vm, registro);
            linhas.add(vm);
        }
        return linhas;
    }

    /** Aplica aos registros importados apenas os campos manuais previamente gravados no banco. */
    public int mesclarManuaisSalvos(List<GestanteLinhaVM> linhas) throws SQLException {
        if (linhas == null || linhas.isEmpty()) {
            return 0;
        }
        Map<String, Map<String, String>> salvos = new LinkedHashMap<>();
        for (Map<String, String> registro : repositorio.carregarTodos()) {
            String chave = registro.get(PreenchimentoManualRepository.COLUNA_CHAVE);
            if (chave != null) {
                salvos.put(chave, registro);
            }
        }
        int mesclados = 0;
        for (GestanteLinhaVM linha : linhas) {
            String chave = PreenchimentoManualRepository.chavePaciente(linha.getCpfCns(), linha.getNome());
            Map<String, String> registro = salvos.get(chave);
            if (registro != null) {
                aplicarManual(linha, registro);
                mesclados++;
            }
        }
        return mesclados;
    }

    private static Map<String, String> paraRegistro(GestanteLinhaVM v) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put(PreenchimentoManualRepository.COLUNA_CHAVE,
                PreenchimentoManualRepository.chavePaciente(v.getCpfCns(), v.getNome()));

        // Snapshot dos dados automáticos (somente para exibição dos registros salvos)
        colocar(m, "nome_cidada", v.nomeProperty());
        colocar(m, "cpf_cns", v.cpfCnsProperty());
        colocar(m, "data_nascimento", v.dataNascimentoProperty());
        colocar(m, "telefone", v.telefoneProperty());
        colocar(m, "microarea", v.microareaProperty());
        colocar(m, "dum", v.dumProperty());
        colocar(m, "dpp", v.dppProperty());
        colocar(m, "ig_semanas", v.getIgSemanas());
        colocar(m, "status_ciclo", v.statusCicloProperty());
        colocar(m, "risco_gestacional", v.riscoProperty());
        colocar(m, "dtpa", v.dtpaProperty());
        colocar(m, "sifilis1", v.sifilis1Property());
        colocar(m, "hiv1", v.hiv1Property());
        colocar(m, "hep_b1", v.hepB1Property());
        colocar(m, "hep_c1", v.hepC1Property());
        colocar(m, "sifilis3", v.sifilis3Property());
        colocar(m, "hiv3", v.hiv3Property());
        colocar(m, "classificacao", v.classificacaoProperty());
        colocar(m, "percentual", v.percentualProperty());
        colocar(m, "pendencias_automaticas", v.getPendenciasAutomaticas());
        colocar(m, "rastreabilidade", v.getRastreabilidade());

        // Campos manuais (todos os 41 campos da tela)
        colocar(m, "acs_responsavel", v.acsResponsavelProperty());
        colocar(m, "status_manual", v.statusManualProperty());
        colocar(m, "pendencias_manuais", v.pendenciasManuaisProperty());

        colocarConsulta(m, 1, v.c1DataProperty(), v.c1PaProperty(), v.c1PesoProperty(), v.c1AlturaProperty(), v.c1ProfProperty());
        colocarConsulta(m, 2, v.c2DataProperty(), v.c2PaProperty(), v.c2PesoProperty(), v.c2AlturaProperty(), v.c2ProfProperty());
        colocarConsulta(m, 3, v.c3DataProperty(), v.c3PaProperty(), v.c3PesoProperty(), v.c3AlturaProperty(), v.c3ProfProperty());
        colocarConsulta(m, 4, v.c4DataProperty(), v.c4PaProperty(), v.c4PesoProperty(), v.c4AlturaProperty(), v.c4ProfProperty());
        colocarConsulta(m, 5, v.c5DataProperty(), v.c5PaProperty(), v.c5PesoProperty(), v.c5AlturaProperty(), v.c5ProfProperty());
        colocarConsulta(m, 6, v.c6DataProperty(), v.c6PaProperty(), v.c6PesoProperty(), v.c6AlturaProperty(), v.c6ProfProperty());
        colocarConsulta(m, 7, v.c7DataProperty(), v.c7PaProperty(), v.c7PesoProperty(), v.c7AlturaProperty(), v.c7ProfProperty());

        colocar(m, "visita1", v.visita1Property());
        colocar(m, "visita2", v.visita2Property());
        colocar(m, "visita3", v.visita3Property());
        colocar(m, "odonto_data", v.odontoDataProperty());

        // Overrides manuais com efeito no cálculo
        colocar(m, "dum_manual", v.dumManualProperty());
        colocar(m, "dpp_manual", v.dppManualProperty());
        colocar(m, "dtpa_manual", v.dtpaManualProperty());
        colocar(m, "sifilis1_manual", v.sifilis1ManualProperty());
        colocar(m, "hiv1_manual", v.hiv1ManualProperty());
        colocar(m, "hep_b1_manual", v.hepB1ManualProperty());
        colocar(m, "hep_c1_manual", v.hepC1ManualProperty());
        colocar(m, "sifilis3_manual", v.sifilis3ManualProperty());
        colocar(m, "hiv3_manual", v.hiv3ManualProperty());
        colocar(m, "qtd_consultas_pre_natal_manual", v.qtdConsultasPreNatalManualProperty());
        colocar(m, "qtd_consultas_12sem_manual", v.qtdConsultasAte12SemManualProperty());
        colocar(m, "data_primeira_consulta_manual", v.dataPrimeiraConsultaManualProperty());
        colocar(m, "qtd_pa_manual", v.qtdPaManualProperty());
        colocar(m, "qtd_peso_altura_manual", v.qtdPesoAlturaManualProperty());
        colocar(m, "qtd_visitas_acs_manual", v.qtdVisitasAcsManualProperty());
        colocar(m, "qtd_odonto_manual", v.qtdOdontoManualProperty());
        return m;
    }

    private static void aplicarAutomatico(GestanteLinhaVM v, Map<String, String> m) {
        v.nomeProperty().set(ler(m, "nome_cidada"));
        v.cpfCnsProperty().set(ler(m, "cpf_cns"));
        v.dataNascimentoProperty().set(ler(m, "data_nascimento"));
        v.telefoneProperty().set(ler(m, "telefone"));
        v.microareaProperty().set(ler(m, "microarea"));
        v.dumProperty().set(ler(m, "dum"));
        v.dppProperty().set(ler(m, "dpp"));
        try {
            v.igSemanasProperty().set(Integer.parseInt(ler(m, "ig_semanas").trim()));
        } catch (NumberFormatException ignored) {
            v.igSemanasProperty().set(0);
        }
        v.statusCicloProperty().set(ler(m, "status_ciclo"));
        v.riscoProperty().set(ler(m, "risco_gestacional"));
        v.dtpaProperty().set(ler(m, "dtpa"));
        v.sifilis1Property().set(ler(m, "sifilis1"));
        v.hiv1Property().set(ler(m, "hiv1"));
        v.hepB1Property().set(ler(m, "hep_b1"));
        v.hepC1Property().set(ler(m, "hep_c1"));
        v.sifilis3Property().set(ler(m, "sifilis3"));
        v.hiv3Property().set(ler(m, "hiv3"));
        v.classificacaoProperty().set(ler(m, "classificacao"));
        v.percentualProperty().set(ler(m, "percentual"));
        v.setPendenciasAutomaticas(ler(m, "pendencias_automaticas"));
        v.setRastreabilidade(ler(m, "rastreabilidade"));
    }

    private static void aplicarManual(GestanteLinhaVM v, Map<String, String> m) {
        v.acsResponsavelProperty().set(ler(m, "acs_responsavel"));
        v.statusManualProperty().set(ler(m, "status_manual"));
        v.setPendenciasManuais(ler(m, "pendencias_manuais"));

        aplicarConsulta(m, 1, v.c1DataProperty(), v.c1PaProperty(), v.c1PesoProperty(), v.c1AlturaProperty(), v.c1ProfProperty());
        aplicarConsulta(m, 2, v.c2DataProperty(), v.c2PaProperty(), v.c2PesoProperty(), v.c2AlturaProperty(), v.c2ProfProperty());
        aplicarConsulta(m, 3, v.c3DataProperty(), v.c3PaProperty(), v.c3PesoProperty(), v.c3AlturaProperty(), v.c3ProfProperty());
        aplicarConsulta(m, 4, v.c4DataProperty(), v.c4PaProperty(), v.c4PesoProperty(), v.c4AlturaProperty(), v.c4ProfProperty());
        aplicarConsulta(m, 5, v.c5DataProperty(), v.c5PaProperty(), v.c5PesoProperty(), v.c5AlturaProperty(), v.c5ProfProperty());
        aplicarConsulta(m, 6, v.c6DataProperty(), v.c6PaProperty(), v.c6PesoProperty(), v.c6AlturaProperty(), v.c6ProfProperty());
        aplicarConsulta(m, 7, v.c7DataProperty(), v.c7PaProperty(), v.c7PesoProperty(), v.c7AlturaProperty(), v.c7ProfProperty());

        v.visita1Property().set(ler(m, "visita1"));
        v.visita2Property().set(ler(m, "visita2"));
        v.visita3Property().set(ler(m, "visita3"));
        v.odontoDataProperty().set(ler(m, "odonto_data"));

        v.dumManualProperty().set(ler(m, "dum_manual"));
        v.dppManualProperty().set(ler(m, "dpp_manual"));
        v.dtpaManualProperty().set(ler(m, "dtpa_manual"));
        v.sifilis1ManualProperty().set(ler(m, "sifilis1_manual"));
        v.hiv1ManualProperty().set(ler(m, "hiv1_manual"));
        v.hepB1ManualProperty().set(ler(m, "hep_b1_manual"));
        v.hepC1ManualProperty().set(ler(m, "hep_c1_manual"));
        v.sifilis3ManualProperty().set(ler(m, "sifilis3_manual"));
        v.hiv3ManualProperty().set(ler(m, "hiv3_manual"));
        v.qtdConsultasPreNatalManualProperty().set(ler(m, "qtd_consultas_pre_natal_manual"));
        v.qtdConsultasAte12SemManualProperty().set(ler(m, "qtd_consultas_12sem_manual"));
        v.dataPrimeiraConsultaManualProperty().set(ler(m, "data_primeira_consulta_manual"));
        v.qtdPaManualProperty().set(ler(m, "qtd_pa_manual"));
        v.qtdPesoAlturaManualProperty().set(ler(m, "qtd_peso_altura_manual"));
        v.qtdVisitasAcsManualProperty().set(ler(m, "qtd_visitas_acs_manual"));
        v.qtdOdontoManualProperty().set(ler(m, "qtd_odonto_manual"));
        v.atualizarOrigemDados();
    }

    private static void colocarConsulta(Map<String, String> m, int i,
                                        StringProperty data, StringProperty pa, StringProperty peso,
                                        StringProperty altura, StringProperty profissional) {
        String p = "c" + i;
        colocar(m, p + "_data", data);
        colocar(m, p + "_pa", pa);
        colocar(m, p + "_peso", peso);
        colocar(m, p + "_altura", altura);
        colocar(m, p + "_profissional", profissional);
    }

    private static void aplicarConsulta(Map<String, String> m, int i,
                                        StringProperty data, StringProperty pa, StringProperty peso,
                                        StringProperty altura, StringProperty profissional) {
        String p = "c" + i;
        data.set(ler(m, p + "_data"));
        pa.set(ler(m, p + "_pa"));
        peso.set(ler(m, p + "_peso"));
        altura.set(ler(m, p + "_altura"));
        profissional.set(ler(m, p + "_profissional"));
    }

    private static void colocar(Map<String, String> m, String chave, StringProperty valor) {
        colocar(m, chave, valor.get());
    }

    private static void colocar(Map<String, String> m, String chave, String valor) {
        m.put(chave, valor == null ? "" : valor);
    }

    private static String ler(Map<String, String> m, String chave) {
        String v = m.get(chave);
        return v == null ? "" : v;
    }
}
