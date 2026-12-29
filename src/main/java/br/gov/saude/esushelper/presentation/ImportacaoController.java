package br.gov.saude.esushelper.presentation;

import br.gov.saude.esushelper.presentation.dto.GestanteLinhaVM;
import br.gov.saude.esushelper.presentation.dto.GestanteResumoDTO;
import br.gov.saude.esushelper.presentation.dto.ImportacaoResumoDTO;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class ImportacaoController {

    @FXML private Label lblArquivo;
    @FXML private Label lblStatus;
    @FXML private Label lblEquipe;
    @FXML private Label lblScore;
    @FXML private Label lblTituloCondicao;
    @FXML private Label lblStatusPill;
    @FXML private Label lblPageTitle;
    @FXML private Label lblKpiGestantes;
    @FXML private Label lblKpiScore;
    @FXML private Label lblKpiPercentual;
    @FXML private Label lblKpiClassificacao;
    @FXML private Label lblRodape;
    @FXML private VBox boxVazio;
    @FXML private VBox boxDados;
    @FXML private HBox boxStatus;
    @FXML private TableView<GestanteLinhaVM> tabela;
    @FXML private TableColumn<GestanteLinhaVM, String> colNome;
    @FXML private TableColumn<GestanteLinhaVM, String> colCpfCns;
    @FXML private TableColumn<GestanteLinhaVM, String> colNascimento;
    @FXML private TableColumn<GestanteLinhaVM, String> colTelefone;
    @FXML private TableColumn<GestanteLinhaVM, String> colMicro;
    @FXML private TableColumn<GestanteLinhaVM, String> colDum;
    @FXML private TableColumn<GestanteLinhaVM, String> colDpp;
    @FXML private TableColumn<GestanteLinhaVM, Number> colIg;
    @FXML private TableColumn<GestanteLinhaVM, String> colStatusCiclo;
    @FXML private TableColumn<GestanteLinhaVM, String> colRisco;
    @FXML private TableColumn<GestanteLinhaVM, String> colDtpa;
    @FXML private TableColumn<GestanteLinhaVM, String> colSifilis1;
    @FXML private TableColumn<GestanteLinhaVM, String> colHiv1;
    @FXML private TableColumn<GestanteLinhaVM, String> colHepB1;
    @FXML private TableColumn<GestanteLinhaVM, String> colHepC1;
    @FXML private TableColumn<GestanteLinhaVM, String> colSifilis3;
    @FXML private TableColumn<GestanteLinhaVM, String> colHiv3;
    @FXML private TableColumn<GestanteLinhaVM, String> colClassificacao;
    @FXML private TableColumn<GestanteLinhaVM, String> colPercentual;
    @FXML private TableColumn<GestanteLinhaVM, String> colOrigem;
    @FXML private TableColumn<GestanteLinhaVM, String> colPendencias;

    @FXML private TableColumn<GestanteLinhaVM, String> colAcs;
    @FXML private TableColumn<GestanteLinhaVM, String> colStatusManual;
    @FXML private TableColumn<GestanteLinhaVM, String> colC1Data; @FXML private TableColumn<GestanteLinhaVM, String> colC1Pa; @FXML private TableColumn<GestanteLinhaVM, String> colC1Peso; @FXML private TableColumn<GestanteLinhaVM, String> colC1Altura; @FXML private TableColumn<GestanteLinhaVM, String> colC1Prof;
    @FXML private TableColumn<GestanteLinhaVM, String> colC2Data; @FXML private TableColumn<GestanteLinhaVM, String> colC2Pa; @FXML private TableColumn<GestanteLinhaVM, String> colC2Peso; @FXML private TableColumn<GestanteLinhaVM, String> colC2Altura; @FXML private TableColumn<GestanteLinhaVM, String> colC2Prof;
    @FXML private TableColumn<GestanteLinhaVM, String> colC3Data; @FXML private TableColumn<GestanteLinhaVM, String> colC3Pa; @FXML private TableColumn<GestanteLinhaVM, String> colC3Peso; @FXML private TableColumn<GestanteLinhaVM, String> colC3Altura; @FXML private TableColumn<GestanteLinhaVM, String> colC3Prof;
    @FXML private TableColumn<GestanteLinhaVM, String> colC4Data; @FXML private TableColumn<GestanteLinhaVM, String> colC4Pa; @FXML private TableColumn<GestanteLinhaVM, String> colC4Peso; @FXML private TableColumn<GestanteLinhaVM, String> colC4Altura; @FXML private TableColumn<GestanteLinhaVM, String> colC4Prof;
    @FXML private TableColumn<GestanteLinhaVM, String> colC5Data; @FXML private TableColumn<GestanteLinhaVM, String> colC5Pa; @FXML private TableColumn<GestanteLinhaVM, String> colC5Peso; @FXML private TableColumn<GestanteLinhaVM, String> colC5Altura; @FXML private TableColumn<GestanteLinhaVM, String> colC5Prof;
    @FXML private TableColumn<GestanteLinhaVM, String> colC6Data; @FXML private TableColumn<GestanteLinhaVM, String> colC6Pa; @FXML private TableColumn<GestanteLinhaVM, String> colC6Peso; @FXML private TableColumn<GestanteLinhaVM, String> colC6Altura; @FXML private TableColumn<GestanteLinhaVM, String> colC6Prof;
    @FXML private TableColumn<GestanteLinhaVM, String> colC7Data; @FXML private TableColumn<GestanteLinhaVM, String> colC7Pa; @FXML private TableColumn<GestanteLinhaVM, String> colC7Peso; @FXML private TableColumn<GestanteLinhaVM, String> colC7Altura; @FXML private TableColumn<GestanteLinhaVM, String> colC7Prof;
    @FXML private TableColumn<GestanteLinhaVM, String> colVisita1; @FXML private TableColumn<GestanteLinhaVM, String> colVisita2; @FXML private TableColumn<GestanteLinhaVM, String> colVisita3;
    @FXML private TableColumn<GestanteLinhaVM, String> colOdontoData;

    @FXML private Button btnSelecionarCsv;
    @FXML private Button btnExportarXlsx;
    @FXML private Button btnExportarPdf;
    @FXML private Button btnPreencherManual;
    @FXML private Button btnSalvar;
    @FXML private Button btnVerRegistrados;
    @FXML private Button btnVoltar;
    @FXML private ProgressIndicator progress;

    private IndicadorFacade facade;
    private IndicadorFacade.ResultadoIndicadorCache ultimoCache;
    private ImportacaoResumoDTO ultimoResumo;
    private Scene cenaPrincipal;
    private Stage palco;
    private PreenchimentoManualView manualView;

    public void setFacade(IndicadorFacade facade) { this.facade = facade; }
    private PersistenciaManualService persistenciaManual() {
        return facade == null ? null : facade.persistenciaManual();
    }

    public void setCondicaoSelecionada(String nome) {
        if (nome == null || nome.isBlank()) return;
        if (lblTituloCondicao != null) lblTituloCondicao.setText(nome);
        if (lblPageTitle != null) lblPageTitle.setText(nome);
        if (lblRodape != null) lblRodape.setText("Gestão-APS • " + nome);
    }

    @FXML
    public void initialize() {
        colNome.setCellValueFactory(c -> c.getValue().nomeProperty());
        colCpfCns.setCellValueFactory(c -> c.getValue().cpfCnsProperty());
        colNascimento.setCellValueFactory(c -> c.getValue().dataNascimentoProperty());
        colTelefone.setCellValueFactory(c -> c.getValue().telefoneProperty());
        colMicro.setCellValueFactory(c -> c.getValue().microareaProperty());
        colDum.setCellValueFactory(c -> c.getValue().dumProperty());
        colDpp.setCellValueFactory(c -> c.getValue().dppProperty());
        colIg.setCellValueFactory(c -> c.getValue().igSemanasProperty());
        colStatusCiclo.setCellValueFactory(c -> c.getValue().statusCicloProperty());
        colRisco.setCellValueFactory(c -> c.getValue().riscoProperty());
        colDtpa.setCellValueFactory(c -> c.getValue().dtpaProperty());
        colSifilis1.setCellValueFactory(c -> c.getValue().sifilis1Property());
        colHiv1.setCellValueFactory(c -> c.getValue().hiv1Property());
        colHepB1.setCellValueFactory(c -> c.getValue().hepB1Property());
        colHepC1.setCellValueFactory(c -> c.getValue().hepC1Property());
        colSifilis3.setCellValueFactory(c -> c.getValue().sifilis3Property());
        colHiv3.setCellValueFactory(c -> c.getValue().hiv3Property());
        colClassificacao.setCellValueFactory(c -> c.getValue().classificacaoProperty());
        colPercentual.setCellValueFactory(c -> c.getValue().percentualProperty());
        if (colOrigem != null) colOrigem.setCellValueFactory(c -> c.getValue().origemDadosProperty());
        colPendencias.setCellValueFactory(c -> c.getValue().pendenciasProperty());

        bindSomenteLeitura(colAcs, GestanteLinhaVM::acsResponsavelProperty);
        bindSomenteLeitura(colStatusManual, GestanteLinhaVM::statusManualProperty);

        bindConsulta(colC1Data,colC1Pa,colC1Peso,colC1Altura,colC1Prof, GestanteLinhaVM::c1DataProperty,GestanteLinhaVM::c1PaProperty,GestanteLinhaVM::c1PesoProperty,GestanteLinhaVM::c1AlturaProperty,GestanteLinhaVM::c1ProfProperty);
        bindConsulta(colC2Data,colC2Pa,colC2Peso,colC2Altura,colC2Prof, GestanteLinhaVM::c2DataProperty,GestanteLinhaVM::c2PaProperty,GestanteLinhaVM::c2PesoProperty,GestanteLinhaVM::c2AlturaProperty,GestanteLinhaVM::c2ProfProperty);
        bindConsulta(colC3Data,colC3Pa,colC3Peso,colC3Altura,colC3Prof, GestanteLinhaVM::c3DataProperty,GestanteLinhaVM::c3PaProperty,GestanteLinhaVM::c3PesoProperty,GestanteLinhaVM::c3AlturaProperty,GestanteLinhaVM::c3ProfProperty);
        bindConsulta(colC4Data,colC4Pa,colC4Peso,colC4Altura,colC4Prof, GestanteLinhaVM::c4DataProperty,GestanteLinhaVM::c4PaProperty,GestanteLinhaVM::c4PesoProperty,GestanteLinhaVM::c4AlturaProperty,GestanteLinhaVM::c4ProfProperty);
        bindConsulta(colC5Data,colC5Pa,colC5Peso,colC5Altura,colC5Prof, GestanteLinhaVM::c5DataProperty,GestanteLinhaVM::c5PaProperty,GestanteLinhaVM::c5PesoProperty,GestanteLinhaVM::c5AlturaProperty,GestanteLinhaVM::c5ProfProperty);
        bindConsulta(colC6Data,colC6Pa,colC6Peso,colC6Altura,colC6Prof, GestanteLinhaVM::c6DataProperty,GestanteLinhaVM::c6PaProperty,GestanteLinhaVM::c6PesoProperty,GestanteLinhaVM::c6AlturaProperty,GestanteLinhaVM::c6ProfProperty);
        bindConsulta(colC7Data,colC7Pa,colC7Peso,colC7Altura,colC7Prof, GestanteLinhaVM::c7DataProperty,GestanteLinhaVM::c7PaProperty,GestanteLinhaVM::c7PesoProperty,GestanteLinhaVM::c7AlturaProperty,GestanteLinhaVM::c7ProfProperty);

        bindSomenteLeitura(colVisita1, GestanteLinhaVM::visita1Property);
        bindSomenteLeitura(colVisita2, GestanteLinhaVM::visita2Property);
        bindSomenteLeitura(colVisita3, GestanteLinhaVM::visita3Property);
        bindSomenteLeitura(colOdontoData, GestanteLinhaVM::odontoDataProperty);

        // A tela principal é apenas visualização, filtros e exportação; edição ocorre na tela Mestre-Detalhe.
        tabela.setEditable(false);
        for (Button b : List.of(btnSelecionarCsv, btnPreencherManual, btnSalvar, btnVerRegistrados,
                btnExportarXlsx, btnExportarPdf, btnVoltar)) {
            if (b != null) b.setMinWidth(Region.USE_PREF_SIZE);
        }
        progress.setVisible(false);
        btnExportarXlsx.setDisable(true);
        btnExportarPdf.setDisable(true);
        btnPreencherManual.setDisable(true);
        btnSalvar.setDisable(true);
        mostrarEstadoVazio();
        setArquivoPlaceholder(true);
    }

    private void bindConsulta(TableColumn<GestanteLinhaVM,String> d, TableColumn<GestanteLinhaVM,String> pa, TableColumn<GestanteLinhaVM,String> peso, TableColumn<GestanteLinhaVM,String> alt, TableColumn<GestanteLinhaVM,String> prof,
                              java.util.function.Function<GestanteLinhaVM, javafx.beans.property.StringProperty> fd, java.util.function.Function<GestanteLinhaVM, javafx.beans.property.StringProperty> fpa, java.util.function.Function<GestanteLinhaVM, javafx.beans.property.StringProperty> fpeso, java.util.function.Function<GestanteLinhaVM, javafx.beans.property.StringProperty> falt, java.util.function.Function<GestanteLinhaVM, javafx.beans.property.StringProperty> fprof) {
        bindSomenteLeitura(d, fd);
        bindSomenteLeitura(pa, fpa);
        bindSomenteLeitura(peso, fpeso);
        bindSomenteLeitura(alt, falt);
        bindSomenteLeitura(prof, fprof);
    }

    private void bindSomenteLeitura(TableColumn<GestanteLinhaVM, String> col,
                                    java.util.function.Function<GestanteLinhaVM, javafx.beans.property.StringProperty> prop) {
        col.setCellValueFactory(c -> prop.apply(c.getValue()));
    }

    @FXML
    public void onSelecionarCsv() {
        if (facade == null) { mostrarErro("Aplicação não inicializada corretamente."); return; }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Selecionar CSV do PEC/e-SUS");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV (*.csv)", "*.csv"));
        File file = chooser.showOpenDialog(lblArquivo.getScene().getWindow());
        if (file == null) return;
        importar(file.toPath());
    }

    private void importar(Path path) {
        lblArquivo.setText(path.toString());
        setArquivoPlaceholder(false);
        lblStatus.setText("Processando arquivo CSV...");
        if (lblStatusPill != null) lblStatusPill.setText("Processando...");
        setStatusBanner("info");
        progress.setVisible(true);
        btnExportarXlsx.setDisable(true);
        btnExportarPdf.setDisable(true);
        btnPreencherManual.setDisable(true);
        btnSalvar.setDisable(true);

        Task<IndicadorFacade.ResultadoComResumo> task = new Task<>() {
            @Override protected IndicadorFacade.ResultadoComResumo call() { return facade.importarCsvComCache(path); }
        };
        task.setOnSucceeded(e -> { progress.setVisible(false); IndicadorFacade.ResultadoComResumo r = task.getValue(); ultimoResumo = r.resumo(); ultimoCache = r.cache(); preencher(ultimoResumo); });
        task.setOnFailed(e -> {
            progress.setVisible(false);
            Throwable ex = task.getException();
            String msg = ex == null ? "Erro desconhecido." : ex.getMessage();
            lblStatus.setText("Erro: " + msg);
            if (lblStatusPill != null) lblStatusPill.setText("Erro na importação");
            setStatusBanner("erro");
            mostrarErro(msg);
        });
        Thread t = new Thread(task, "importacao-csv"); t.setDaemon(true); t.start();
    }

    private void preencher(ImportacaoResumoDTO r) {
        lblStatus.setText(r.statusProcessamento() + " - " + r.mensagem());
        lblArquivo.setText("Arquivo: " + (r.tipoIndicador() == null ? "-" : r.tipoIndicador()));
        setArquivoPlaceholder(false);
        lblEquipe.setText("Equipe: " + nz(r.equipeNome()) + " | INE: " + nz(r.equipeIne()) + " | Tipo: " + nz(r.tipoEquipeAplicado()) + " | Offset: " + r.offsetDetectado());

        List<GestanteLinhaVM> linhas = r.gestantes().stream().map(GestanteLinhaVM::from).collect(java.util.stream.Collectors.toList());
        int mesclados = 0;
        if (persistenciaManual() != null) {
            try {
                mesclados = persistenciaManual().mesclarManuaisSalvos(linhas);
            } catch (Exception e) {
                lblStatus.setText(lblStatus.getText() + " | Aviso: não foi possível restaurar preenchimentos salvos: " + e.getMessage());
            }
        }

        // Reaplica overrides manuais sobre o CSV (manual NÃO é sobrescrito na reimportação) e recalcula score.
        if (facade != null && ultimoCache != null && mesclados > 0) {
            for (GestanteLinhaVM linha : linhas) {
                if (temOverrideManual(linha)) {
                    ultimoResumo = facade.aplicarOverrideManual(ultimoCache, linha, java.time.LocalDate.now());
                }
            }
            if (ultimoResumo != null) {
                r = ultimoResumo;
            }
        }

        preencherKpis(r);
        tabela.setItems(FXCollections.observableArrayList(linhas));
        boolean temDados = !linhas.isEmpty();
        mostrarEstadoDados(temDados);
        boolean podeExportar = "PROCESSADO".equals(r.statusProcessamento()) && temDados;
        btnExportarXlsx.setDisable(!podeExportar);
        btnExportarPdf.setDisable(!podeExportar);
        btnPreencherManual.setDisable(!podeExportar);
        btnSalvar.setDisable(!temDados || persistenciaManual() == null);
        if (mesclados > 0) {
            lblStatus.setText(lblStatus.getText() + " | " + mesclados + " preenchimento(s) manual(is) restaurado(s) do banco local (aplicados no cálculo).");
        }
        if (!r.avisos().isEmpty()) lblStatus.setText(lblStatus.getText() + " | Avisos: " + String.join(" ; ", r.avisos()));
        if (lblStatusPill != null) lblStatusPill.setText("PROCESSADO".equals(r.statusProcessamento()) ? "Importação processada" : nz(r.statusProcessamento()));
        setStatusBanner("PROCESSADO".equals(r.statusProcessamento()) ? "ok" : "info");
    }

    private void preencherKpis(ImportacaoResumoDTO r) {
        boolean avaliavel = r.pontuacaoEquipeMaxima() > 0;
        String detalheScore = avaliavel
                ? String.format("Score equipe: %d/%d (%.1f%%) | %s", r.pontuacaoEquipeObtida(), r.pontuacaoEquipeMaxima(), r.percentualEquipe(), r.classificacaoEquipe())
                : "Score equipe: NÃO AVALIADO (sem DUM/dados suficientes para cálculo automático)";
        lblScore.setText(String.format("Gestantes: %d (avaliadas: %d) | %s", r.totalGestantes(), r.totalAvaliadas(), detalheScore));
        if (lblKpiGestantes != null) lblKpiGestantes.setText(String.valueOf(r.totalGestantes()));
        if (lblKpiScore != null) lblKpiScore.setText(avaliavel ? (r.pontuacaoEquipeObtida() + "/" + r.pontuacaoEquipeMaxima()) : "-");
        if (lblKpiPercentual != null) lblKpiPercentual.setText(avaliavel ? String.format(java.util.Locale.ROOT, "%.1f%%", r.percentualEquipe()) : "-");
        if (lblKpiClassificacao != null) lblKpiClassificacao.setText(nz(r.classificacaoEquipe()));
        if (lblRodape != null) {
            String base = lblRodape.getText();
            String sufixo = avaliavel
                    ? " • " + r.totalGestantes() + " gestantes (" + r.totalAvaliadas() + " avaliadas) • manual complementa CSV quando salvo"
                    : " • " + r.totalGestantes() + " gestantes (0 avaliadas - conferir DUM/CSV)";
            lblRodape.setText((base == null || base.isBlank() ? "Gestão-APS" : base) + sufixo);
        }
    }

    private boolean temOverrideManual(GestanteLinhaVM l) {
        return l != null && l.temOverrideManual();
    }
    private static boolean notBlank(String s) { return s != null && !s.isBlank(); }

    /** Grava no SQLite todas as pacientes da lista (preenchidas ou não). */
    @FXML
    public void onSalvarTodos() {
        if (persistenciaManual() == null || tabela.getItems() == null || tabela.getItems().isEmpty()) return;
        try {
            int total = tabela.getItems().size();
            persistenciaManual().salvarTodos(tabela.getItems());
            lblStatus.setText("Preenchimento manual de " + total + " paciente(s) salvo no banco local.");
            if (lblStatusPill != null) lblStatusPill.setText("Registros salvos");
            setStatusBanner("ok");
        } catch (Exception e) {
            lblStatus.setText("Erro ao salvar no banco: " + e.getMessage());
            setStatusBanner("erro");
            mostrarErro("Não foi possível salvar os registros no banco: " + e.getMessage());
        }
    }

    /** Abre a lista de pacientes registrados no banco, editável ao selecionar. */
    @FXML
    public void onVerRegistrados() {
        if (persistenciaManual() == null) { mostrarErro("Aplicação não inicializada corretamente."); return; }
        try {
            List<GestanteLinhaVM> registrados = persistenciaManual().carregarTodos();
            abrirPreenchimento(registrados, null, true);
        } catch (Exception e) {
            mostrarErro("Não foi possível carregar os pacientes registrados: " + e.getMessage());
        }
    }

    @FXML
    public void onPreencherManual() {
        if (tabela.getItems() == null || tabela.getItems().isEmpty()) return;
        abrirPreenchimento(tabela.getItems(), tabela.getSelectionModel().getSelectedItem(), false);
    }

    private void abrirPreenchimento(List<GestanteLinhaVM> gestantes, GestanteLinhaVM selecionada, boolean modoBanco) {
        if (cenaPrincipal == null) cenaPrincipal = tabela.getScene();
        // A Scene desanexada perde getWindow() ao trocar de cena; guarde o Stage antes da troca.
        palco = cenaPrincipal.getWindow() instanceof Stage s
                ? s
                : (Stage) tabela.getScene().getWindow();

        PreenchimentoManualView view = new PreenchimentoManualView();
        view.setVersao("Versão 2.4");
        view.setModoSalvamentoBanco(modoBanco);

        view.setOnCarregarExtras(row -> {
            java.util.LinkedHashMap<String,String> m = new java.util.LinkedHashMap<>();
            m.put("odontoData", row.getOdontoData());
            m.put("dumManual", row.origem().getDumManual());
            m.put("dppManual", row.origem().getDppManual());
            m.put("dtpaManual", row.origem().getDtpaManual());
            m.put("qtdConsultasPreNatalManual", row.origem().getQtdConsultasPreNatalManual());
            m.put("qtdConsultasAte12SemManual", row.origem().getQtdConsultasAte12SemManual());
            m.put("dataPrimeiraConsultaManual", row.origem().getDataPrimeiraConsultaManual());
            m.put("qtdPaManual", row.origem().getQtdPaManual());
            m.put("qtdPesoAlturaManual", row.origem().getQtdPesoAlturaManual());
            m.put("qtdVisitasAcsManual", row.origem().getQtdVisitasAcsManual());
            m.put("qtdOdontoManual", row.origem().getQtdOdontoManual());
            m.put("sifilis1Manual", row.origem().getSifilis1Manual());
            m.put("hiv1Manual", row.origem().getHiv1Manual());
            m.put("hepB1Manual", row.origem().getHepB1Manual());
            m.put("hepC1Manual", row.origem().getHepC1Manual());
            m.put("sifilis3Manual", row.origem().getSifilis3Manual());
            m.put("hiv3Manual", row.origem().getHiv3Manual());
            return m;
        });
        view.setOnSalvarExtras((row, valores) -> {
            row.setOdontoData(valores.getOrDefault("odontoData", ""));
            row.origem().dumManualProperty().set(valores.getOrDefault("dumManual", ""));
            row.origem().dppManualProperty().set(valores.getOrDefault("dppManual", ""));
            row.origem().dtpaManualProperty().set(valores.getOrDefault("dtpaManual", ""));
            row.origem().qtdConsultasPreNatalManualProperty().set(valores.getOrDefault("qtdConsultasPreNatalManual", ""));
            row.origem().qtdConsultasAte12SemManualProperty().set(valores.getOrDefault("qtdConsultasAte12SemManual", ""));
            row.origem().dataPrimeiraConsultaManualProperty().set(valores.getOrDefault("dataPrimeiraConsultaManual", ""));
            row.origem().qtdPaManualProperty().set(valores.getOrDefault("qtdPaManual", ""));
            row.origem().qtdPesoAlturaManualProperty().set(valores.getOrDefault("qtdPesoAlturaManual", ""));
            row.origem().qtdVisitasAcsManualProperty().set(valores.getOrDefault("qtdVisitasAcsManual", ""));
            row.origem().qtdOdontoManualProperty().set(valores.getOrDefault("qtdOdontoManual", ""));
            row.origem().sifilis1ManualProperty().set(valores.getOrDefault("sifilis1Manual", ""));
            row.origem().hiv1ManualProperty().set(valores.getOrDefault("hiv1Manual", ""));
            row.origem().hepB1ManualProperty().set(valores.getOrDefault("hepB1Manual", ""));
            row.origem().hepC1ManualProperty().set(valores.getOrDefault("hepC1Manual", ""));
            row.origem().sifilis3ManualProperty().set(valores.getOrDefault("sifilis3Manual", ""));
            row.origem().hiv3ManualProperty().set(valores.getOrDefault("hiv3Manual", ""));
        });

        this.manualView = view;
        if (modoBanco) {
            view.setOnSalvarPaciente(row -> {
                try {
                    persistenciaManual().salvarUm(row.origem());
                    view.atualizarPaciente();
                    lblStatus.setText("Paciente \"" + row.getNome() + "\" salvo no banco local (" + row.getOrigemDados() + ").");
                    if (lblStatusPill != null) lblStatusPill.setText("Registros salvos");
                    setStatusBanner("ok");
                } catch (Exception e) {
                    mostrarErro("Não foi possível salvar o paciente no banco: " + e.getMessage());
                }
            });
        } else {
            view.setOnSalvarPaciente(row -> {
                salvarManualEAtualizarEquipe(row.origem());
                // Persiste também no banco local para não perder o complemento manual (Fase B/C).
                if (persistenciaManual() != null) {
                    try {
                        persistenciaManual().salvarUm(row.origem());
                        lblStatus.setText("Complemento de \"" + row.getNome() + "\" aplicado no cálculo, salvo e rastreado (" + row.getOrigemDados() + ").");
                        if (lblStatusPill != null) lblStatusPill.setText("Registros salvos");
                        setStatusBanner("ok");
                    } catch (Exception e) {
                        lblStatus.setText("Complemento aplicado no cálculo, mas falha ao salvar no banco local: " + e.getMessage());
                        if (lblStatusPill != null) lblStatusPill.setText("Aviso");
                    }
                }
            });
        }

        Runnable voltarLista = () -> executarRetornoSeguro(view, false);
        view.setOnConcluir(voltarLista);
        view.setOnVoltarLista(voltarLista);
        view.setOnVoltarInicio(() -> executarRetornoSeguro(view, true));

        // Campos manuais que complementam/corrigem a evidência automática do CSV (entram no cálculo - C3).
        List<PreenchimentoManualView.CampoExtra> extras = List.of(
                new PreenchimentoManualView.CampoExtra("dumManual", "DUM (correção manual)", "AAAA-MM-DD ou DD/MM/AAAA"),
                new PreenchimentoManualView.CampoExtra("dppManual", "DPP (correção manual)", "AAAA-MM-DD ou DD/MM/AAAA"),
                new PreenchimentoManualView.CampoExtra("dataPrimeiraConsultaManual", "1ª consulta pré-natal (data) - critério A", "DD/MM/AAAA"),
                new PreenchimentoManualView.CampoExtra("qtdConsultasAte12SemManual", "Qtd consultas até 12 sem (≤84 dias) - critério A", "Ex.: 1"),
                new PreenchimentoManualView.CampoExtra("qtdConsultasPreNatalManual", "Qtd consultas pré-natal total - critério B", "Ex.: 7"),
                new PreenchimentoManualView.CampoExtra("qtdPaManual", "Qtd aferições de PA - critério C", "Ex.: 7"),
                new PreenchimentoManualView.CampoExtra("qtdPesoAlturaManual", "Qtd peso+altura (mesmo dia) - critério D", "Ex.: 7"),
                new PreenchimentoManualView.CampoExtra("qtdVisitasAcsManual", "Qtd visitas ACS/TACS - critério E", "Ex.: 3"),
                new PreenchimentoManualView.CampoExtra("dtpaManual", "dTpa (data da dose) - critério F", "DD/MM/AAAA ou texto do e-SUS"),
                new PreenchimentoManualView.CampoExtra("sifilis1Manual", "Sífilis 1º tri (SIM/NAO) - critério G", "SIM"),
                new PreenchimentoManualView.CampoExtra("hiv1Manual", "HIV 1º tri (SIM/NAO) - critério G", "SIM"),
                new PreenchimentoManualView.CampoExtra("hepB1Manual", "Hepatite B 1º tri (SIM/NAO) - critério G", "SIM"),
                new PreenchimentoManualView.CampoExtra("hepC1Manual", "Hepatite C 1º tri (SIM/NAO) - critério G", "SIM"),
                new PreenchimentoManualView.CampoExtra("sifilis3Manual", "Sífilis 3º tri (SIM/NAO) - critério H", "SIM"),
                new PreenchimentoManualView.CampoExtra("hiv3Manual", "HIV 3º tri (SIM/NAO) - critério H", "SIM"),
                new PreenchimentoManualView.CampoExtra("qtdOdontoManual", "Qtd atendimento odontológico - critério K", "Ex.: 1"),
                new PreenchimentoManualView.CampoExtra("odontoData", "Odonto • Data da realização (registro)", "DD/MM/AAAA")
        );
        view.configurarCamposExtras("Complemento manual (cálculo)", extras);
        view.setDados(gestantes.stream().map(PreenchimentoManualView.GestanteRow::de).toList(),
                selecionada != null ? PreenchimentoManualView.GestanteRow.de(selecionada) : null);

        Stage stage = palco;
        Scene scene = new Scene(view, 1280, 760);
        aplicarCss(scene);
        stage.setScene(scene);
        stage.setTitle("Gestão-APS - Preenchimento Manual" + (modoBanco ? " (Pacientes registrados)" : ""));
    }

    private void atualizarKpisETabela() {
        if (ultimoResumo == null) return;
        preencherKpis(ultimoResumo);
        tabela.refresh();
    }

    /** Persistência manual na sessão + recálculo do score/percentual/pendências da equipe (com override efetivo). */
    private void salvarManualEAtualizarEquipe(GestanteLinhaVM linha) {
        if (linha == null) return;
        if (facade != null && ultimoCache != null) {
            ultimoResumo = facade.aplicarOverrideManual(ultimoCache, linha, java.time.LocalDate.now());
        } else {
            linha.recalcularPendencias();
        }
        atualizarKpisETabela();
        if (manualView != null) manualView.atualizarPaciente();
    }

    /** Garante que o retorno à lista sempre ocorra, mesmo se o recálculo falhar. */
    private void executarRetornoSeguro(PreenchimentoManualView view, boolean irParaInicio) {
        try {
            view.salvarPendente();
            if (ultimoResumo != null) {
                preencher(ultimoResumo);
            }
        } finally {
            if (irParaInicio) {
                onVoltar();
            } else {
                restaurarCenaPrincipal();
            }
        }
    }

    private void restaurarCenaPrincipal() {
        if (cenaPrincipal == null) return;
        Stage stage = palco != null ? palco : (Stage) tabela.getScene().getWindow();
        if (stage == null) return;
        stage.setScene(cenaPrincipal);
        stage.setTitle("Gestão-APS - " + nz(lblTituloCondicao != null ? lblTituloCondicao.getText() : "Gestação e Puerpério"));
    }

    private void aplicarCss(Scene scene) {
        var url = getClass().getResource("/ui/app.css");
        if (url != null) scene.getStylesheets().add(url.toExternalForm());
    }

    @FXML public void onExportarXlsx() { exportar(true); }
    @FXML public void onExportarPdf() { exportar(false); }

    @FXML
    public void onVoltar() {
        try {
            CondicaoSaudeView home = new CondicaoSaudeView();
            Stage stage = palco != null ? palco : (Stage) tabela.getScene().getWindow();
            home.setOnCancelar(stage::close);
            home.setOnConfiguracoes(() -> { Alert a = new Alert(Alert.AlertType.INFORMATION, "Configurações ainda não disponíveis nesta versão."); a.setHeaderText(null); a.showAndWait(); });
            home.setOnAvancar(item -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/importacao-view.fxml"));
                    Scene scene = new Scene(loader.load(), 1280, 760);
                    var url = getClass().getResource("/ui/app.css");
                    if (url != null) scene.getStylesheets().add(url.toExternalForm());
                    ImportacaoController c = loader.getController();
                    c.setFacade(facade);
                    c.setCondicaoSelecionada(item.titulo());
                    stage.setScene(scene);
                    stage.setTitle("Gestão-APS - " + item.titulo());
                } catch (Exception ex) { mostrarErro("Não foi possível abrir a tela de importação: " + ex.getMessage()); }
            });
            Scene scene = new Scene(home, 1280, 720);
            var url = getClass().getResource("/ui/app.css");
            if (url != null) scene.getStylesheets().add(url.toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Gestão-APS - Atenção Primária");
        } catch (Exception e) {
            mostrarErro("Não foi possível voltar: " + e.getMessage());
        }
    }

    private void mostrarEstadoVazio() {
        if (boxVazio != null) { boxVazio.setVisible(true); boxVazio.setManaged(true); }
        if (boxDados != null) { boxDados.setVisible(false); boxDados.setManaged(false); }
    }

    private void mostrarEstadoDados(boolean temDados) {
        if (boxVazio != null) { boxVazio.setVisible(!temDados); boxVazio.setManaged(!temDados); }
        if (boxDados != null) { boxDados.setVisible(temDados); boxDados.setManaged(temDados); }
    }

    private void setStatusBanner(String tipo) {
        if (boxStatus == null) return;
        boxStatus.getStyleClass().removeAll("banner-info", "banner-processado");
        boxStatus.getStyleClass().add("ok".equals(tipo) ? "banner-processado" : "banner-info");
    }

    private void setArquivoPlaceholder(boolean placeholder) {
        if (lblArquivo == null) return;
        lblArquivo.getStyleClass().removeAll("file-path-text", "file-path-placeholder");
        lblArquivo.getStyleClass().add(placeholder ? "file-path-placeholder" : "file-path-text");
    }

    private void exportar(boolean xlsx) {
        if (ultimoCache == null || ultimoResumo == null) return;
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Salvar relatório de Busca Ativa");
        if (xlsx) { chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel (*.xlsx)", "*.xlsx")); chooser.setInitialFileName("busca-ativa-gestacao.xlsx"); }
        else { chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF (*.pdf)", "*.pdf")); chooser.setInitialFileName("busca-ativa-gestacao.pdf"); }
        File file = chooser.showSaveDialog(lblArquivo.getScene().getWindow());
        if (file == null) return;
        try {
            if (xlsx) facade.exportarBuscaAtivaXlsx(ultimoResumo, ultimoCache, file.toPath());
            else facade.exportarBuscaAtivaPdf(ultimoResumo, ultimoCache, file.toPath());
            lblStatus.setText("Relatório exportado: " + file.getAbsolutePath());
        } catch (Exception e) { mostrarErro("Falha ao exportar: " + e.getMessage()); }
    }

    private void mostrarErro(String msg) { Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK); alert.setHeaderText("Erro"); alert.showAndWait(); }
    private static String nz(String s) { return s == null ? "" : s; }
}
