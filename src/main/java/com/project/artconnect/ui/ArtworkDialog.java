package com.project.artconnect.ui;

import java.util.ArrayList;
import java.util.List;

import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Artwork;
import com.project.artconnect.model.Discipline;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.GridPane;

public class ArtworkDialog extends Dialog<Artwork> {

    public ArtworkDialog(Artwork artwork, List<Artist> allArtists, List<Discipline> allDisciplines) {
        setTitle(artwork == null ? "Ajouter une œuvre" : "Modifier l'œuvre");
        setHeaderText("Veuillez saisir les informations de l'œuvre.");

        ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField titleField = new TextField();
        titleField.setPromptText("Titre");
        TextField yearField = new TextField();
        yearField.setPromptText("Année");
        ComboBox<Discipline> typeCombo = new ComboBox<>();
        List<Discipline> disciplines = new ArrayList<>(allDisciplines);
        disciplines.add(new Discipline("Autre"));
        typeCombo.setItems(FXCollections.observableArrayList(disciplines));
        typeCombo.setPromptText("Sélectionner le type");
        TextField priceField = new TextField();
        priceField.setPromptText("Prix");
        
        ComboBox<Artist> artistCombo = new ComboBox<>();
        artistCombo.getItems().addAll(allArtists);
        artistCombo.setPromptText("Sélectionner l'artiste");

        // If only one artist, select it and disable
        if (allArtists.size() == 1) {
            artistCombo.setValue(allArtists.get(0));
            artistCombo.setDisable(true);
        }

        ComboBox<Artwork.Status> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll(Artwork.Status.values());
        statusCombo.setValue(Artwork.Status.FOR_SALE);

        grid.add(new Label("Titre:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Année:"), 0, 1);
        grid.add(yearField, 1, 1);
        grid.add(new Label("Type:"), 0, 2);
        grid.add(typeCombo, 1, 2);
        grid.add(new Label("Prix:"), 0, 3);
        grid.add(priceField, 1, 3);
        grid.add(new Label("Artiste:"), 0, 4);
        grid.add(artistCombo, 1, 4);
        grid.add(new Label("Statut:"), 0, 5);
        grid.add(statusCombo, 1, 5);

        Label statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");
        statusLabel.setWrapText(true);
        grid.add(statusLabel, 0, 6, 2, 1);

        Node saveButton = getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        Runnable validate = () -> {
            String title = titleField.getText();
            String priceText = priceField.getText();
            Artist selectedArtist = artistCombo.getValue();
            statusLabel.getStyleClass().removeAll("error-message", "success-message");

            if (title == null || title.isBlank()) {
                statusLabel.setText("Le titre est obligatoire.");
                statusLabel.getStyleClass().add("error-message");
                saveButton.setDisable(true);
                return;
            }
            if (selectedArtist == null) {
                statusLabel.setText("Sélectionnez un artiste.");
                statusLabel.getStyleClass().add("error-message");
                saveButton.setDisable(true);
                return;
            }
            if (priceText == null || priceText.isBlank()) {
                statusLabel.setText("Le prix est obligatoire.");
                statusLabel.getStyleClass().add("error-message");
                saveButton.setDisable(true);
                return;
            }
            try {
                double price = Double.parseDouble(priceText);
                if (price < 0) {
                    statusLabel.setText("Le prix ne peut pas être négatif.");
                    statusLabel.getStyleClass().add("error-message");
                    saveButton.setDisable(true);
                    return;
                }
            } catch (NumberFormatException ex) {
                statusLabel.setText("Le prix doit être un nombre valide.");
                statusLabel.getStyleClass().add("error-message");
                saveButton.setDisable(true);
                return;
            }
            statusLabel.setText("Prêt à enregistrer.");
            statusLabel.getStyleClass().add("success-message");
            saveButton.setDisable(false);
        };

        titleField.textProperty().addListener((obs, oldValue, newValue) -> validate.run());
        priceField.textProperty().addListener((obs, oldValue, newValue) -> validate.run());
        artistCombo.valueProperty().addListener((obs, oldValue, newValue) -> validate.run());
        statusCombo.valueProperty().addListener((obs, oldValue, newValue) -> validate.run());
        validate.run();

        if (artwork != null) {
            titleField.setText(artwork.getTitle());
            yearField.setText(String.valueOf(artwork.getCreationYear()));
            typeCombo.setValue(artwork.getDiscipline());
            priceField.setText(String.valueOf(artwork.getPrice()));
            artistCombo.setValue(artwork.getArtist());
            statusCombo.setValue(artwork.getStatus());
        }

        typeCombo.setOnAction(e -> {
            Discipline selected = typeCombo.getValue();
            if (selected != null && "Autre".equals(selected.getName())) {
                TextInputDialog dialog = new TextInputDialog();
                dialog.setTitle("Nouvelle discipline");
                dialog.setHeaderText("Entrez le nom de la nouvelle discipline");
                dialog.setContentText("Nom:");
                dialog.showAndWait().ifPresent(name -> {
                    if (!name.trim().isEmpty()) {
                        Discipline newDiscipline = new Discipline(name.trim());
                        // Ajouter à la DB
                        com.project.artconnect.service.DisciplineService disciplineService = com.project.artconnect.util.ServiceProvider.getDisciplineService();
                        disciplineService.addDiscipline(newDiscipline);
                        // Mettre à jour la liste
                        typeCombo.getItems().add(newDiscipline);
                        typeCombo.setValue(newDiscipline);
                    } else {
                        typeCombo.setValue(null);
                    }
                });
            }
        });

        getDialogPane().setContent(grid);

        setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                Artwork result = (artwork == null) ? new Artwork() : artwork;
                result.setTitle(titleField.getText());
                try {
                    result.setCreationYear(Integer.parseInt(yearField.getText()));
                } catch (NumberFormatException ex) {
                    result.setCreationYear(null);
                }
                try {
                    result.setPrice(Double.parseDouble(priceField.getText()));
                } catch (NumberFormatException ex) {
                    result.setPrice(0.0);
                }
                result.setArtist(artistCombo.getValue());
                result.setStatus(statusCombo.getValue());
                Discipline selectedDiscipline = typeCombo.getValue();
                if (selectedDiscipline != null && "Autre".equals(selectedDiscipline.getName())) {
                    result.setDiscipline(null);
                } else {
                    result.setDiscipline(selectedDiscipline);
                }
                return result;
            }
            return null;
        });
    }
}
