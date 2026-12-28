package br.gov.saude.esushelper.presentation.dto;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.property.IntegerProperty;

/** Linha mutável da tabela: dados automáticos (somente leitura) + campos manuais editáveis. */
public class GestanteLinhaVM {
    private String pendenciasAutomaticas = "";
    // Automático
    private final StringProperty nome = new SimpleStringProperty();
    private final StringProperty cpfCns = new SimpleStringProperty();
    private final StringProperty dataNascimento = new SimpleStringProperty();
    private final StringProperty telefone = new SimpleStringProperty();
    private final StringProperty microarea = new SimpleStringProperty();
    private final StringProperty dum = new SimpleStringProperty();
    private final StringProperty dpp = new SimpleStringProperty();
    private final IntegerProperty igSemanas = new SimpleIntegerProperty();
    private final StringProperty statusCiclo = new SimpleStringProperty();
    private final StringProperty risco = new SimpleStringProperty();
    private final StringProperty dtpa = new SimpleStringProperty();
    private final StringProperty sifilis1 = new SimpleStringProperty();
    private final StringProperty hiv1 = new SimpleStringProperty();
    private final StringProperty hepB1 = new SimpleStringProperty();
    private final StringProperty hepC1 = new SimpleStringProperty();
    private final StringProperty sifilis3 = new SimpleStringProperty();
    private final StringProperty hiv3 = new SimpleStringProperty();
    private final StringProperty classificacao = new SimpleStringProperty();
    private final StringProperty percentual = new SimpleStringProperty();
    private final StringProperty pendencias = new SimpleStringProperty();
    private final StringProperty pendenciasManuais = new SimpleStringProperty("");

    // Manual - gestão
    private final StringProperty acsResponsavel = new SimpleStringProperty("");
    private final StringProperty statusManual = new SimpleStringProperty("");

    // Consultas 1..7 (data, pa, peso, altura, profissional)
    private final StringProperty c1Data = new SimpleStringProperty("");
    private final StringProperty c1Pa = new SimpleStringProperty("");
    private final StringProperty c1Peso = new SimpleStringProperty("");
    private final StringProperty c1Altura = new SimpleStringProperty("");
    private final StringProperty c1Prof = new SimpleStringProperty("");
    private final StringProperty c2Data = new SimpleStringProperty("");
    private final StringProperty c2Pa = new SimpleStringProperty("");
    private final StringProperty c2Peso = new SimpleStringProperty("");
    private final StringProperty c2Altura = new SimpleStringProperty("");
    private final StringProperty c2Prof = new SimpleStringProperty("");
    private final StringProperty c3Data = new SimpleStringProperty("");
    private final StringProperty c3Pa = new SimpleStringProperty("");
    private final StringProperty c3Peso = new SimpleStringProperty("");
    private final StringProperty c3Altura = new SimpleStringProperty("");
    private final StringProperty c3Prof = new SimpleStringProperty("");
    private final StringProperty c4Data = new SimpleStringProperty("");
    private final StringProperty c4Pa = new SimpleStringProperty("");
    private final StringProperty c4Peso = new SimpleStringProperty("");
    private final StringProperty c4Altura = new SimpleStringProperty("");
    private final StringProperty c4Prof = new SimpleStringProperty("");
    private final StringProperty c5Data = new SimpleStringProperty("");
    private final StringProperty c5Pa = new SimpleStringProperty("");
    private final StringProperty c5Peso = new SimpleStringProperty("");
    private final StringProperty c5Altura = new SimpleStringProperty("");
    private final StringProperty c5Prof = new SimpleStringProperty("");
    private final StringProperty c6Data = new SimpleStringProperty("");
    private final StringProperty c6Pa = new SimpleStringProperty("");
    private final StringProperty c6Peso = new SimpleStringProperty("");
    private final StringProperty c6Altura = new SimpleStringProperty("");
    private final StringProperty c6Prof = new SimpleStringProperty("");
    private final StringProperty c7Data = new SimpleStringProperty("");
    private final StringProperty c7Pa = new SimpleStringProperty("");
    private final StringProperty c7Peso = new SimpleStringProperty("");
    private final StringProperty c7Altura = new SimpleStringProperty("");
    private final StringProperty c7Prof = new SimpleStringProperty("");

    // Visitas domiciliares e odonto
    private final StringProperty visita1 = new SimpleStringProperty("");
    private final StringProperty visita2 = new SimpleStringProperty("");
    private final StringProperty visita3 = new SimpleStringProperty("");
    private final StringProperty odontoData = new SimpleStringProperty("");

    public static GestanteLinhaVM from(GestanteResumoDTO dto) {
        GestanteLinhaVM v = new GestanteLinhaVM();
        v.nome.set(nz(dto.nome()));
        v.cpfCns.set(nz(dto.cpfCns()));
        v.dataNascimento.set(nz(dto.dataNascimento()));
        v.telefone.set(nz(dto.telefone()));
        v.microarea.set(nz(dto.microarea()));
        v.dum.set(nz(dto.dum()));
        v.dpp.set(nz(dto.dpp()));
        v.igSemanas.set(dto.igSemanas() == null ? 0 : dto.igSemanas());
        v.statusCiclo.set(nz(dto.statusCiclo()));
        v.risco.set(nz(dto.riscoGestacional()));
        v.dtpa.set(nz(dto.dtpa()));
        v.sifilis1.set(nz(dto.sifilis1Tri()));
        v.hiv1.set(nz(dto.hiv1Tri()));
        v.hepB1.set(nz(dto.hepB1Tri()));
        v.hepC1.set(nz(dto.hepC1Tri()));
        v.sifilis3.set(nz(dto.sifilis3Tri()));
        v.hiv3.set(nz(dto.hiv3Tri()));
        v.classificacao.set(nz(dto.classificacao()));
        v.percentual.set(String.format(java.util.Locale.ROOT, "%.1f", dto.percentualAtingido()));
        v.pendenciasAutomaticas = nz(dto.pendencias());
        v.recalcularPendencias();
        return v;
    }

    /** Recalcula as pendências exibidas combinando critérios automáticos e observações manuais. */
    public void recalcularPendencias() {
        String automaticas = pendenciasAutomaticas == null ? "" : pendenciasAutomaticas.trim();
        String manuais = pendenciasManuais.get() == null ? "" : pendenciasManuais.get().trim();
        if (automaticas.isEmpty()) {
            pendencias.set(manuais);
        } else if (manuais.isEmpty() || manuais.equals(automaticas)) {
            pendencias.set(automaticas);
        } else {
            pendencias.set(automaticas + " | " + manuais);
        }
    }

    private static String nz(String s) { return s == null ? "" : s; }

    public StringProperty nomeProperty() { return nome; }
    public StringProperty cpfCnsProperty() { return cpfCns; }
    public StringProperty dataNascimentoProperty() { return dataNascimento; }
    public StringProperty telefoneProperty() { return telefone; }
    public StringProperty microareaProperty() { return microarea; }
    public StringProperty dumProperty() { return dum; }
    public StringProperty dppProperty() { return dpp; }
    public IntegerProperty igSemanasProperty() { return igSemanas; }
    public StringProperty statusCicloProperty() { return statusCiclo; }
    public StringProperty riscoProperty() { return risco; }
    public StringProperty dtpaProperty() { return dtpa; }
    public StringProperty sifilis1Property() { return sifilis1; }
    public StringProperty hiv1Property() { return hiv1; }
    public StringProperty hepB1Property() { return hepB1; }
    public StringProperty hepC1Property() { return hepC1; }
    public StringProperty sifilis3Property() { return sifilis3; }
    public StringProperty hiv3Property() { return hiv3; }
    public StringProperty classificacaoProperty() { return classificacao; }
    public StringProperty percentualProperty() { return percentual; }
    public StringProperty pendenciasProperty() { return pendencias; }
    public StringProperty pendenciasManuaisProperty() { return pendenciasManuais; }

    public StringProperty acsResponsavelProperty() { return acsResponsavel; }
    public StringProperty statusManualProperty() { return statusManual; }

    public StringProperty c1DataProperty() { return c1Data; }
    public StringProperty c1PaProperty() { return c1Pa; }
    public StringProperty c1PesoProperty() { return c1Peso; }
    public StringProperty c1AlturaProperty() { return c1Altura; }
    public StringProperty c1ProfProperty() { return c1Prof; }
    public StringProperty c2DataProperty() { return c2Data; }
    public StringProperty c2PaProperty() { return c2Pa; }
    public StringProperty c2PesoProperty() { return c2Peso; }
    public StringProperty c2AlturaProperty() { return c2Altura; }
    public StringProperty c2ProfProperty() { return c2Prof; }
    public StringProperty c3DataProperty() { return c3Data; }
    public StringProperty c3PaProperty() { return c3Pa; }
    public StringProperty c3PesoProperty() { return c3Peso; }
    public StringProperty c3AlturaProperty() { return c3Altura; }
    public StringProperty c3ProfProperty() { return c3Prof; }
    public StringProperty c4DataProperty() { return c4Data; }
    public StringProperty c4PaProperty() { return c4Pa; }
    public StringProperty c4PesoProperty() { return c4Peso; }
    public StringProperty c4AlturaProperty() { return c4Altura; }
    public StringProperty c4ProfProperty() { return c4Prof; }
    public StringProperty c5DataProperty() { return c5Data; }
    public StringProperty c5PaProperty() { return c5Pa; }
    public StringProperty c5PesoProperty() { return c5Peso; }
    public StringProperty c5AlturaProperty() { return c5Altura; }
    public StringProperty c5ProfProperty() { return c5Prof; }
    public StringProperty c6DataProperty() { return c6Data; }
    public StringProperty c6PaProperty() { return c6Pa; }
    public StringProperty c6PesoProperty() { return c6Peso; }
    public StringProperty c6AlturaProperty() { return c6Altura; }
    public StringProperty c6ProfProperty() { return c6Prof; }
    public StringProperty c7DataProperty() { return c7Data; }
    public StringProperty c7PaProperty() { return c7Pa; }
    public StringProperty c7PesoProperty() { return c7Peso; }
    public StringProperty c7AlturaProperty() { return c7Altura; }
    public StringProperty c7ProfProperty() { return c7Prof; }

    public StringProperty visita1Property() { return visita1; }
    public StringProperty visita2Property() { return visita2; }
    public StringProperty visita3Property() { return visita3; }
    public StringProperty odontoDataProperty() { return odontoData; }

    public String getNome() { return nome.get(); }
    public String getMicroarea() { return microarea.get(); }
    public String getCpfCns() { return cpfCns.get(); }
    public String getClassificacao() { return classificacao.get(); }
    public String getPercentual() { return percentual.get(); }
    public String getTelefone() { return telefone.get(); }
    public String getDpp() { return dpp.get(); }
    public String getIgSemanas() { return igSemanas.get() == 0 ? "" : String.valueOf(igSemanas.get()); }
    public String getRisco() { return risco.get(); }
    public String getPendenciasManuais() { return pendenciasManuais.get(); }
    public void setPendenciasManuais(String valor) {
        pendenciasManuais.set(nz(valor));
        recalcularPendencias();
    }
    public String getPendenciasAutomaticas() { return nz(pendenciasAutomaticas); }
    public void setPendenciasAutomaticas(String valor) {
        pendenciasAutomaticas = nz(valor);
        recalcularPendencias();
    }
    public String getPendencias() { return pendencias.get(); }
}
