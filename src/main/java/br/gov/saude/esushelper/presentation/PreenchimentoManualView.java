package br.gov.saude.esushelper.presentation;

import br.gov.saude.esushelper.presentation.dto.GestanteLinhaVM;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

public class PreenchimentoManualView extends BorderPane {

    /**
     * Adapta a linha da tabela principal (GestanteLinhaVM) para o formulário Mestre-Detalhe.
     * Todos os setters gravam diretamente no modelo da sessão, sem alterar o parser CSV.
     */
    public static final class GestanteRow {
        private final GestanteLinhaVM origem;

        private GestanteRow(GestanteLinhaVM origem) { this.origem = origem; }

        public static GestanteRow de(GestanteLinhaVM origem) { return new GestanteRow(origem); }

        public GestanteLinhaVM origem() { return origem; }

        public String getNome() { return origem.getNome(); }
        public String getMicroarea() { return origem.getMicroarea(); }
        public String getCpfCns() { return origem.getCpfCns(); }
        public String getPendencias() { return origem.getPendenciasManuais(); }
        public String getClassificacao() { return origem.getClassificacao(); }
        public String getPercentual() { return origem.getPercentual(); }
        public String getTelefone() { return origem.getTelefone(); }
        public String getDpp() { return origem.getDpp(); }
        public String getIgSemanas() { return origem.getIgSemanas(); }
        public String getRisco() { return origem.getRisco(); }
        public String getOrigemDados() { return origem.getOrigemDados(); }
        public String getRastreabilidade() { return origem.getRastreabilidade(); }
        public String getComparativoAutomatico() { return origem.getComparativoAutomatico(); }
        public String getPendenciasEfetivas() { return origem.getPendencias(); }
        public boolean temOverrideManual() { return origem.temOverrideManual(); }
        public void limparOverridesManuais() { origem.limparOverridesManuais(); }

        public String getAcsResponsavel() { return origem.acsResponsavelProperty().get(); }
        public void setAcsResponsavel(String v) { origem.acsResponsavelProperty().set(v); }
        public String getStatusManual() { return origem.statusManualProperty().get(); }
        public void setStatusManual(String v) { origem.statusManualProperty().set(v); }
        public void setPendencias(String v) { origem.setPendenciasManuais(v); }

        public ConsultaManual getConsulta(int i) {
            return switch (i) {
                case 0 -> new ConsultaManual(origem.c1DataProperty().get(), origem.c1PaProperty().get(), origem.c1PesoProperty().get(), origem.c1AlturaProperty().get(), origem.c1ProfProperty().get());
                case 1 -> new ConsultaManual(origem.c2DataProperty().get(), origem.c2PaProperty().get(), origem.c2PesoProperty().get(), origem.c2AlturaProperty().get(), origem.c2ProfProperty().get());
                case 2 -> new ConsultaManual(origem.c3DataProperty().get(), origem.c3PaProperty().get(), origem.c3PesoProperty().get(), origem.c3AlturaProperty().get(), origem.c3ProfProperty().get());
                case 3 -> new ConsultaManual(origem.c4DataProperty().get(), origem.c4PaProperty().get(), origem.c4PesoProperty().get(), origem.c4AlturaProperty().get(), origem.c4ProfProperty().get());
                case 4 -> new ConsultaManual(origem.c5DataProperty().get(), origem.c5PaProperty().get(), origem.c5PesoProperty().get(), origem.c5AlturaProperty().get(), origem.c5ProfProperty().get());
                case 5 -> new ConsultaManual(origem.c6DataProperty().get(), origem.c6PaProperty().get(), origem.c6PesoProperty().get(), origem.c6AlturaProperty().get(), origem.c6ProfProperty().get());
                case 6 -> new ConsultaManual(origem.c7DataProperty().get(), origem.c7PaProperty().get(), origem.c7PesoProperty().get(), origem.c7AlturaProperty().get(), origem.c7ProfProperty().get());
                default -> new ConsultaManual("", "", "", "", "");
            };
        }

        public void setConsulta(int i, ConsultaManual c) {
            switch (i) {
                case 0 -> {
                    origem.c1DataProperty().set(c.data()); origem.c1PaProperty().set(c.pa());
                    origem.c1PesoProperty().set(c.peso()); origem.c1AlturaProperty().set(c.altura());
                    origem.c1ProfProperty().set(c.profissional());
                }
                case 1 -> {
                    origem.c2DataProperty().set(c.data()); origem.c2PaProperty().set(c.pa());
                    origem.c2PesoProperty().set(c.peso()); origem.c2AlturaProperty().set(c.altura());
                    origem.c2ProfProperty().set(c.profissional());
                }
                case 2 -> {
                    origem.c3DataProperty().set(c.data()); origem.c3PaProperty().set(c.pa());
                    origem.c3PesoProperty().set(c.peso()); origem.c3AlturaProperty().set(c.altura());
                    origem.c3ProfProperty().set(c.profissional());
                }
                case 3 -> {
                    origem.c4DataProperty().set(c.data()); origem.c4PaProperty().set(c.pa());
                    origem.c4PesoProperty().set(c.peso()); origem.c4AlturaProperty().set(c.altura());
                    origem.c4ProfProperty().set(c.profissional());
                }
                case 4 -> {
                    origem.c5DataProperty().set(c.data()); origem.c5PaProperty().set(c.pa());
                    origem.c5PesoProperty().set(c.peso()); origem.c5AlturaProperty().set(c.altura());
                    origem.c5ProfProperty().set(c.profissional());
                }
                case 5 -> {
                    origem.c6DataProperty().set(c.data()); origem.c6PaProperty().set(c.pa());
                    origem.c6PesoProperty().set(c.peso()); origem.c6AlturaProperty().set(c.altura());
                    origem.c6ProfProperty().set(c.profissional());
                }
                case 6 -> {
                    origem.c7DataProperty().set(c.data()); origem.c7PaProperty().set(c.pa());
                    origem.c7PesoProperty().set(c.peso()); origem.c7AlturaProperty().set(c.altura());
                    origem.c7ProfProperty().set(c.profissional());
                }
                default -> { }
            }
        }

        public String getVisita1() { return origem.visita1Property().get(); }
        public void setVisita1(String v) { origem.visita1Property().set(v); }
        public String getVisita2() { return origem.visita2Property().get(); }
        public void setVisita2(String v) { origem.visita2Property().set(v); }
        public String getVisita3() { return origem.visita3Property().get(); }
        public void setVisita3(String v) { origem.visita3Property().set(v); }
        public String getOdontoData() { return origem.odontoDataProperty().get(); }
        public void setOdontoData(String v) { origem.odontoDataProperty().set(v); }
    }

    public record ConsultaManual(String data, String pa, String peso, String altura, String profissional) {}

    /**
     * Permite conectar dinamicamente quaisquer colunas extras existentes no modelo real
     * (ex.: bloco "Manual - O..." / "Data reali..." visível na tabela antiga).
     */
    public record CampoExtra(String chave, String rotulo, String placeholder) {}

    private static class ConsultaFields {
        final TextField txtData = criarCampo("DD/MM/AAAA");
        final TextField txtPa = criarCampo("Ex.: 120/80");
        final TextField txtPeso = criarCampo("kg");
        final TextField txtAltura = criarCampo("cm ou m");
        final TextField txtProfissional = criarCampo("Nome do profissional");
    }

    private final ObservableList<GestanteRow> listaBase = FXCollections.observableArrayList();
    private final FilteredList<GestanteRow> listaFiltrada = new FilteredList<>(listaBase, r -> true);

    // Sidebar de pacientes
    private final TextField txtBuscaPaciente = new TextField();
    private final Button chipTodas = new Button("Todas");
    private final Button chipPendentes = new Button("Com pendências");
    private final Button chipManuais = new Button("Com complemento manual");
    private final ListView<GestanteRow> listViewPacientes = new ListView<>(listaFiltrada);
    private final Label lblContagemSidebar = new Label("0 pacientes");

    // Area direita
    private final StackPane containerDireito = new StackPane();
    private final VBox editorCard = new VBox();
    private final VBox vazioDireito = criarEstadoVazioDireito();

    // Header fixo da paciente selecionada
    private final Label lblPacienteNome = new Label("—");
    private final Label lblPacienteMeta = new Label("CPF/CNS: — | Microárea: — | Telefone: —");
    private final Label lblPacienteCiclo = new Label("DPP: — | IG: — | Risco: —");
    private final Label lblOrigemBadge = new Label("CSV");
    private final Label lblClassificacaoBadge = new Label("—");
    private final Label lblPontuacao = new Label("Score: 0/0");
    private final Label lblPct = new Label("0,0%");
    private final ProgressBar barraProgresso = new ProgressBar(0);

    // Abas internas do formulario
    private final Button tabGestao = new Button("Gestão");
    private final Button tabConsultas = new Button("Consultas (1ª a 7ª)");
    private final Button tabVisitas = new Button("Visitas Domiciliares");
    private final Button tabExtras = new Button("Outros / Extra");
    private final StackPane conteudoAba = new StackPane();

    private final Node painelGestao;
    private final Node painelConsultas;
    private final Node painelVisitas;
    private final VBox containerCamposExtras = new VBox(12);
    private final Node painelExtras;
    private final Label lblRastreabilidade = new Label("—");
    private final Label lblComparativoAuto = new Label("—");
    private final Button btnLimparManual = new Button("Limpar complemento manual");

    // Campos de formulario
    private final TextField txtAcs = criarCampo("Nome do ACS responsável");
    private final ComboBox<String> cmbStatusManual = new ComboBox<>();
    private final TextField txtPendencias = criarCampo("Descreva pendências ou deixe em branco");
    private final List<ConsultaFields> camposConsultas = new ArrayList<>();
    private final TextField txtVisita1 = criarCampo("DD/MM/AAAA");
    private final TextField txtVisita2 = criarCampo("DD/MM/AAAA");
    private final TextField txtVisita3 = criarCampo("DD/MM/AAAA");

    private final List<CampoExtra> definicaoExtras = new ArrayList<>();
    private final Map<String, TextField> inputsExtras = new LinkedHashMap<>();

    // Rodape do editor
    private final Button btnAnterior = new Button("Anterior");
    private final Button btnProxima = new Button("Próxima");
    private final Button btnDescartar = new Button("Descartar");
    private final Button btnSalvar = new Button("Salvar alterações");
    private final Label lblStatusSave = new Label("Sem alterações pendentes");
    private final Label lblPosicao = new Label("0 de 0");
    private final Label lblVersao = new Label("Versão 2.4");

    // Estado
    private GestanteRow pacienteAtual;
    private boolean apenasPendentes = false;
    private boolean apenasManuais = false;
    private boolean carregandoFormulario = false;
    private boolean dirty = false;

    // Callbacks e modo de salvamento
    private Runnable onVoltarInicio = () -> {};
    private Runnable onVoltarLista = () -> {};
    private Runnable onConcluir = () -> {};
    private Consumer<GestanteRow> onSalvarPaciente = row -> {};
    private Function<GestanteRow, Map<String, String>> onCarregarExtras = row -> Collections.emptyMap();
    private BiConsumer<GestanteRow, Map<String, String>> onSalvarExtras = (row, valores) -> {};
    private Label lblPacienteBreadcrumb = new Label("");
    private boolean salvarImediato = false;

    public PreenchimentoManualView() {
        painelGestao = construirPainelGestao();
        painelConsultas = construirPainelConsultas();
        painelVisitas = construirPainelVisitas();
        painelExtras = construirPainelExtras();

        setTop(criarTopbar());
        setCenter(criarConteudoPrincipal());
        setBottom(criarRodapeJanela());

        configurarListeners();
        ativarAba(tabGestao, painelGestao);
        atualizarEstadoVisibilidadeDireito();
    }

    public void setOnVoltarInicio(Runnable handler) {
        this.onVoltarInicio = handler != null ? handler : () -> {};
    }

    public void setOnVoltarLista(Runnable handler) {
        this.onVoltarLista = handler != null ? handler : () -> {};
    }

    public void setOnConcluir(Runnable handler) {
        this.onConcluir = handler != null ? handler : () -> {};
    }

    /** Quando ativo, "Salvar alterações" grava imediatamente o paciente selecionado no banco. */
    public void setModoSalvamentoBanco(boolean imediato) {
        this.salvarImediato = imediato;
        atualizarIndicadorSave();
    }

    public void setOnSalvarPaciente(Consumer<GestanteRow> handler) {
        this.onSalvarPaciente = handler != null ? handler : row -> {};
    }

    public void setOnCarregarExtras(Function<GestanteRow, Map<String, String>> handler) {
        this.onCarregarExtras = handler != null ? handler : row -> Collections.emptyMap();
    }

    public void setOnSalvarExtras(BiConsumer<GestanteRow, Map<String, String>> handler) {
        this.onSalvarExtras = handler != null ? handler : (row, valores) -> {};
    }

    public void setVersao(String versao) {
        lblVersao.setText(versao);
    }

    /**
     * Registra campos adicionais (ex.: Odontologia / Data realizada do bloco "Manual - O...").
     */
    public void configurarCamposExtras(String tituloAba, List<CampoExtra> campos) {
        tabExtras.setText(safeOrDefault(tituloAba, "Outros / Extra"));
        definicaoExtras.clear();
        inputsExtras.clear();
        containerCamposExtras.getChildren().clear();

        if (campos == null || campos.isEmpty()) {
            Label aviso = new Label("Nenhum campo adicional registrado para esta condição.");
            aviso.getStyleClass().add("page-subtitle");
            containerCamposExtras.getChildren().add(aviso);
            return;
        }

        definicaoExtras.addAll(campos);
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(12);
        aplicarColunasPercentuais(grid, 50, 50);

        for (int i = 0; i < campos.size(); i++) {
            CampoExtra extra = campos.get(i);
            TextField tf = criarCampo(extra.placeholder());
            registrarDirtyListener(tf);
            inputsExtras.put(extra.chave(), tf);

            VBox bloco = criarBlocoCampo(extra.rotulo(), tf);
            grid.add(bloco, i % 2, i / 2);
        }
        containerCamposExtras.getChildren().add(grid);

        if (pacienteAtual != null) {
            carregarFormulario(pacienteAtual);
        }
    }

    public void setDados(List<GestanteRow> pacientes, GestanteRow selecionarInicial) {
        salvarSeDirty(false);
        txtBuscaPaciente.clear();
        apenasPendentes = false;
        apenasManuais = false;
        atualizarEstiloChips();

        List<GestanteRow> registros = pacientes != null ? pacientes : Collections.emptyList();
        listaBase.setAll(registros);
        reaplicarFiltro(selecionarInicial);
    }

    public void salvarPendente() {
        salvarSeDirty(false);
    }

    /** Atualiza cabeçalho, badges, filtros e rastreabilidade após recálculo externo (override manual). */
    public void atualizarPaciente() {
        if (pacienteAtual == null) return;
        GestanteRow alvo = pacienteAtual;
        reaplicarFiltro(alvo);
        if (pacienteAtual != null) carregarFormulario(pacienteAtual);
    }

    private HBox criarTopbar() {
        StackPane logo = new StackPane(criarIconePreenchido(
                "M7 2 H9 V7 H14 V9 H9 V14 H7 V9 H2 V7 H7 Z", "#FFFFFF"));
        logo.getStyleClass().add("logo-box");

        Button btnMarca = new Button("Gestão-APS");
        btnMarca.getStyleClass().add("brand-link");
        btnMarca.setOnAction(e -> {
            salvarSeDirty(false);
            onVoltarInicio.run();
        });

        Node seta1 = criarIconeContorno("M6 3 L11 8 L6 13", "#94A3B8", 1.6);

        Button btnVoltarVisao = new Button("Gestação e Puerpério");
        btnVoltarVisao.getStyleClass().add("brand-link");
        btnVoltarVisao.setOnAction(e -> {
            salvarSeDirty(false);
            onConcluir.run();
        });

        Node seta2 = criarIconeContorno("M6 3 L11 8 L6 13", "#94A3B8", 1.6);

        Label atual = new Label("Preenchimento Manual");
        atual.getStyleClass().add("breadcrumb-atual");
        lblPacienteBreadcrumb.getStyleClass().add("breadcrumb-atual");
        Node seta3 = criarIconeContorno("M6 3 L11 8 L6 13", "#94A3B8", 1.6);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox pillOffline = new HBox(6, new Circle(3.5, Color.web("#64748B")), new Label("Modo Offline"));
        pillOffline.setAlignment(Pos.CENTER);
        pillOffline.getStyleClass().add("pill-status");

        Button btnVoltarLista = new Button("Voltar para a lista");
        btnVoltarLista.getStyleClass().add("btn-secondary");
        btnVoltarLista.setMinWidth(Region.USE_PREF_SIZE);
        btnVoltarLista.setGraphic(criarIconeContorno("M10 4 L6 8 L10 12", "#475569", 1.6));
        btnVoltarLista.setGraphicTextGap(6);
        btnVoltarLista.setOnAction(e -> {
            salvarPendente();
            onVoltarLista.run();
        });

        Button btnConcluir = new Button("Concluir e voltar");
        btnConcluir.getStyleClass().add("btn-primary");
        btnConcluir.setMinWidth(Region.USE_PREF_SIZE);
        btnConcluir.setGraphic(criarIconeContorno("M3 8.5 L6.5 12 L13 4.5", "#FFFFFF", 1.7));
        btnConcluir.setGraphicTextGap(8);
        btnConcluir.setOnAction(e -> {
            salvarPendente();
            onConcluir.run();
        });

        HBox bar = new HBox(10, logo, btnMarca, seta1, btnVoltarVisao, seta2, atual,
                seta3, lblPacienteBreadcrumb, spacer, pillOffline, btnVoltarLista, btnConcluir);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("topbar");
        return bar;
    }

    private HBox criarConteudoPrincipal() {
        VBox sidebar = criarSidebarPacientes();
        sidebar.setMinWidth(270);
        sidebar.setPrefWidth(300);
        sidebar.setMaxWidth(330);

        montarEditorCard();
        containerDireito.getChildren().setAll(editorCard, vazioDireito);
        HBox.setHgrow(containerDireito, Priority.ALWAYS);

        HBox split = new HBox(16, sidebar, containerDireito);
        split.setPadding(new Insets(18, 24, 18, 24));
        split.setFillHeight(true);
        return split;
    }

    private VBox criarSidebarPacientes() {
        Label titulo = new Label("Gestantes");
        titulo.getStyleClass().add("section-title");

        txtBuscaPaciente.setPromptText("Buscar nome, CPF ou microárea...");
        txtBuscaPaciente.getStyleClass().add("search-input");
        HBox.setHgrow(txtBuscaPaciente, Priority.ALWAYS);

        HBox searchBox = new HBox(6,
                criarIconeContorno("M6.5 2 A4.5 4.5 0 1 0 6.5 11 A4.5 4.5 0 1 0 6.5 2 M10 10 L14 14",
                        "#64748B", 1.5),
                txtBuscaPaciente);
        searchBox.getStyleClass().add("search-box");

        chipTodas.getStyleClass().addAll("btn-chip", "btn-chip-ativo");
        chipTodas.setMinWidth(Region.USE_PREF_SIZE);
        chipTodas.setOnAction(e -> {
            apenasPendentes = false;
            apenasManuais = false;
            atualizarEstiloChips();
            reaplicarFiltro(pacienteAtual);
        });

        chipPendentes.getStyleClass().add("btn-chip");
        chipPendentes.setMinWidth(Region.USE_PREF_SIZE);
        chipPendentes.setOnAction(e -> {
            apenasPendentes = true;
            apenasManuais = false;
            atualizarEstiloChips();
            reaplicarFiltro(pacienteAtual);
        });

        chipManuais.getStyleClass().add("btn-chip");
        chipManuais.setMinWidth(Region.USE_PREF_SIZE);
        chipManuais.setOnAction(e -> {
            apenasPendentes = false;
            apenasManuais = true;
            atualizarEstiloChips();
            reaplicarFiltro(pacienteAtual);
        });

        HBox chips = new HBox(6, chipTodas, chipPendentes, chipManuais);
        chips.setAlignment(Pos.CENTER_LEFT);

        VBox header = new VBox(10, titulo, searchBox, chips);
        header.getStyleClass().add("manual-sidebar-header");

        listViewPacientes.getStyleClass().add("patient-list");
        listViewPacientes.setPlaceholder(criarPlaceholderLista());
        listViewPacientes.setCellFactory(lv -> new ListCell<>() {
            private final Label lblNome = new Label();
            private final Label lblMeta = new Label();
            private final Label lblBadge = new Label();
            private final Label lblOrigem = new Label();
            private final Label lblItemPct = new Label();
            private final HBox linhaRodape = new HBox(6);
            private final Region spacer = new Region();
            private final VBox card = new VBox(4);

            {
                lblNome.getStyleClass().add("patient-item-nome");
                lblNome.setMaxWidth(Double.MAX_VALUE);
                lblMeta.getStyleClass().add("patient-item-meta");
                lblOrigem.getStyleClass().add("badge");
                lblItemPct.getStyleClass().add("patient-item-meta");
                HBox.setHgrow(spacer, Priority.ALWAYS);
                linhaRodape.setAlignment(Pos.CENTER_LEFT);
                linhaRodape.getChildren().addAll(lblBadge, lblOrigem, spacer, lblItemPct);
                card.getStyleClass().add("patient-card-item");
                card.getChildren().addAll(lblNome, lblMeta, linhaRodape);
                setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
            }

            @Override
            protected void updateItem(GestanteRow item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                lblNome.setText(safeOrDefault(item.getNome(), "Sem nome"));
                lblMeta.setText("Microárea: " + safeOrDefault(item.getMicroarea(), "—")
                        + "  •  " + safeOrDefault(item.getCpfCns(), "—"));

                boolean temPendencia = !safe(item.getPendenciasEfetivas()).isBlank();
                if (temPendencia) {
                    lblBadge.setText("Pendente");
                    lblBadge.getStyleClass().setAll("badge", "badge-alerta");
                } else {
                    String clf = safeOrDefault(item.getClassificacao(), "Sem status");
                    lblBadge.setText(clf);
                    lblBadge.getStyleClass().setAll("badge", classeBadge(clf));
                }

                String origem = safeOrDefault(item.getOrigemDados(), "CSV");
                lblOrigem.setText(origem);
                lblOrigem.getStyleClass().setAll("badge", classeOrigemBadge(origem));

                String pct = safeOrDefault(item.getPercentual(), "0,0%");
                lblItemPct.setText(pct.endsWith("%") ? pct : pct + "%");
                setGraphic(card);
            }
        });
        VBox.setVgrow(listViewPacientes, Priority.ALWAYS);

        lblContagemSidebar.getStyleClass().add("kpi-label");
        HBox footer = new HBox(lblContagemSidebar);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.getStyleClass().add("manual-sidebar-footer");

        VBox sidebar = new VBox(header, listViewPacientes, footer);
        sidebar.getStyleClass().add("manual-sidebar");
        return sidebar;
    }

    private void montarEditorCard() {
        // Header fixo identificando a gestante
        lblPacienteNome.getStyleClass().add("patient-context-nome");
        lblPacienteMeta.getStyleClass().add("page-subtitle");
        lblPacienteCiclo.getStyleClass().add("kpi-label");
        VBox infoEsquerda = new VBox(4, lblPacienteNome, lblPacienteMeta, lblPacienteCiclo);
        HBox.setHgrow(infoEsquerda, Priority.ALWAYS);

        lblPct.getStyleClass().add("kpi-value");
        barraProgresso.getStyleClass().add("mini-progress");
        barraProgresso.setPrefWidth(130);

        lblOrigemBadge.getStyleClass().add("badge");
        lblPontuacao.getStyleClass().add("kpi-label");

        HBox badgesDireita = new HBox(6, lblOrigemBadge, lblClassificacaoBadge, lblPontuacao, lblPct);
        badgesDireita.setAlignment(Pos.CENTER_RIGHT);
        VBox infoDireita = new VBox(6, badgesDireita, barraProgresso);
        infoDireita.setAlignment(Pos.CENTER_RIGHT);

        HBox contextHeader = new HBox(16, infoEsquerda, infoDireita);
        contextHeader.setAlignment(Pos.CENTER_LEFT);
        contextHeader.getStyleClass().add("patient-context-header");

        // Abas internas
        configurarBotaoAba(tabGestao, painelGestao);
        configurarBotaoAba(tabConsultas, painelConsultas);
        configurarBotaoAba(tabVisitas, painelVisitas);
        configurarBotaoAba(tabExtras, painelExtras);

        HBox tabsBar = new HBox(8, tabGestao, tabConsultas, tabVisitas, tabExtras);
        tabsBar.setAlignment(Pos.CENTER_LEFT);
        tabsBar.getStyleClass().add("tabs-bar");

        // Area rolavel do formulario
        ScrollPane scroll = new ScrollPane(conteudoAba);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("form-scroll");
        scroll.setPadding(new Insets(16, 20, 16, 20));
        VBox.setVgrow(scroll, Priority.ALWAYS);

        // Rodape fixo com navegacao e salvamento
        btnAnterior.getStyleClass().add("btn-secondary");
        btnAnterior.setMinWidth(Region.USE_PREF_SIZE);
        btnAnterior.setGraphic(criarIconeContorno("M10 4 L6 8 L10 12", "#475569", 1.6));
        btnAnterior.setGraphicTextGap(6);
        btnAnterior.setOnAction(e -> navegar(-1));

        lblPosicao.getStyleClass().add("kpi-label");

        btnProxima.getStyleClass().add("btn-secondary");
        btnProxima.setMinWidth(Region.USE_PREF_SIZE);
        btnProxima.setGraphic(criarIconeContorno("M6 4 L10 8 L6 12", "#475569", 1.6));
        btnProxima.setContentDisplay(javafx.scene.control.ContentDisplay.RIGHT);
        btnProxima.setGraphicTextGap(6);
        btnProxima.setOnAction(e -> navegar(1));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        btnDescartar.getStyleClass().add("btn-ghost");
        btnDescartar.setMinWidth(Region.USE_PREF_SIZE);
        btnDescartar.setOnAction(e -> {
            if (pacienteAtual != null) {
                carregarFormulario(pacienteAtual);
            }
        });

        btnSalvar.getStyleClass().add("btn-primary");
        btnSalvar.setMinWidth(Region.USE_PREF_SIZE);
        btnSalvar.setOnAction(e -> salvarSeDirty(salvarImediato));

        HBox footerEditor = new HBox(10,
                btnAnterior, lblPosicao, btnProxima, spacer, lblStatusSave, btnDescartar, btnSalvar);
        footerEditor.setAlignment(Pos.CENTER_LEFT);
        footerEditor.getStyleClass().add("manual-editor-footer");

        editorCard.getChildren().setAll(contextHeader, tabsBar, scroll, footerEditor);
        editorCard.getStyleClass().add("manual-editor-card");
    }

    private Node construirPainelGestao() {
        Label titulo = new Label("Manual - Gestão");
        titulo.getStyleClass().add("section-title");
        Label desc = new Label("Responsável pelo acompanhamento e situação atual da paciente.");
        desc.getStyleClass().add("page-subtitle");

        cmbStatusManual.setEditable(true);
        cmbStatusManual.setMaxWidth(Double.MAX_VALUE);
        cmbStatusManual.getItems().setAll("", "1 - Gestante", "2 - Puerpério", "3 - Aborto");
        cmbStatusManual.getStyleClass().add("form-combo");
        cmbStatusManual.setPromptText("Selecione ou digite (1-Gest / 2-Puerp / 3-Aborto)");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(14);
        aplicarColunasPercentuais(grid, 55, 45);
        grid.add(criarBlocoCampo("ACS responsável", txtAcs), 0, 0);
        grid.add(criarBlocoCampo("Status (1-Gest / 2-Puerp / 3-Aborto)", cmbStatusManual), 1, 0);

        VBox pendenciasBox = criarBlocoCampo("Pendências observadas", txtPendencias);

        VBox card = new VBox(14, new VBox(2, titulo, desc), grid, pendenciasBox);
        card.getStyleClass().add("form-section-card");
        card.setPadding(new Insets(16));
        return envolverEmPadding(card);
    }

    private Node construirPainelConsultas() {
        Label titulo = new Label("Consultas Pré-Natal (1ª a 7ª)");
        titulo.getStyleClass().add("section-title");
        Label desc = new Label("Preencha os dados das consultas sem precisar rolar horizontalmente.");
        desc.getStyleClass().add("page-subtitle");

        VBox lista = new VBox(10, new VBox(2, titulo, desc));
        for (int i = 0; i < 7; i++) {
            ConsultaFields cf = new ConsultaFields();
            camposConsultas.add(cf);

            Label lblNum = new Label((i + 1) + "ª consulta");
            lblNum.getStyleClass().add("consulta-row-title");

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(8);
            aplicarColunasPercentuais(grid, 18, 14, 14, 14, 40);
            grid.add(criarBlocoCampo("Data", cf.txtData), 0, 0);
            grid.add(criarBlocoCampo("PA", cf.txtPa), 1, 0);
            grid.add(criarBlocoCampo("Peso", cf.txtPeso), 2, 0);
            grid.add(criarBlocoCampo("Altura", cf.txtAltura), 3, 0);
            grid.add(criarBlocoCampo("Profissional", cf.txtProfissional), 4, 0);

            VBox rowCard = new VBox(8, lblNum, grid);
            rowCard.getStyleClass().add("consulta-row-card");
            lista.getChildren().add(rowCard);
        }
        return envolverEmPadding(lista);
    }

    private Node construirPainelVisitas() {
        Label titulo = new Label("Visitas Domiciliares");
        titulo.getStyleClass().add("section-title");
        Label desc = new Label("Registre as datas das visitas domiciliares realizadas pela equipe/ACS.");
        desc.getStyleClass().add("page-subtitle");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(14);
        aplicarColunasPercentuais(grid, 33.3, 33.3, 33.4);
        grid.add(criarBlocoCampo("1ª visita", txtVisita1), 0, 0);
        grid.add(criarBlocoCampo("2ª visita", txtVisita2), 1, 0);
        grid.add(criarBlocoCampo("3ª visita", txtVisita3), 2, 0);

        VBox card = new VBox(14, new VBox(2, titulo, desc), grid);
        card.getStyleClass().add("form-section-card");
        card.setPadding(new Insets(16));
        return envolverEmPadding(card);
    }

    private Node construirPainelExtras() {
        Label titulo = new Label("Complemento manual (entra no cálculo)");
        titulo.getStyleClass().add("section-title");
        Label desc = new Label("Use quando o e-SUS/CSV não trouxe evidência (limitação de registro). O valor manual prevalece sobre o automático, é salvo no banco local e recalcula o score. Deixe em branco para manter o valor automático.");
        desc.getStyleClass().add("page-subtitle");
        desc.setWrapText(true);

        Label avisoOrigem = new Label("Origem/auditoria: ao salvar, a origem efetiva fica registrada (MANUAL/CSV/SEM EVIDÊNCIA) e o recálculo é auditado localmente (LGPD).");
        avisoOrigem.getStyleClass().add("page-subtitle");
        avisoOrigem.setWrapText(true);

        Label tituloRastreio = new Label("Rastreabilidade (origem efetiva e valor automático do CSV)");
        tituloRastreio.getStyleClass().add("consulta-row-title");
        lblRastreabilidade.getStyleClass().add("page-subtitle");
        lblRastreabilidade.setWrapText(true);
        lblComparativoAuto.getStyleClass().add("kpi-label");
        lblComparativoAuto.setWrapText(true);
        btnLimparManual.getStyleClass().add("btn-ghost");
        btnLimparManual.setMinWidth(Region.USE_PREF_SIZE);
        btnLimparManual.setOnAction(e -> {
            if (pacienteAtual == null) return;
            pacienteAtual.limparOverridesManuais();
            inputsExtras.forEach((chave, tf) -> { if (!"odontoData".equals(chave)) tf.clear(); });
            salvarSeDirty(true);
        });

        VBox cardRastreabilidade = new VBox(8, tituloRastreio, lblRastreabilidade, lblComparativoAuto, btnLimparManual);
        cardRastreabilidade.getStyleClass().add("consulta-row-card");
        cardRastreabilidade.setPadding(new Insets(12));

        Label placeholder = new Label(
                "Conecte os campos extras do modelo atual via configurarCamposExtras(...).");
        placeholder.getStyleClass().add("page-subtitle");
        containerCamposExtras.getChildren().setAll(placeholder);

        VBox card = new VBox(10, new VBox(2, titulo, desc), avisoOrigem, cardRastreabilidade, containerCamposExtras);
        card.getStyleClass().add("form-section-card");
        card.setPadding(new Insets(16));
        return envolverEmPadding(card);
    }

    private void configurarListeners() {
        txtBuscaPaciente.textProperty().addListener((obs, oldV, newV) -> reaplicarFiltro(pacienteAtual));

        listViewPacientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nova) -> {
            if (anterior != null && anterior != nova) {
                salvarSeDirty(false);
            }
            pacienteAtual = nova;
            if (nova != null) {
                carregarFormulario(nova);
            }
            atualizarEstadoVisibilidadeDireito();
            atualizarControlesNavegacao();
        });

        registrarDirtyListener(txtAcs);
        registrarDirtyListener(txtPendencias);
        registrarDirtyListener(txtVisita1);
        registrarDirtyListener(txtVisita2);
        registrarDirtyListener(txtVisita3);
        cmbStatusManual.getEditor().textProperty().addListener((obs, o, n) -> marcarDirty());
        cmbStatusManual.valueProperty().addListener((obs, o, n) -> marcarDirty());

        for (ConsultaFields cf : camposConsultas) {
            registrarDirtyListener(cf.txtData);
            registrarDirtyListener(cf.txtPa);
            registrarDirtyListener(cf.txtPeso);
            registrarDirtyListener(cf.txtAltura);
            registrarDirtyListener(cf.txtProfissional);
        }
    }

    private void registrarDirtyListener(TextField tf) {
        tf.textProperty().addListener((obs, oldV, newV) -> marcarDirty());
    }

    private void marcarDirty() {
        if (carregandoFormulario || pacienteAtual == null) {
            return;
        }
        dirty = true;
        atualizarIndicadorSave();
    }

    private void salvarSeDirty(boolean forcar) {
        if (pacienteAtual == null || (!dirty && !forcar)) {
            return;
        }
        pacienteAtual.setAcsResponsavel(txtAcs.getText().trim());
        String statusDigitado = cmbStatusManual.getEditor().getText();
        pacienteAtual.setStatusManual(statusDigitado != null ? statusDigitado.trim() : "");
        pacienteAtual.setPendencias(txtPendencias.getText().trim());

        for (int i = 0; i < 7; i++) {
            ConsultaFields cf = camposConsultas.get(i);
            pacienteAtual.setConsulta(i, new ConsultaManual(
                    cf.txtData.getText().trim(),
                    cf.txtPa.getText().trim(),
                    cf.txtPeso.getText().trim(),
                    cf.txtAltura.getText().trim(),
                    cf.txtProfissional.getText().trim()
            ));
        }

        pacienteAtual.setVisita1(txtVisita1.getText().trim());
        pacienteAtual.setVisita2(txtVisita2.getText().trim());
        pacienteAtual.setVisita3(txtVisita3.getText().trim());

        if (!inputsExtras.isEmpty()) {
            Map<String, String> valoresExtras = new LinkedHashMap<>();
            inputsExtras.forEach((chave, tf) -> valoresExtras.put(chave, tf.getText().trim()));
            onSalvarExtras.accept(pacienteAtual, valoresExtras);
        }

        dirty = false;
        onSalvarPaciente.accept(pacienteAtual);
        atualizarIndicadorSave();
        listViewPacientes.refresh();
    }

    private void carregarFormulario(GestanteRow row) {
        carregandoFormulario = true;
        try {
            lblPacienteNome.setText(safeOrDefault(row.getNome(), "Sem nome"));
            lblPacienteBreadcrumb.setText("› " + safeOrDefault(row.getNome(), "Sem nome"));
            lblPacienteMeta.setText("CPF/CNS: " + safeOrDefault(row.getCpfCns(), "—")
                    + "  |  Microárea: " + safeOrDefault(row.getMicroarea(), "—")
                    + "  |  Telefone: " + safeOrDefault(row.getTelefone(), "—"));
            lblPacienteCiclo.setText("DPP: " + safeOrDefault(row.getDpp(), "—")
                    + "  |  IG (sem.): " + safeOrDefault(row.getIgSemanas(), "—")
                    + "  |  Risco: " + safeOrDefault(row.getRisco(), "0"));

            String clf = safeOrDefault(row.getClassificacao(), "Sem status");
            lblClassificacaoBadge.setText(clf);
            lblClassificacaoBadge.getStyleClass().setAll("badge", classeBadge(clf));

            String origem = safeOrDefault(row.getOrigemDados(), "CSV");
            lblOrigemBadge.setText(origem);
            lblOrigemBadge.getStyleClass().setAll("badge", classeOrigemBadge(origem));
            lblPontuacao.setText("Score: " + safeOrDefault(row.origem().getPontuacaoExibida(), "0/0"));
            lblRastreabilidade.setText(safeOrDefault(row.getRastreabilidade(),
                    "Sem registro de origem efetiva (importação automática do CSV)."));
            lblComparativoAuto.setText(safeOrDefault(row.getComparativoAutomatico(),
                    "Nenhum campo complementado manualmente."));
            btnLimparManual.setDisable(!row.temOverrideManual());

            String pctTexto = safeOrDefault(row.getPercentual(), "0,0%");
            lblPct.setText(pctTexto.endsWith("%") ? pctTexto : pctTexto + "%");
            barraProgresso.setProgress(parsePercentual(pctTexto));

            txtAcs.setText(safe(row.getAcsResponsavel()));
            String statusSalvo = safe(row.getStatusManual());
            cmbStatusManual.setValue(statusSalvo);
            cmbStatusManual.getEditor().setText(statusSalvo);
            txtPendencias.setText(safe(row.getPendencias()));

            for (int i = 0; i < 7; i++) {
                ConsultaManual c = row.getConsulta(i);
                ConsultaFields cf = camposConsultas.get(i);
                cf.txtData.setText(safe(c.data()));
                cf.txtPa.setText(safe(c.pa()));
                cf.txtPeso.setText(safe(c.peso()));
                cf.txtAltura.setText(safe(c.altura()));
                cf.txtProfissional.setText(safe(c.profissional()));
            }

            txtVisita1.setText(safe(row.getVisita1()));
            txtVisita2.setText(safe(row.getVisita2()));
            txtVisita3.setText(safe(row.getVisita3()));

            if (!inputsExtras.isEmpty()) {
                Map<String, String> extras = onCarregarExtras.apply(row);
                inputsExtras.forEach((chave, tf) ->
                        tf.setText(extras != null ? safe(extras.get(chave)) : ""));
            }

            dirty = false;
            atualizarIndicadorSave();
            atualizarControlesNavegacao();
        } finally {
            carregandoFormulario = false;
        }
    }

    private void reaplicarFiltro(GestanteRow manterSelecionada) {
        String termo = safe(txtBuscaPaciente.getText()).trim().toLowerCase(Locale.ROOT);
        listaFiltrada.setPredicate(row -> {
            boolean matchBusca = termo.isEmpty()
                    || safe(row.getNome()).toLowerCase(Locale.ROOT).contains(termo)
                    || safe(row.getCpfCns()).toLowerCase(Locale.ROOT).contains(termo)
                    || safe(row.getMicroarea()).toLowerCase(Locale.ROOT).contains(termo);
            boolean matchPendencia = !apenasPendentes || !safe(row.getPendenciasEfetivas()).isBlank();
            boolean matchManual = !apenasManuais || row.temOverrideManual();
            return matchBusca && matchPendencia && matchManual;
        });

        int total = listaFiltrada.size();
        lblContagemSidebar.setText(total + (total == 1 ? " paciente" : " pacientes"));

        if (total == 0) {
            listViewPacientes.getSelectionModel().clearSelection();
            pacienteAtual = null;
        } else if (manterSelecionada != null && listaFiltrada.contains(manterSelecionada)) {
            listViewPacientes.getSelectionModel().select(manterSelecionada);
        } else {
            listViewPacientes.getSelectionModel().selectFirst();
        }
        atualizarEstadoVisibilidadeDireito();
        atualizarControlesNavegacao();
    }

    private void navegar(int delta) {
        if (listaFiltrada.isEmpty()) {
            return;
        }
        salvarSeDirty(false);
        int idxAtual = listViewPacientes.getSelectionModel().getSelectedIndex();
        int novoIdx = idxAtual + delta;
        if (novoIdx >= 0 && novoIdx < listaFiltrada.size()) {
            listViewPacientes.getSelectionModel().select(novoIdx);
            listViewPacientes.scrollTo(novoIdx);
        }
    }

    private void atualizarControlesNavegacao() {
        int total = listaFiltrada.size();
        int idx = listViewPacientes.getSelectionModel().getSelectedIndex();
        if (total == 0 || idx < 0) {
            lblPosicao.setText("0 de 0");
            btnAnterior.setDisable(true);
            btnProxima.setDisable(true);
        } else {
            lblPosicao.setText((idx + 1) + " de " + total);
            btnAnterior.setDisable(idx <= 0);
            btnProxima.setDisable(idx >= total - 1);
        }
    }

    private void atualizarIndicadorSave() {
        String textoSalvo = salvarImediato ? "Salvo no banco" : "Salvo localmente";
        if (dirty) {
            lblStatusSave.setText("Alterações não salvas");
            lblStatusSave.getStyleClass().setAll("save-status-dirty");
            btnDescartar.setDisable(false);
            btnSalvar.setDisable(false);
        } else {
            lblStatusSave.setText(textoSalvo);
            lblStatusSave.getStyleClass().setAll("save-status-salvo");
            btnDescartar.setDisable(true);
            btnSalvar.setDisable(!salvarImediato || pacienteAtual == null);
        }
    }

    private void atualizarEstadoVisibilidadeDireito() {
        boolean temPaciente = pacienteAtual != null;
        if (!temPaciente) {
            lblPacienteBreadcrumb.setText("");
        }
        editorCard.setVisible(temPaciente);
        editorCard.setManaged(temPaciente);
        vazioDireito.setVisible(!temPaciente);
        vazioDireito.setManaged(!temPaciente);
    }

    private void atualizarEstiloChips() {
        chipTodas.getStyleClass().setAll("btn-chip");
        chipPendentes.getStyleClass().setAll("btn-chip");
        chipManuais.getStyleClass().setAll("btn-chip");
        Button ativo = apenasManuais ? chipManuais : (apenasPendentes ? chipPendentes : chipTodas);
        ativo.getStyleClass().add("btn-chip-ativo");
    }

    private void configurarBotaoAba(Button botao, Node painel) {
        botao.getStyleClass().add("btn-tab");
        botao.setMinWidth(Region.USE_PREF_SIZE);
        botao.setOnAction(e -> ativarAba(botao, painel));
    }

    private void ativarAba(Button ativa, Node painel) {
        for (Button b : List.of(tabGestao, tabConsultas, tabVisitas, tabExtras)) {
            b.getStyleClass().remove("btn-tab-ativa");
        }
        ativa.getStyleClass().add("btn-tab-ativa");
        conteudoAba.getChildren().setAll(painel);
    }

    private HBox criarRodapeJanela() {
        Circle ponto = new Circle(4, Color.web("#16A34A"));
        Label status = new Label("Sistema local pronto");
        status.getStyleClass().add("footer-text");
        HBox statusBox = new HBox(8, ponto, status);
        statusBox.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblVersao.getStyleClass().add("footer-text");
        HBox footer = new HBox(12, statusBox, spacer, lblVersao);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.getStyleClass().add("footer-bar");
        return footer;
    }

    private static VBox criarEstadoVazioDireito() {
        Label titulo = new Label("Nenhuma gestante selecionada");
        titulo.getStyleClass().add("empty-title");
        Label sub = new Label("Selecione uma paciente na lista ao lado ou ajuste o filtro de busca.");
        sub.getStyleClass().add("empty-subtitle");
        VBox box = new VBox(8, titulo, sub);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("manual-editor-card");
        return box;
    }

    private static Label criarPlaceholderLista() {
        Label lbl = new Label("Nenhuma paciente encontrada.");
        lbl.getStyleClass().add("page-subtitle");
        return lbl;
    }

    private static VBox criarBlocoCampo(String rotulo, Node controle) {
        Label lbl = new Label(rotulo);
        lbl.getStyleClass().add("form-label");
        VBox box = new VBox(5, lbl, controle);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private static TextField criarCampo(String placeholder) {
        TextField tf = new TextField();
        tf.setPromptText(placeholder);
        tf.getStyleClass().add("form-input");
        tf.setMaxWidth(Double.MAX_VALUE);
        return tf;
    }

    private static Node envolverEmPadding(Node node) {
        VBox wrap = new VBox(node);
        wrap.setPadding(new Insets(2, 2, 8, 2));
        return wrap;
    }

    private static void aplicarColunasPercentuais(GridPane grid, double... percentuais) {
        for (double p : percentuais) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(p);
            cc.setHgrow(Priority.ALWAYS);
            cc.setFillWidth(true);
            grid.getColumnConstraints().add(cc);
        }
    }

    private static String classeBadge(String valor) {
        String normalizado = safe(valor).trim().toUpperCase(Locale.ROOT);
        return switch (normalizado) {
            case "SIM", "OTIMO", "ÓTIMO", "BOM" -> "badge-sucesso";
            case "NAO", "NÃO" -> "badge-erro";
            case "SUFICIENTE" -> "badge-alerta";
            case "REGULAR" -> "badge-info";
            case "NÃO AVALIADO", "NAO AVALIADO" -> "badge-neutro";
            default -> "badge-neutro";
        };
    }

    private static String classeOrigemBadge(String valor) {
        String v = safe(valor).toUpperCase(Locale.ROOT);
        if (v.contains("MANUAL")) return "badge-alerta";
        if (v.contains("SEM EVID")) return "badge-info";
        return "badge-neutro";
    }

    private static double parsePercentual(String v) {
        try {
            String limpo = safe(v).replace("%", "").replace(",", ".").trim();
            if (limpo.isEmpty()) {
                return 0.0;
            }
            double val = Double.parseDouble(limpo);
            return Math.max(0.0, Math.min(1.0, val > 1.0 ? val / 100.0 : val));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private static String safe(String v) {
        return v == null ? "" : v;
    }

    private static String safeOrDefault(String v, String fallback) {
        return (v == null || v.isBlank()) ? fallback : v;
    }

    private static Node criarIconePreenchido(String pathData, String corHex) {
        SVGPath path = new SVGPath();
        path.setContent(pathData);
        path.setFill(Color.web(corHex));
        return envolverIcone(path);
    }

    private static Node criarIconeContorno(String pathData, String corHex, double larguraTraco) {
        SVGPath path = new SVGPath();
        path.setContent(pathData);
        path.setFill(Color.TRANSPARENT);
        path.setStroke(Color.web(corHex));
        path.setStrokeWidth(larguraTraco);
        path.setStrokeLineCap(StrokeLineCap.ROUND);
        path.setStrokeLineJoin(StrokeLineJoin.ROUND);
        return envolverIcone(path);
    }

    private static StackPane envolverIcone(SVGPath path) {
        StackPane box = new StackPane(path);
        box.setMinSize(16, 16);
        box.setPrefSize(16, 16);
        box.setMaxSize(16, 16);
        box.setMouseTransparent(true);
        return box;
    }
}
