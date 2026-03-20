package com.pfm.baccalaureat.controller;

import com.pfm.baccalaureat.model.dao.CategoryDAO;
import com.pfm.baccalaureat.model.dao.SQLiteCategoryDAO;
import com.pfm.baccalaureat.model.entities.Category;
import com.pfm.baccalaureat.model.services.ScoreResult;
import com.pfm.baccalaureat.model.services.ScoreService;
import com.pfm.baccalaureat.util.Config;
import com.pfm.baccalaureat.util.UiConfig;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class SoloController {

    @FXML private Label lblLetter;
    @FXML private Label lblTimer;

    @FXML private VBox formBox;
    @FXML private Label lblInfo;
    @FXML private Label lblError;

    @FXML private Label lblScore;
    @FXML private TextArea txtDetails;

    private final CategoryDAO categoryDAO = new SQLiteCategoryDAO();
    private final Map<Category, TextField> inputs = new LinkedHashMap<>();

    private String currentLetter = "A";

    private Timeline timeline;
    private int timeLeft = 60;

    @FXML
    public void initialize() {
        buildForm();          // construire d'abord les champs
        nouvelleLettre(null); // génère lettre + reset + timer
    }

    private void buildForm() {
        formBox.getChildren().clear();
        inputs.clear();

        List<Category> categories = categoryDAO.getAll();
        if (categories.isEmpty()) {
            lblError.setText("⚠ Ajoute d'abord des catégories (menu → Catégories).");
            return;
        }

        for (Category c : categories) {
            HBox row = new HBox(10);

            Label label = new Label(c.getName());
            label.setMinWidth(220);

            TextField tf = new TextField();
            tf.setPromptText("Mot commençant par " + currentLetter + "...");
            HBox.setHgrow(tf, Priority.ALWAYS);

            row.getChildren().addAll(label, tf);
            formBox.getChildren().add(row);

            inputs.put(c, tf);
        }
    }

    @FXML
    public void nouvelleLettre(ActionEvent e) {
        clearMessages();

        // nouvelle lettre
        currentLetter = randomLetter();
        lblLetter.setText(currentLetter);

        // réactiver + mettre à jour les prompts
        inputs.forEach((cat, tf) -> {
            tf.setDisable(false);
            tf.setPromptText("Mot commençant par " + currentLetter + "...");
        });

        // reset affichage score
        if (lblScore != null) lblScore.setText("");
        if (txtDetails != null) txtDetails.setText("");

        // relancer le timer
        startTimer();
    }

    private String randomLetter() {
        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        return String.valueOf(letters.charAt(new Random().nextInt(letters.length())));
    }

    private void startTimer() {
        stopTimer();
        timeLeft = getSoloDuration();

        if (lblTimer != null) lblTimer.setText(timeLeft + "s");

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), ev -> {
            timeLeft--;
            if (lblTimer != null) lblTimer.setText(timeLeft + "s");

            if (timeLeft <= 0) {
                stopTimer();
                finDuTemps();
            }
        }));

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private int getSoloDuration() {
        try {
            int configured = Integer.parseInt(Config.getOrDefault("solo.duration", "60"));
            return configured > 0 ? configured : 60;
        } catch (NumberFormatException e) {
            return 60;
        }
    }

    private void stopTimer() {
        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }
    }

    private void finDuTemps() {
        lblInfo.setText("⏱ Temps écoulé ! Validation automatique.");
        disableForm();
        valider(null); // lance validation + score
    }

    private void disableForm() {
        inputs.values().forEach(tf -> tf.setDisable(true));
    }

    @FXML
    public void valider(ActionEvent e) {
        clearMessages();

        if (inputs.isEmpty()) {
            lblError.setText("⚠ Aucun formulaire.");
            UiConfig.playError();
            return;
        }

        // récupérer les saisies
        Map<Category, String> values = new LinkedHashMap<>();
        inputs.forEach((cat, tf) -> values.put(cat, tf.getText() == null ? "" : tf.getText().trim()));

        // calcul score (inclut validation)
        ScoreService scoreService = new ScoreService();
        ScoreResult result = scoreService.compute(values, currentLetter);

        // affichage
        if (lblScore != null) {
            lblScore.setText("🏆 Score total : " + result.getTotalScore() + " points");
        }

        if (txtDetails != null) {
            StringBuilder sb = new StringBuilder();
            result.getDetails().forEach((cat, pts) ->
                    sb.append(cat.getName()).append(" : ").append(pts).append(" pts\n")
            );
            txtDetails.setText(sb.toString());
        }

        lblInfo.setText("✅ Validation + score terminés.");
        UiConfig.playSuccess();
    }

    private void clearMessages() {
        lblInfo.setText("");
        lblError.setText("");
    }

    @FXML
    public void retourMenu(ActionEvent e) {
        stopTimer(); // important: arrêter le timer avant de quitter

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
