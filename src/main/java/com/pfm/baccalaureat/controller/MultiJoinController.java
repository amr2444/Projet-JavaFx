package com.pfm.baccalaureat.controller;

import com.pfm.baccalaureat.multiplayer.client.GameClient;
import com.pfm.baccalaureat.multiplayer.protocol.StateMsg;
import com.pfm.baccalaureat.util.UiConfig;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class MultiJoinController {

    @FXML private TextField txtHost;
    @FXML private TextField txtPort;
    @FXML private TextField txtPseudo;     // ⚠ doit exister dans le FXML
    @FXML private Label lblStatus;

    // (optionnel) si tu veux désactiver le bouton pendant la connexion
    @FXML private Button btnJoin;

    private final GameClient client = new GameClient();

    @FXML
    public void rejoindre(ActionEvent e) {
        System.out.println("CLICK REJOINDRE ✅"); 
        lblStatus.setText("");

        String host = safe(txtHost);
        String portStr = safe(txtPort);
        String nickname = safe(txtPseudo);

        if (host.isBlank()) {
            lblStatus.setText("❌ IP serveur obligatoire.");
            UiConfig.playError();
            return;
        }

        int port;
        try {
            port = Integer.parseInt(portStr);
        } catch (NumberFormatException ex) {
            lblStatus.setText("❌ Port invalide.");
            UiConfig.playError();
            return;
        }

        if (nickname.isBlank()) {
            lblStatus.setText("❌ Pseudo obligatoire.");
            UiConfig.playError();
            return;
        }

        lblStatus.setText("⏳ Connexion...");


        if (btnJoin != null) btnJoin.setDisable(true);
        
        // ✅ THREAD : connexion réseau hors UI
        Thread connectThread = new Thread(() -> {
            try {
                StateMsg state = client.connect(host, port, nickname);

                Platform.runLater(() -> {
                    try {
                        // charge l'écran multi_game.fxml
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/multi_game.fxml"));
                        Scene scene = new Scene(loader.load());
                        UiConfig.apply(scene);
                        UiConfig.playSuccess();

                        MultiGameController gameCtrl = loader.getController();
                        gameCtrl.init(client, state, nickname);

                        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
                        stage.setScene(scene);
                        stage.setTitle("Multijoueur - Partie");
                        stage.show();

                    } catch (Exception ex) {
                        lblStatus.setText("❌ Erreur chargement écran de jeu.");
                        UiConfig.playError();
                        ex.printStackTrace();
                        if (btnJoin != null) btnJoin.setDisable(false);
                    }
                });

            } catch (Exception ex) {
                Platform.runLater(() -> {
                    lblStatus.setText("❌ Connexion impossible (IP/port/serveur).");
                    UiConfig.playError();
                    if (btnJoin != null) btnJoin.setDisable(false);
                });
                ex.printStackTrace();
            }
        }, "connect-thread");

        connectThread.setDaemon(true);
        connectThread.start();
    }

    @FXML
    public void retour(ActionEvent e) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/multi_menu.fxml"));
            Scene scene = new Scene(loader.load());
            UiConfig.apply(scene);
            UiConfig.playClick();

            Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Multijoueur");
            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private String safe(TextField tf) {
        return tf == null || tf.getText() == null ? "" : tf.getText().trim();
    }

    private void addsDisable() {
        btnJoin.setDisable(true);
    }
}
