package com.pfm.baccalaureat.app;

import com.pfm.baccalaureat.util.DB;
import com.pfm.baccalaureat.util.UiConfig;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        DB.init();

        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/fxml/main.fxml")
        );
        Scene scene = new Scene(loader.load());
        UiConfig.apply(scene);

        stage.setTitle("Jeu du Baccalauréat");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
