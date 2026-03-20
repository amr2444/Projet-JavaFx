package com.pfm.baccalaureat.controller;

import com.pfm.baccalaureat.util.Config;
import com.pfm.baccalaureat.util.ConfigWriter;
import com.pfm.baccalaureat.util.UiConfig;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.stage.Stage;

public class MainController {

    // =========================
    // CHOIX DE LANGUE (FR / EN)
    // =========================
    @FXML
    private ChoiceBox<String> langChoice;

    @FXML
    public void initialize() {
        // Initialisation du choix de langue si présent dans le FXML
        if (langChoice != null) {
            langChoice.getItems().addAll("FR", "EN");

            // valeur courante depuis config.properties
            String currentLang = Config.getOrDefault("validation.language", "FR");
            langChoice.setValue(currentLang);

            // écouteur de changement
            langChoice.getSelectionModel().selectedItemProperty()
                    .addListener((obs, oldV, newV) -> {
                        if (newV != null && !newV.equals(oldV)) {
                            ConfigWriter.set("validation.language", newV);
                            UiConfig.playClick();
                        }
                    });
        }
    }

    // =========================
    // NAVIGATION
    // =========================

    public void lancerSolo(ActionEvent e) {
        System.out.println("CLICK SOLO");

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/solo.fxml"));
            Scene scene = new Scene(loader.load());
            UiConfig.apply(scene);
            UiConfig.playClick();

            Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
            stage.setTitle("Mode Solo");
            stage.setScene(scene);
            stage.show();

            System.out.println("SOLO LOADED");
        } catch (Exception ex) {
            System.out.println("ERROR LOADING SOLO:");
            ex.printStackTrace();
        }
    }

    public void lancerMultijoueur(ActionEvent e) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/multi_menu.fxml"));
            Scene scene = new Scene(loader.load());
            UiConfig.apply(scene);
            UiConfig.playClick();

            Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
            stage.setTitle("Multijoueur");
            stage.setScene(scene);
            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
    }
}


    public void gererCategories(ActionEvent e) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/categories.fxml"));
            Scene scene = new Scene(loader.load());
            UiConfig.apply(scene);
            UiConfig.playClick();

            Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
            stage.setTitle("Catégories");
            stage.setScene(scene);
            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void ouvrirParametres(ActionEvent e) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/settings.fxml"));
            Scene scene = new Scene(loader.load());
            UiConfig.apply(scene);
            UiConfig.playClick();

            Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
            stage.setTitle("Paramètres");
            stage.setScene(scene);
            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
