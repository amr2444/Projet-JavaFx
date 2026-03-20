package com.pfm.baccalaureat.controller;

import com.pfm.baccalaureat.multiplayer.server.GameServer;
import com.pfm.baccalaureat.util.Config;
import com.pfm.baccalaureat.util.UiConfig;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class MultiHostController {

    @FXML private TextField txtPort;
    @FXML private TextField txtTimeout;
    @FXML private Button btnStart;
    @FXML private Label lblStatus;
    @FXML private TextArea txtLog;

    private Thread serverThread;

    @FXML
    public void initialize() {
        txtPort.setText(Config.getOrDefault("multi.port", "5000"));
        txtTimeout.setText(Config.getOrDefault("multi.timeoutSec", "60"));
        log("Prêt à démarrer une session.");
    }

    @FXML
    public void startServer(ActionEvent e) {
        int port = parseInt(txtPort.getText(), 5000);
        int timeout = parseInt(txtTimeout.getText(), 60);

        btnStart.setDisable(true);
        lblStatus.setText("⏳ Serveur en cours de démarrage...");

        serverThread = new Thread(() -> {
            try {
                log("Serveur TCP démarré sur port " + port);
                log("Durée : " + timeout + " secondes");
                log("⚠ Assure-toi que les catégories existent (DB).");

                GameServer server = new GameServer(port, timeout);
                server.start();

                Platform.runLater(() -> lblStatus.setText("✅ Partie terminée. Scores envoyés."));
                UiConfig.playSuccess();
                log("Partie terminée.");

            } catch (Exception ex) {
                Platform.runLater(() -> {
                    lblStatus.setText("❌ Erreur serveur.");
                    btnStart.setDisable(false);
                });
                UiConfig.playError();
                log("ERREUR: " + ex.getMessage());
                ex.printStackTrace();
            }
        }, "server-thread");

        serverThread.setDaemon(true);
        serverThread.start();
    }

    private int parseInt(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception ex) { return def; }
    }

    private void log(String msg) {
        Platform.runLater(() -> txtLog.appendText(msg + "\n"));
    }

    @FXML
    public void retourMenu(ActionEvent e) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Scene scene = new Scene(loader.load());
            UiConfig.apply(scene);
            UiConfig.playClick();

            Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
            stage.setTitle("Jeu du Baccalauréat");
            stage.setScene(scene);
            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
