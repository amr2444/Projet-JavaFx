package com.pfm.baccalaureat.controller;

import com.pfm.baccalaureat.util.UiConfig;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MultiMenuController {

    public void goHost(ActionEvent e) { open(e, "/fxml/multi_host.fxml", "Multijoueur - Host"); }
    public void goJoin(ActionEvent e) { open(e, "/fxml/multi_join.fxml", "Multijoueur - Join"); }
    public void retourMenu(ActionEvent e) { open(e, "/fxml/main.fxml", "Jeu du Baccalauréat"); }

    private void open(ActionEvent e, String fxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Scene scene = new Scene(loader.load());
            UiConfig.apply(scene);
            UiConfig.playClick();

            Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
            stage.setTitle(title);
            stage.setScene(scene);
            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
