package com.pfm.baccalaureat.controller;

import com.pfm.baccalaureat.model.dao.CategoryDAO;
import com.pfm.baccalaureat.model.dao.SQLiteCategoryDAO;
import com.pfm.baccalaureat.model.entities.Category;
import com.pfm.baccalaureat.util.UiConfig;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class CategoriesController {

    @FXML private TableView<Category> table;
    @FXML private TableColumn<Category, Integer> colId;
    @FXML private TableColumn<Category, String> colName;

    @FXML private TextField txtName;
    @FXML private Label lblError;
    @FXML private Label lblInfo;

    private final CategoryDAO dao = new SQLiteCategoryDAO();
    private final ObservableList<Category> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(cell -> new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getId()).asObject());
        colName.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getName()));

        table.setItems(data);
        refresh();

        // Quand on clique sur une catégorie, remplir le formulaire
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            clearMessages();
            if (newV != null) txtName.setText(newV.getName());
        });
    }

    @FXML
    public void ajouter(ActionEvent e) {
        clearMessages();
        String name = txtName.getText() == null ? "" : txtName.getText().trim();

        if (name.isEmpty()) {
            lblError.setText("⚠ Le nom ne peut pas être vide.");
            return;
        }

        try {
            dao.add(new Category(name));
            lblInfo.setText("✅ Catégorie ajoutée.");
            UiConfig.playSuccess();
            txtName.clear();
            refresh();
        } catch (RuntimeException ex) {
            // Doublon (UNIQUE)
            lblError.setText("⚠ Cette catégorie existe déjà.");
            UiConfig.playError();
        }
    }

    @FXML
    public void modifier(ActionEvent e) {
        clearMessages();
        Category selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblError.setText("⚠ Sélectionne une catégorie dans la liste.");
            return;
        }

        String name = txtName.getText() == null ? "" : txtName.getText().trim();
        if (name.isEmpty()) {
            lblError.setText("⚠ Le nom ne peut pas être vide.");
            return;
        }

        try {
            selected.setName(name);
            dao.update(selected);
            lblInfo.setText("✅ Catégorie modifiée.");
            UiConfig.playSuccess();
            refresh();
        } catch (RuntimeException ex) {
            lblError.setText("⚠ Impossible de modifier (nom déjà utilisé ?).");
            UiConfig.playError();
        }
    }

    @FXML
    public void supprimer(ActionEvent e) {
        clearMessages();
        Category selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            lblError.setText("⚠ Sélectionne une catégorie à supprimer.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer la catégorie ?");
        confirm.setContentText("Catégorie: " + selected.getName());

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        dao.delete(selected.getId());
        lblInfo.setText("🗑 Catégorie supprimée.");
        UiConfig.playSuccess();
        txtName.clear();
        refresh();
    }

    @FXML
    public void clearForm(ActionEvent e) {
        table.getSelectionModel().clearSelection();
        txtName.clear();
        clearMessages();
    }

    private void refresh() {
        data.setAll(dao.getAll());
    }

    private void clearMessages() {
        lblError.setText("");
        lblInfo.setText("");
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
