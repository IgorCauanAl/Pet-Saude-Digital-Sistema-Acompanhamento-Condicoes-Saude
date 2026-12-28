package br.gov.saude.esushelper.presentation;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CondicaoSaudeView extends BorderPane {

    public record CondicaoItem(String id, String titulo, boolean habilitada) {}

    private static final List<CondicaoItem> CONDICOES_PADRAO = List.of(
            new CondicaoItem("gestacao-puerperio", "Gestação e Puerpério", true),
            new CondicaoItem("pessoa-idosa", "Pessoa Idosa", false),
            new CondicaoItem("desenvolvimento-infantil", "Desenvolvimento Infantil", false),
            new CondicaoItem("diabetes", "Diabetes", false),
            new CondicaoItem("hipertensao", "Hipertensão", false),
            new CondicaoItem("saude-mulher", "Saúde da Mulher", false),
            new CondicaoItem("saude-bucal", "Saúde Bucal", false)
    );

    private final List<Button> botoesCondicao = new ArrayList<>();
    private final Button btnAvancar = new Button("Avançar para Importação");
    private final Label lblVersao = new Label("Versão 2.4");

    private CondicaoItem condicaoSelecionada;
    private Consumer<CondicaoItem> onAvancar = item -> {};
    private Runnable onCancelar = () -> {};
    private Runnable onConfiguracoes = () -> {};

    public CondicaoSaudeView() { this(CONDICOES_PADRAO); }

    public CondicaoSaudeView(List<CondicaoItem> condicoes) {
        setTop(criarTopbar());
        setCenter(criarConteudo(condicoes));
        setBottom(criarRodape());
    }

    public void setOnAvancar(Consumer<CondicaoItem> handler) { this.onAvancar = handler != null ? handler : item -> {}; }
    public void setOnCancelar(Runnable handler) { this.onCancelar = handler != null ? handler : () -> {}; }
    public void setOnConfiguracoes(Runnable handler) { this.onConfiguracoes = handler != null ? handler : () -> {}; }
    public void setVersao(String versao) { lblVersao.setText(versao); }
    public CondicaoItem getCondicaoSelecionada() { return condicaoSelecionada; }

    private HBox criarTopbar() {
        StackPane logo = new StackPane(criarIconePreenchido("M7 2 H9 V7 H14 V9 H9 V14 H7 V9 H2 V7 H7 Z", "#FFFFFF"));
        logo.getStyleClass().add("logo-box");

        Label titulo = new Label("Gestão-APS");
        titulo.getStyleClass().add("brand-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnConfig = new Button("Configurações");
        btnConfig.getStyleClass().add("btn-secondary");
        btnConfig.setGraphic(criarIconeContorno(
                "M8 5.5 A2.5 2.5 0 1 0 8 10.5 A2.5 2.5 0 1 0 8 5.5 "
                        + "M8 1.8 V3.3 M8 12.7 V14.2 M1.8 8 H3.3 M12.7 8 H14.2 "
                        + "M3.6 3.6 L4.7 4.7 M11.3 11.3 L12.4 12.4 "
                        + "M12.4 3.6 L11.3 4.7 M4.7 11.3 L3.6 12.4", "#475569", 1.4));
        btnConfig.setGraphicTextGap(8);
        btnConfig.setOnAction(e -> onConfiguracoes.run());

        HBox bar = new HBox(12, logo, titulo, spacer, btnConfig);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("topbar");
        return bar;
    }

    private VBox criarConteudo(List<CondicaoItem> condicoes) {
        Label titulo = new Label("Selecione a Condição de Saúde");
        titulo.getStyleClass().add("page-title");
        Label subtitulo = new Label("Escolha a condição clínica do relatório e-SUS que deseja importar.");
        subtitulo.getStyleClass().add("page-subtitle");
        VBox headerTexto = new VBox(4, titulo, subtitulo);

        GridPane grade = new GridPane();
        grade.setHgap(16);
        grade.setVgap(16);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(25);
            cc.setHgrow(Priority.ALWAYS);
            cc.setFillWidth(true);
            grade.getColumnConstraints().add(cc);
        }

        for (int i = 0; i < condicoes.size(); i++) {
            CondicaoItem item = condicoes.get(i);
            Button card = new Button(item.titulo());
            card.getStyleClass().add("condicao-card");
            card.setMaxWidth(Double.MAX_VALUE);
            card.setMinHeight(92);
            card.setDisable(!item.habilitada());
            card.setUserData(item);
            card.setOnAction(e -> selecionarCondicao(item, card));
            botoesCondicao.add(card);
            grade.add(card, i % 4, i / 4);
            if (item.habilitada() && condicaoSelecionada == null) {
                selecionarCondicao(item, card);
            }
        }

        Button btnCancelar = new Button("Cancelar Processo");
        btnCancelar.getStyleClass().add("btn-ghost");
        btnCancelar.setGraphic(criarIconeContorno("M4 4 L12 12 M12 4 L4 12", "#475569", 1.5));
        btnCancelar.setGraphicTextGap(8);
        btnCancelar.setOnAction(e -> onCancelar.run());

        Region spacerAcoes = new Region();
        HBox.setHgrow(spacerAcoes, Priority.ALWAYS);

        btnAvancar.getStyleClass().add("btn-primary");
        btnAvancar.setGraphic(criarIconeContorno("M3 8 H13 M9 4 L13 8 L9 12", "#FFFFFF", 1.6));
        btnAvancar.setContentDisplay(javafx.scene.control.ContentDisplay.RIGHT);
        btnAvancar.setGraphicTextGap(8);
        btnAvancar.setDisable(condicaoSelecionada == null);
        btnAvancar.setOnAction(e -> { if (condicaoSelecionada != null) onAvancar.accept(condicaoSelecionada); });

        HBox actionBar = new HBox(12, btnCancelar, spacerAcoes, btnAvancar);
        actionBar.setAlignment(Pos.CENTER_LEFT);
        actionBar.getStyleClass().add("action-bar-card");

        HBox aviso = new HBox(10,
                criarIconeContorno("M8 1.5 L14.5 13 H1.5 Z M8 5.5 V9 M8 11 V11.5", "#B45309", 1.4));
        Label textoAviso = new Label(
                "Esta ferramenta é apenas de apoio. Os pacientes cadastrados não representam a totalidade "
                        + "do município, pois os dados não estão em tempo real.");
        textoAviso.getStyleClass().add("banner-texto");
        textoAviso.setWrapText(true);
        HBox.setHgrow(textoAviso, Priority.ALWAYS);
        aviso.getChildren().add(textoAviso);
        aviso.setAlignment(Pos.CENTER_LEFT);
        aviso.getStyleClass().add("banner-aviso");

        VBox conteudo = new VBox(20, headerTexto, aviso, grade, actionBar);
        conteudo.setPadding(new Insets(28, 32, 28, 32));
        conteudo.setMaxWidth(1280);
        return conteudo;
    }

    private void selecionarCondicao(CondicaoItem item, Button cardSelecionado) {
        condicaoSelecionada = item;
        for (Button btn : botoesCondicao) btn.getStyleClass().remove("condicao-card-selecionado");
        cardSelecionado.getStyleClass().add("condicao-card-selecionado");
        btnAvancar.setDisable(false);
    }

    private HBox criarRodape() {
        Circle ponto = new Circle(4, Color.web("#64748B"));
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
