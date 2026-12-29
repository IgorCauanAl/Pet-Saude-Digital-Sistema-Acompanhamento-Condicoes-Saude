package br.gov.saude.esushelper.presentation.dto;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.property.IntegerProperty;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;

/** Linha mutável da tabela: dados automáticos (somente leitura) + campos manuais editáveis. */
public class GestanteLinhaVM {
    private String pendenciasAutomaticas = "";
    private final StringProperty origemDados = new SimpleStringProperty("CSV");
    private final StringProperty rastreabilidade = new SimpleStringProperty("");
    private final Map<String, String> baseAutomatica = new LinkedHashMap<>();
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

    // Overrides manuais que entram no cálculo (complementam/corrigem evidência do CSV)
    private final StringProperty dumManual = new SimpleStringProperty("");
    private final StringProperty dppManual = new SimpleStringProperty("");
    private final StringProperty dtpaManual = new SimpleStringProperty("");
    private final StringProperty sifilis1Manual = new SimpleStringProperty("");
    private final StringProperty hiv1Manual = new SimpleStringProperty("");
    private final StringProperty hepB1Manual = new SimpleStringProperty("");
    private final StringProperty hepC1Manual = new SimpleStringProperty("");
    private final StringProperty sifilis3Manual = new SimpleStringProperty("");
    private final StringProperty hiv3Manual = new SimpleStringProperty("");
    private final StringProperty qtdConsultasPreNatalManual = new SimpleStringProperty("");
    private final StringProperty qtdConsultasAte12SemManual = new SimpleStringProperty("");
    private final StringProperty dataPrimeiraConsultaManual = new SimpleStringProperty("");
    private final StringProperty qtdPaManual = new SimpleStringProperty("");
    private final StringProperty qtdPesoAlturaManual = new SimpleStringProperty("");
    private final StringProperty qtdVisitasAcsManual = new SimpleStringProperty("");
    private final StringProperty qtdOdontoManual = new SimpleStringProperty("");

    private String qtdConsultasPreNatalAuto = "";
    private String qtdConsultasAte12SemAuto = "";
    private String dataUltimaConsultaAuto = "";
    private String qtdPaAuto = "";
    private String qtdPesoAlturaAuto = "";
    private String qtdVisitasAcsAuto = "";
    private String qtdOdontoAuto = "";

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
        String[] separados = separarAlertas(nz(dto.alertas()));
        v.pendenciasAutomaticas = juntar(nz(dto.pendencias()), separados[0]);
        v.rastreabilidade.set(separados[1]);
        v.atualizarOrigemDados();
        v.pontuacaoExibida = dto.pontuacaoObtida() + "/" + dto.pontuacaoMaxima();
        v.recalcularPendencias();
        return v;
    }

    /** Separa o texto de origem efetiva (rastreabilidade) dos demais alertas/pendências. */
    private static String[] separarAlertas(String alertas) {
        String origem = "";
        String outros = "";
        for (String parte : alertas.split(" \\| ")) {
            String p = parte.trim();
            if (p.isEmpty()) continue;
            if (p.startsWith("Fonte efetiva:")) {
                origem = juntar(origem, p);
            } else {
                outros = juntar(outros, p);
            }
        }
        return new String[]{outros, origem};
    }

    private static String juntar(String a, String b) {
        if (a == null || a.isBlank()) return nz(b);
        if (b == null || b.isBlank()) return a;
        return a + " | " + b;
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
    public StringProperty origemDadosProperty() { return origemDados; }
    public StringProperty rastreabilidadeProperty() { return rastreabilidade; }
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
    public String getOrigemDados() { return origemDados.get(); }
    public String getRastreabilidade() { return rastreabilidade.get(); }
    public void setRastreabilidade(String valor) {
        rastreabilidade.set(nz(valor));
        atualizarOrigemDados();
    }

    /** Rastreabilidade Fase C: origem efetiva (MANUAL / CSV / SEM EVIDÊNCIA) por campo. */
    public void atualizarOrigemDados() {
        int manuais = contarOverridesManuais();
        boolean semEvidencia = rastreabilidade.get().contains("SEM EVIDÊNCIA");
        if (manuais > 0) {
            origemDados.set("MANUAL (" + manuais + ")" + (semEvidencia ? " + SEM EVID." : ""));
        } else {
            origemDados.set(semEvidencia ? "CSV + SEM EVID." : "CSV");
        }
    }

    /** Snapshot dos valores automáticos (CSV) para comparar com o complemento manual na tela. */
    public void registrarBaseAutomatica(br.gov.saude.esushelper.domain.model.GestanteAvaliacao base) {
        baseAutomatica.clear();
        if (base == null) return;
        baseAutomatica.put("DUM", nz(base.dum()));
        baseAutomatica.put("DPP", nz(base.dpp()));
        baseAutomatica.put("dTpa", nz(base.dtpa()));
        baseAutomatica.put("Consultas pré-natal", nz(base.qtdConsultasPreNatal()));
        baseAutomatica.put("Consultas até 12 sem", nz(base.qtdConsultasAte12Sem()));
        baseAutomatica.put("1ª consulta (data)", nz(base.dataUltimaConsultaPreNatal()));
        baseAutomatica.put("PA (aferições)", nz(base.qtdAfericoesPa()));
        baseAutomatica.put("Peso+altura", nz(base.qtdPesoAlturaMesmoDia()));
        baseAutomatica.put("Visitas ACS", nz(base.qtdVisitasAcsTacs()));
        baseAutomatica.put("Odonto", nz(base.qtdAtendOdonto()));
        baseAutomatica.put("Sífilis 1º tri", nz(base.sifilis1Tri()));
        baseAutomatica.put("HIV 1º tri", nz(base.hiv1Tri()));
        baseAutomatica.put("HepB 1º tri", nz(base.hepB1Tri()));
        baseAutomatica.put("HepC 1º tri", nz(base.hepC1Tri()));
        baseAutomatica.put("Sífilis 3º tri", nz(base.sifilis3Tri()));
        baseAutomatica.put("HIV 3º tri", nz(base.hiv3Tri()));
    }

    public Map<String, String> baseAutomatica() { return Collections.unmodifiableMap(baseAutomatica); }

    /** Percorre os campos de override manual (rótulo, valor digitado). */
    public void forEachOverrideManual(BiConsumer<String, String> consumidor) {
        Map<String, StringProperty> campos = new LinkedHashMap<>();
        campos.put("DUM", dumManual);
        campos.put("DPP", dppManual);
        campos.put("dTpa", dtpaManual);
        campos.put("Consultas pré-natal", qtdConsultasPreNatalManual);
        campos.put("Consultas até 12 sem", qtdConsultasAte12SemManual);
        campos.put("1ª consulta (data)", dataPrimeiraConsultaManual);
        campos.put("PA (aferições)", qtdPaManual);
        campos.put("Peso+altura", qtdPesoAlturaManual);
        campos.put("Visitas ACS", qtdVisitasAcsManual);
        campos.put("Odonto", qtdOdontoManual);
        campos.put("Sífilis 1º tri", sifilis1Manual);
        campos.put("HIV 1º tri", hiv1Manual);
        campos.put("HepB 1º tri", hepB1Manual);
        campos.put("HepC 1º tri", hepC1Manual);
        campos.put("Sífilis 3º tri", sifilis3Manual);
        campos.put("HIV 3º tri", hiv3Manual);
        campos.forEach((rotulo, prop) -> consumidor.accept(rotulo, nz(prop.get())));
    }

    public int contarOverridesManuais() {
        final int[] total = {0};
        forEachOverrideManual((rotulo, valor) -> { if (!valor.isBlank()) total[0]++; });
        return total[0];
    }

    public boolean temOverrideManual() { return contarOverridesManuais() > 0; }

    /** Limpa todos os overrides manuais, restaurando o cálculo exclusivamente automático (CSV). */
    public void limparOverridesManuais() {
        dumManual.set(""); dppManual.set(""); dtpaManual.set("");
        sifilis1Manual.set(""); hiv1Manual.set(""); hepB1Manual.set(""); hepC1Manual.set("");
        sifilis3Manual.set(""); hiv3Manual.set("");
        qtdConsultasPreNatalManual.set(""); qtdConsultasAte12SemManual.set(""); dataPrimeiraConsultaManual.set("");
        qtdPaManual.set(""); qtdPesoAlturaManual.set(""); qtdVisitasAcsManual.set(""); qtdOdontoManual.set("");
        atualizarOrigemDados();
    }

    /** Comparativo legível: valor automático do CSV vs valor manual efetivo para campos complementados. */
    public String getComparativoAutomatico() {
        StringBuilder sb = new StringBuilder();
        forEachOverrideManual((campo, manual) -> {
            if (manual.isBlank()) return;
            String auto = baseAutomatica.getOrDefault(campo, "");
            if (auto.isBlank() || "-".equals(auto.trim())) auto = "sem evidência no CSV";
            if (sb.length() > 0) sb.append('\n');
            sb.append(campo).append(": CSV=").append(auto).append(" → MANUAL=").append(manual);
        });
        return sb.toString().trim();
    }

    // Overrides manuais (complemento/correção do CSV) - entram no cálculo
    public StringProperty dumManualProperty() { return dumManual; }
    public StringProperty dppManualProperty() { return dppManual; }
    public StringProperty dtpaManualProperty() { return dtpaManual; }
    public StringProperty sifilis1ManualProperty() { return sifilis1Manual; }
    public StringProperty hiv1ManualProperty() { return hiv1Manual; }
    public StringProperty hepB1ManualProperty() { return hepB1Manual; }
    public StringProperty hepC1ManualProperty() { return hepC1Manual; }
    public StringProperty sifilis3ManualProperty() { return sifilis3Manual; }
    public StringProperty hiv3ManualProperty() { return hiv3Manual; }
    public StringProperty qtdConsultasPreNatalManualProperty() { return qtdConsultasPreNatalManual; }
    public StringProperty qtdConsultasAte12SemManualProperty() { return qtdConsultasAte12SemManual; }
    public StringProperty dataPrimeiraConsultaManualProperty() { return dataPrimeiraConsultaManual; }
    public StringProperty qtdPaManualProperty() { return qtdPaManual; }
    public StringProperty qtdPesoAlturaManualProperty() { return qtdPesoAlturaManual; }
    public StringProperty qtdVisitasAcsManualProperty() { return qtdVisitasAcsManual; }
    public StringProperty qtdOdontoManualProperty() { return qtdOdontoManual; }

    public String getDumManual() { return nz(dumManual.get()); }
    public String getDppManual() { return nz(dppManual.get()); }
    public String getDtpaManual() { return nz(dtpaManual.get()); }
    public String getSifilis1Manual() { return nz(sifilis1Manual.get()); }
    public String getHiv1Manual() { return nz(hiv1Manual.get()); }
    public String getHepB1Manual() { return nz(hepB1Manual.get()); }
    public String getHepC1Manual() { return nz(hepC1Manual.get()); }
    public String getSifilis3Manual() { return nz(sifilis3Manual.get()); }
    public String getHiv3Manual() { return nz(hiv3Manual.get()); }
    public String getQtdConsultasPreNatalManual() { return nz(qtdConsultasPreNatalManual.get()); }
    public String getQtdConsultasAte12SemManual() { return nz(qtdConsultasAte12SemManual.get()); }
    public String getDataPrimeiraConsultaManual() { return nz(dataPrimeiraConsultaManual.get()); }
    public String getQtdPaManual() { return nz(qtdPaManual.get()); }
    public String getQtdPesoAlturaManual() { return nz(qtdPesoAlturaManual.get()); }
    public String getQtdVisitasAcsManual() { return nz(qtdVisitasAcsManual.get()); }
    public String getQtdOdontoManual() { return nz(qtdOdontoManual.get()); }

    public void setQtdConsultasPreNatalAuto(String v) { this.qtdConsultasPreNatalAuto = nz(v); }
    public void setQtdConsultasAte12SemAuto(String v) { this.qtdConsultasAte12SemAuto = nz(v); }
    public void setDataUltimaConsultaAuto(String v) { this.dataUltimaConsultaAuto = nz(v); }
    public void setQtdPaAuto(String v) { this.qtdPaAuto = nz(v); }
    public void setQtdPesoAlturaAuto(String v) { this.qtdPesoAlturaAuto = nz(v); }
    public void setQtdVisitasAcsAuto(String v) { this.qtdVisitasAcsAuto = nz(v); }
    public void setQtdOdontoAuto(String v) { this.qtdOdontoAuto = nz(v); }

    /** Atualiza campos exibidos após reavaliação (estado efetivo = auto + manual). */
    public void aplicarAvaliacao(br.gov.saude.esushelper.domain.model.GestanteAvaliacao g) {
        if (g == null) return;
        dum.set(nz(g.dum()));
        dpp.set(nz(g.dpp()));
        igSemanas.set(g.igSemanas() == null ? 0 : g.igSemanas());
        statusCiclo.set(g.statusCiclo() == null ? "" : g.statusCiclo().name());
        dtpa.set(nz(g.dtpa()));
        sifilis1.set(nz(g.sifilis1Tri()));
        hiv1.set(nz(g.hiv1Tri()));
        hepB1.set(nz(g.hepB1Tri()));
        hepC1.set(nz(g.hepC1Tri()));
        sifilis3.set(nz(g.sifilis3Tri()));
        hiv3.set(nz(g.hiv3Tri()));
        pontuacaoExibida = g.pontuacaoObtida() + "/" + g.pontuacaoMaxima();
        classificacao.set(g.classificacaoDesempenho() == null ? "" : g.classificacaoDesempenho().rotulo());
        percentual.set(String.format(java.util.Locale.ROOT, "%.1f", g.percentualAtingido()));
        String pendAuto = g.criterios().stream()
                .filter(c -> c.statusAvaliacao() != null && "PENDENTE".equals(c.statusAvaliacao().name()))
                .map(br.gov.saude.esushelper.domain.model.AvaliacaoCriterio::codigoCriterio)
                .collect(java.util.stream.Collectors.joining(", "));
        String[] separados = separarAlertas(String.join(" | ", g.alertas() == null ? java.util.List.of() : g.alertas()));
        this.rastreabilidade.set(separados[1]);
        this.pendenciasAutomaticas = juntar(pendAuto, separados[0]);
        atualizarOrigemDados();
        recalcularPendencias();
    }

    private String pontuacaoExibida = "";
    public String getPontuacaoExibida() { return nz(pontuacaoExibida); }
}
