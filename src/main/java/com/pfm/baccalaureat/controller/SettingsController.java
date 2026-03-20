package com.pfm.baccalaureat.controller;

import com.pfm.baccalaureat.model.dao.SQLiteWordDAO;
import com.pfm.baccalaureat.model.dao.WordDAO;
import com.pfm.baccalaureat.util.Config;
import com.pfm.baccalaureat.util.ConfigWriter;
import com.pfm.baccalaureat.util.UiConfig;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.LinkedHashMap;
import java.util.Map;

public class SettingsController {

    @FXML private ChoiceBox<String> choiceValidationMode;
    @FXML private ChoiceBox<String> choiceLanguage;
    @FXML private TextField txtDictionaryApiUrlFr;
    @FXML private TextField txtDictionaryApiUrl;
    @FXML private TextField txtWikidataApiUrl;
    @FXML private TextField txtMultiPort;
    @FXML private TextField txtMultiTimeout;
    @FXML private TextField txtSoloDuration;
    @FXML private TextField txtPointsValid;
    @FXML private TextField txtPointsUnique;
    @FXML private ChoiceBox<String> choiceTheme;
    @FXML private CheckBox chkAnimations;
    @FXML private CheckBox chkSoundEffects;
    @FXML private VBox previewCard;
    @FXML private Label lblPreviewTheme;
    @FXML private Label lblStatus;
    @FXML private Label lblError;

    private final WordDAO wordDAO = new SQLiteWordDAO();

    @FXML
    public void initialize() {
        // Initialiser les choix
        choiceValidationMode.getItems().addAll("RELAX", "STRICT");
        choiceValidationMode.setValue(Config.getOrDefault("validation.mode", "RELAX"));

        choiceLanguage.getItems().addAll("FR", "EN");
        choiceLanguage.setValue(Config.getOrDefault("validation.language", "FR"));

        choiceTheme.getItems().addAll("Clair", "Sombre", "Bleu");
        choiceTheme.setValue(Config.getOrDefault("ui.theme", "Clair"));

        // Charger les valeurs depuis config
        txtDictionaryApiUrlFr.setText(Config.getOrDefault("api.dictionary.url.fr", "https://api.dictionaryapi.dev/api/v2/entries/fr/{word}"));
        txtDictionaryApiUrl.setText(Config.getOrDefault("api.dictionary.url.en", "https://api.dictionaryapi.dev/api/v2/entries/en/{word}"));
        txtWikidataApiUrl.setText(Config.getOrDefault("api.wikidata.search", "https://www.wikidata.org/w/api.php?action=wbsearchentities&search={query}&language=fr&format=json&limit=1"));
        txtMultiPort.setText(Config.getOrDefault("multi.port", "5000"));
        txtMultiTimeout.setText(Config.getOrDefault("multi.timeoutSec", "60"));
        txtSoloDuration.setText(Config.getOrDefault("solo.duration", "60"));
        txtPointsValid.setText(Config.getOrDefault("score.valid", "10"));
        txtPointsUnique.setText(Config.getOrDefault("score.unique", "20"));

        chkAnimations.setSelected(Boolean.parseBoolean(Config.getOrDefault("ui.animations", "true")));
        chkSoundEffects.setSelected(Boolean.parseBoolean(Config.getOrDefault("ui.sounds", "false")));

        bindPreview();
        refreshPreview();
    }

    @FXML
    public void sauvegarder(ActionEvent e) {
        try {
            clearMessages();

            // Validation
            validateInteger(txtMultiPort.getText(), "Port");
            validateInteger(txtMultiTimeout.getText(), "Timeout");
            validateInteger(txtSoloDuration.getText(), "Durée solo");
            validateInteger(txtPointsValid.getText(), "Points valide");
            validateInteger(txtPointsUnique.getText(), "Points unique");
            validateApiUrl(txtDictionaryApiUrlFr.getText(), "URL dictionnaire FR", "{word}");
            validateApiUrl(txtDictionaryApiUrl.getText(), "URL dictionnaire", "{word}");
            validateApiUrl(txtWikidataApiUrl.getText(), "URL Wikidata", "{query}");

            // Sauvegarder toutes les valeurs
            Map<String, String> values = new LinkedHashMap<>();
            values.put("validation.mode", choiceValidationMode.getValue());
            values.put("validation.language", choiceLanguage.getValue());
            values.put("api.dictionary.url.fr", txtDictionaryApiUrlFr.getText().trim());
            values.put("api.dictionary.url.en", txtDictionaryApiUrl.getText().trim());
            values.put("api.wikidata.search", txtWikidataApiUrl.getText().trim());
            values.put("multi.port", txtMultiPort.getText().trim());
            values.put("multi.timeoutSec", txtMultiTimeout.getText().trim());
            values.put("solo.duration", txtSoloDuration.getText().trim());
            values.put("score.valid", txtPointsValid.getText().trim());
            values.put("score.unique", txtPointsUnique.getText().trim());
            values.put("ui.theme", choiceTheme.getValue());
            values.put("ui.animations", String.valueOf(chkAnimations.isSelected()));
            values.put("ui.sounds", String.valueOf(chkSoundEffects.isSelected()));
            ConfigWriter.setAll(values);
            UiConfig.apply(((Node) e.getSource()).getScene());
            refreshPreview();

            lblStatus.setText("✅ Paramètres sauvegardés avec succès !");
            UiConfig.playSuccess();

        } catch (IllegalArgumentException ex) {
            lblError.setText("❌ " + ex.getMessage());
            UiConfig.playError();
        } catch (Exception ex) {
            lblError.setText("❌ Erreur lors de la sauvegarde : " + ex.getMessage());
            UiConfig.playError();
            ex.printStackTrace();
        }
    }

    @FXML
    public void reinitialiser(ActionEvent e) {
        // Réinitialiser aux valeurs par défaut
        choiceValidationMode.setValue("RELAX");
        choiceLanguage.setValue("FR");
        txtDictionaryApiUrlFr.setText("https://api.dictionaryapi.dev/api/v2/entries/fr/{word}");
        txtDictionaryApiUrl.setText("https://api.dictionaryapi.dev/api/v2/entries/en/{word}");
        txtWikidataApiUrl.setText("https://www.wikidata.org/w/api.php?action=wbsearchentities&search={query}&language=fr&format=json&limit=1");
        txtMultiPort.setText("5000");
        txtMultiTimeout.setText("60");
        txtSoloDuration.setText("60");
        txtPointsValid.setText("10");
        txtPointsUnique.setText("20");
        choiceTheme.setValue("Clair");
        chkAnimations.setSelected(true);
        chkSoundEffects.setSelected(false);
        refreshPreview();

        lblStatus.setText("ℹ️ Valeurs réinitialisées (cliquez sur Sauvegarder pour appliquer)");
        UiConfig.playClick();
    }

    @FXML
    public void effacerCache(ActionEvent e) {
        try {
            clearMessages();
            int count = wordDAO.clearAll();
            lblStatus.setText("✅ Cache effacé : " + count + " mots supprimés.");
            UiConfig.playSuccess();
        } catch (Exception ex) {
            lblError.setText("❌ Erreur lors de l'effacement : " + ex.getMessage());
            UiConfig.playError();
            ex.printStackTrace();
        }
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

    private void validateInteger(String value, String fieldName) {
        try {
            int val = Integer.parseInt(value.trim());
            if (val <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " doit être un nombre entier positif.");
        }
    }

    private void validateApiUrl(String value, String fieldName, String placeholder) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " ne peut pas être vide.");
        }
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            throw new IllegalArgumentException(fieldName + " doit commencer par http:// ou https://.");
        }
        if (!trimmed.contains(placeholder)) {
            throw new IllegalArgumentException(fieldName + " doit contenir " + placeholder + ".");
        }
    }

    private void clearMessages() {
        lblStatus.setText("");
        lblError.setText("");
    }

    private void bindPreview() {
        choiceTheme.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                refreshPreview();
                UiConfig.playClick();
            }
        });

        chkAnimations.selectedProperty().addListener((obs, oldValue, newValue) -> {
            refreshPreview();
            UiConfig.playClick();
        });

        chkSoundEffects.selectedProperty().addListener((obs, oldValue, newValue) -> {
            refreshPreview();
            if (newValue) {
                UiConfig.playPreviewSound();
            }
        });
    }

    private void refreshPreview() {
        if (previewCard == null) {
            return;
        }

        previewCard.getStyleClass().removeAll("preview-clair", "preview-sombre", "preview-bleu", "preview-static", "preview-animated");
        previewCard.getStyleClass().add(resolvePreviewThemeClass());
        previewCard.getStyleClass().add(chkAnimations != null && chkAnimations.isSelected() ? "preview-animated" : "preview-static");

        if (lblPreviewTheme != null) {
            String soundState = chkSoundEffects != null && chkSoundEffects.isSelected() ? "sons actifs" : "sons coupes";
            lblPreviewTheme.setText("Theme actif : " + choiceTheme.getValue() + " • " + soundState);
        }

        if (previewCard.getScene() != null) {
            UiConfig.applyPreview(previewCard.getScene(), choiceTheme.getValue(), chkAnimations != null && chkAnimations.isSelected());
        }
    }

    private String resolvePreviewThemeClass() {
        String theme = choiceTheme == null || choiceTheme.getValue() == null ? "clair" : choiceTheme.getValue().trim().toLowerCase();
        return switch (theme) {
            case "sombre" -> "preview-sombre";
            case "bleu" -> "preview-bleu";
            default -> "preview-clair";
        };
    }
}
