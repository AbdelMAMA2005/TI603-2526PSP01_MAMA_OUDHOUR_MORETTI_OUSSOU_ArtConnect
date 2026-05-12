package com.project.artconnect.ui;

import java.util.List;
import java.util.stream.Collectors;

import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Discipline;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

public class ArtistDialog extends Dialog<Artist> {

    public ArtistDialog(Artist artist, List<Discipline> allDisciplines) {
        setTitle(artist == null ? "Ajouter un artiste" : "Modifier l'artiste");
        setHeaderText("Veuillez saisir les informations de l'artiste.");

        ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField();
        nameField.setPromptText("Nom");
        TextArea bioField = new TextArea();
        bioField.setPromptText("Bio");
        bioField.setPrefRowCount(3);
        TextField yearField = new TextField();
        yearField.setPromptText("Année de naissance");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        TextField cityField = new TextField();
        cityField.setPromptText("Ville");
        
        ListView<String> disciplineList = new ListView<>();
        disciplineList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        disciplineList.setPrefHeight(100);
        allDisciplines.forEach(d -> disciplineList.getItems().add(d.getName()));

        grid.add(new Label("Nom:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Bio:"), 0, 1);
        grid.add(bioField, 1, 1);
        grid.add(new Label("Année:"), 0, 2);
        grid.add(yearField, 1, 2);
        grid.add(new Label("Email:"), 0, 3);
        grid.add(emailField, 1, 3);
        grid.add(new Label("Ville:"), 0, 4);
        grid.add(cityField, 1, 4);
        grid.add(new Label("Disciplines:"), 0, 5);
        grid.add(disciplineList, 1, 5);

        Label validationLabel = new Label();
        validationLabel.getStyleClass().add("status-label");
        validationLabel.setWrapText(true);
        grid.add(validationLabel, 0, 6, 2, 1);

        Node saveButton = getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        Runnable validate = () -> {
            String name = nameField.getText();
            String email = emailField.getText();
            validationLabel.getStyleClass().removeAll("error-message", "success-message");

            if (name == null || name.isBlank()) {
                validationLabel.setText("Le nom de l'artiste est obligatoire.");
                validationLabel.getStyleClass().add("error-message");
                saveButton.setDisable(true);
                return;
            }
            if (email == null || email.isBlank() || !email.contains("@")) {
                validationLabel.setText("Email invalide. Veuillez saisir une adresse valide.");
                validationLabel.getStyleClass().add("error-message");
                saveButton.setDisable(true);
                return;
            }
            validationLabel.setText("Prêt à enregistrer.");
            validationLabel.getStyleClass().add("success-message");
            saveButton.setDisable(false);
        };

        nameField.textProperty().addListener((obs, oldValue, newValue) -> validate.run());
        emailField.textProperty().addListener((obs, oldValue, newValue) -> validate.run());
        cityField.textProperty().addListener((obs, oldValue, newValue) -> validate.run());
        validate.run();

        if (artist != null) {
            nameField.setText(artist.getName());
            bioField.setText(artist.getBio());
            yearField.setText(artist.getBirthYear() != null ? artist.getBirthYear().toString() : "");
            emailField.setText(artist.getContactEmail());
            cityField.setText(artist.getCity());
            
            List<String> artistDisciplines = artist.getDisciplines().stream()
                    .map(Discipline::getName)
                    .collect(Collectors.toList());
            artistDisciplines.forEach(d -> disciplineList.getSelectionModel().select(d));
        }

        getDialogPane().setContent(grid);

        setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                Artist result = (artist == null) ? new Artist() : artist;
                result.setName(nameField.getText());
                result.setBio(bioField.getText());
                try {
                    result.setBirthYear(Integer.parseInt(yearField.getText()));
                } catch (NumberFormatException e) {
                    result.setBirthYear(null);
                }
                result.setContactEmail(emailField.getText());
                result.setCity(cityField.getText());
                
                List<Discipline> selected = disciplineList.getSelectionModel().getSelectedItems().stream()
                        .map(Discipline::new)
                        .collect(Collectors.toList());
                result.setDisciplines(selected);
                
                return result;
            }
            return null;
        });
    }
}
