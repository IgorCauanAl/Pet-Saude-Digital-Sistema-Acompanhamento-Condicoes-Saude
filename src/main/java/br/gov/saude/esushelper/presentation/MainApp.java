package br.gov.saude.esushelper.presentation;

import br.gov.saude.esushelper.config.AppConfig;
import br.gov.saude.esushelper.config.AppConfigLoader;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        AppConfig config = new AppConfigLoader().load();
        IndicadorFacade facade = IndicadorFacade.criarPadrao(config);

        CondicaoSaudeView home = new CondicaoSaudeView();
        home.setOnCancelar(stage::close);
        home.setOnConfiguracoes(() -> {
            javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION, "Configurações ainda não disponíveis nesta versão.");
            a.setHeaderText(null); a.showAndWait();
        });
        home.setOnAvancar(item -> abrirImportacao(stage, facade, item));

        Scene scene = new Scene(home, 1280, 720);
        aplicarCss(scene);
        stage.setTitle("Gestão-APS - Atenção Primária");
        stage.setScene(scene);
        stage.show();
    }

    private void abrirImportacao(Stage stage, IndicadorFacade facade, CondicaoSaudeView.CondicaoItem item) {
        if (item == null || !item.habilitada() || !"gestacao-puerperio".equals(item.id())) {
            javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION,
                    "Nesta fase apenas \"Gestação e Puerpério\" está disponível para importação.");
            a.setHeaderText(null); a.showAndWait();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/importacao-view.fxml"));
            Scene scene = new Scene(loader.load(), 1280, 760);
            aplicarCss(scene);
            ImportacaoController controller = loader.getController();
            controller.setFacade(facade);
            controller.setCondicaoSelecionada(item.titulo());
            stage.setScene(scene);
            stage.setTitle("Gestão-APS - " + item.titulo());
        } catch (Exception ex) {
            ex.printStackTrace();
            javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR,
                    "Não foi possível abrir a tela de importação: " + ex.getMessage());
            a.setHeaderText("Erro"); a.showAndWait();
        }
    }

    private void aplicarCss(Scene scene) {
        var url = getClass().getResource("/ui/app.css");
        if (url != null) scene.getStylesheets().add(url.toExternalForm());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
