package br.gov.saude.esushelper.presentation;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.LinkedHashMap;
import java.util.Map;

public class HomeController {

    @FXML private ToggleButton cardGestacao;
    @FXML private ToggleButton cardIdoso;
    @FXML private ToggleButton cardInfantil;
    @FXML private ToggleButton cardDiabetes;
    @FXML private ToggleButton cardHipertensao;
    @FXML private ToggleButton cardMulher;
    @FXML private ToggleButton cardBucal;
    @FXML private Button btnAvancar;

    private IndicadorFacade facade;
    private final ToggleGroup grupo = new ToggleGroup();
    private final Map<ToggleButton, String> nomes = new LinkedHashMap<>();
    private final Map<ToggleButton, String> planilhas = new LinkedHashMap<>();
    private final Map<ToggleButton, Boolean> ativos = new LinkedHashMap<>();

    private static final String STYLE_SELECTED = "-fx-background-color: #E8F0FC; -fx-border-color: #1351b4; -fx-border-width: 1.5; -fx-border-radius: 10; -fx-background-radius: 10; -fx-text-fill: #1C1C1C; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 16; -fx-alignment: CENTER_LEFT;";
    private static final String STYLE_DEFAULT = "-fx-background-color: #FFFFFF; -fx-border-color: #D9DDE3; -fx-border-radius: 10; -fx-background-radius: 10; -fx-text-fill: #1C1C1C; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 16; -fx-alignment: CENTER_LEFT;";
    private static final String STYLE_DISABLED = "-fx-background-color: #F5F5F5; -fx-border-color: #E0E0E0; -fx-border-radius: 10; -fx-background-radius: 10; -fx-text-fill: #9E9E9E; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 16; -fx-alignment: CENTER_LEFT;";

    public void setFacade(IndicadorFacade facade) { this.facade = facade; }

    @FXML
    public void initialize() {
        registrar(cardGestacao, "Gestação e Puerpério", "C:\\SUS\\Planilhas\\Gestacao_Puerperio_2026.xlsx", true);
        registrar(cardIdoso, "Pessoa Idosa", "C:\\SUS\\Planilhas\\Pessoa_Idosa_2026.xlsx", false);
        registrar(cardInfantil, "Desenvolvimento Infantil", "C:\\SUS\\Planilhas\\Desenvolvimento_Infantil_2026.xlsx", false);
        registrar(cardDiabetes, "Diabetes", "C:\\SUS\\Planilhas\\Diabetes_Mellitus_2026.xlsx", false);
        registrar(cardHipertensao, "Hipertensão", "C:\\SUS\\Planilhas\\Hipertensao_Arterial_2026.xlsx", false);
        registrar(cardMulher, "Saúde da Mulher", "C:\\SUS\\Planilhas\\Saude_Mulher_Rastreio_2026.xlsx", false);
        registrar(cardBucal, "Saúde Bucal", "C:\\SUS\\Planilhas\\Saude_Bucal_APS_2026.xlsx", false);

        for (ToggleButton b : nomes.keySet()) {
            b.setToggleGroup(grupo);
            boolean ativo = ativos.getOrDefault(b, false);
            b.setDisable(!ativo);
            b.setStyle(ativo ? STYLE_DEFAULT : STYLE_DISABLED);
        }
        cardGestacao.setSelected(true);
        aplicarSelecao(cardGestacao);
    }

    private void registrar(ToggleButton b, String nome, String planilha, boolean ativo) {
        nomes.put(b, nome);
        planilhas.put(b, planilha);
        ativos.put(b, ativo);
    }

    @FXML
    public void onSelecionarCondicao(javafx.event.ActionEvent e) {
        ToggleButton sel = (ToggleButton) grupo.getSelectedToggle();
        if (sel == null) {
            // prevent deselection
            ToggleButton source = (ToggleButton) e.getSource();
            source.setSelected(true);
            sel = source;
        }
        aplicarSelecao(sel);
    }

    private void aplicarSelecao(ToggleButton sel) {
        for (ToggleButton b : nomes.keySet()) {
            if (b.isDisabled()) b.setStyle(STYLE_DISABLED);
            else b.setStyle(b == sel ? STYLE_SELECTED : STYLE_DEFAULT);
        }
        boolean ativo = ativos.getOrDefault(sel, false);
        btnAvancar.setDisable(!ativo);
    }

    @FXML
    public void onAvancar() {
        ToggleButton sel = (ToggleButton) grupo.getSelectedToggle();
        if (sel != cardGestacao) {
            mostrarInfo("Nesta fase apenas \"Gestação e Puerpério\" está disponível para importação.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/importacao-view.fxml"));
            Scene scene = new Scene(loader.load(), 1180, 700);
            ImportacaoController controller = loader.getController();
            controller.setFacade(facade);
            Stage stage = (Stage) btnAvancar.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("e-SUS Helper PET - Gestação e Puerpério (Fase 1)");
        } catch (Exception ex) {
            mostrarErro("Não foi possível abrir a tela de importação: " + ex.getMessage());
        }
    }

    @FXML
    public void onCancelar() {
        Stage stage = (Stage) btnAvancar.getScene().getWindow();
        stage.close();
    }

    @FXML
    public void onConfiguracoes() {
        mostrarInfo("Configurações ainda não disponíveis nesta versão.");
    }

    private void mostrarInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setHeaderText(null); a.showAndWait();
    }

    private void mostrarErro(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setHeaderText("Erro"); a.showAndWait();
    }
}
