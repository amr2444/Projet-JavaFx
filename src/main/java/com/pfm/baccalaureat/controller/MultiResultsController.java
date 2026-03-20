package com.pfm.baccalaureat.controller;

import com.pfm.baccalaureat.multiplayer.protocol.ScoresMsg;
import com.pfm.baccalaureat.util.UiConfig;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

public class MultiResultsController {

    @FXML private Label lblWinner;
    @FXML private Label lblSummary;
    @FXML private VBox resultsBox;
    private ScoresMsg currentScores;

    public void init(ScoresMsg scores, String localNickname) {
        currentScores = scores;

        if (scores == null || scores.totalScoreByPlayer == null || scores.totalScoreByPlayer.isEmpty()) {
            lblWinner.setText("Aucun score recu");
            lblSummary.setText("Le serveur a termine la partie sans resultat exploitable.");
            return;
        }

        resultsBox.getChildren().clear();

        Map.Entry<String, Integer> winner = scores.totalScoreByPlayer.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        if (winner != null) {
            lblWinner.setText("Gagnant : " + winner.getKey() + " - " + winner.getValue() + " pts");
        }

        Integer myScore = scores.totalScoreByPlayer.get(localNickname);
        lblSummary.setText(myScore == null
                ? "Partie terminee. Voici le classement final."
                : "Ton score : " + myScore + " pts");

        scores.totalScoreByPlayer.entrySet().stream()
                .sorted(Comparator.<Map.Entry<String, Integer>>comparingInt(Map.Entry::getValue).reversed()
                        .thenComparing(Map.Entry::getKey, String.CASE_INSENSITIVE_ORDER))
                .forEach(entry -> resultsBox.getChildren().add(buildRow(entry, localNickname)));
    }

    private VBox buildDetailsBox(String player, ScoresMsg scores) {
        VBox detailsBox = new VBox(8);
        detailsBox.getStyleClass().add("result-details-box");

        Map<String, Integer> details = scores.detailScoreByPlayer == null
                ? new LinkedHashMap<>()
                : scores.detailScoreByPlayer.getOrDefault(player, new LinkedHashMap<>());

        if (details.isEmpty()) {
            Label emptyLabel = new Label("Aucun detail disponible pour ce joueur.");
            emptyLabel.getStyleClass().add("muted-note");
            detailsBox.getChildren().add(emptyLabel);
            return detailsBox;
        }

        details.forEach((category, points) -> detailsBox.getChildren().add(buildDetailRow(category, points)));
        return detailsBox;
    }

    private TitledPane buildRow(Map.Entry<String, Integer> entry, String localNickname) {
        HBox header = new HBox(12);
        header.getStyleClass().add("result-header-row");

        Label playerLabel = new Label(entry.getKey().equals(localNickname) ? entry.getKey() + " (toi)" : entry.getKey());
        playerLabel.getStyleClass().add("result-player-name");

        Label statusLabel = new Label(hasSubmitted(entry.getKey()) ? "a repondu" : "aucune reponse");
        statusLabel.getStyleClass().add(hasSubmitted(entry.getKey()) ? "submitted-badge" : "missing-badge");

        Label scoreLabel = new Label(entry.getValue() + " pts");
        scoreLabel.getStyleClass().add("result-score-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(playerLabel, statusLabel, spacer, scoreLabel);

        TitledPane pane = new TitledPane();
        pane.setGraphic(header);
        pane.setText("");
        pane.setExpanded(entry.getKey().equals(localNickname));
        pane.setContent(buildDetailsBox(entry.getKey(), currentScores));
        pane.setCollapsible(true);
        pane.getStyleClass().add("result-pane");
        return pane;
    }

    private boolean hasSubmitted(String player) {
        return currentScores != null
                && currentScores.submittedByPlayer != null
                && Boolean.TRUE.equals(currentScores.submittedByPlayer.get(player));
    }

    private HBox buildDetailRow(String category, int points) {
        HBox row = new HBox(10);
        row.getStyleClass().add("result-detail-row");

        Label categoryLabel = new Label(category);
        categoryLabel.getStyleClass().add("result-detail-category");

        Label pointsLabel = new Label(points + " pts");
        pointsLabel.getStyleClass().add("result-detail-points");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        row.getChildren().addAll(categoryLabel, spacer, pointsLabel);
        return row;
    }

    @FXML
    public void retourMenu(ActionEvent e) {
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
}
