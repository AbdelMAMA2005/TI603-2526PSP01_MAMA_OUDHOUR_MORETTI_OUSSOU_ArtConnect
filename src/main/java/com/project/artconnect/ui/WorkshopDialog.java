package com.project.artconnect.ui;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Workshop;

import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

public class WorkshopDialog extends Dialog<Workshop> {

    public WorkshopDialog(Workshop workshop, List<Artist> allArtists) {
        setTitle(workshop == null ? "Ajouter un atelier" : "Modifier l'atelier");
        setHeaderText("Veuillez saisir les informations de l'atelier.");

        ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField titleField = new TextField();
        titleField.setPromptText("Titre");
        
        DatePicker datePicker = new DatePicker();
        TextField timeField = new TextField();
        timeField.setPromptText("HH:mm");
        
        ComboBox<Artist> instructorCombo = new ComboBox<>();
        instructorCombo.getItems().addAll(allArtists);
        instructorCombo.setPromptText("Sélectionner l'instructeur");

        // If only one artist, select it and disable
        if (allArtists.size() == 1) {
            instructorCombo.setValue(allArtists.get(0));
            instructorCombo.setDisable(true);
        }

        TextField priceField = new TextField();
        priceField.setPromptText("Prix");
        
        TextField levelField = new TextField();
        levelField.setPromptText("Niveau");

        grid.add(new Label("Titre:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Date:"), 0, 1);
        grid.add(datePicker, 1, 1);
        grid.add(new Label("Heure:"), 0, 2);
        grid.add(timeField, 1, 2);
        grid.add(new Label("Instructeur:"), 0, 3);
        grid.add(instructorCombo, 1, 3);
        grid.add(new Label("Prix:"), 0, 4);
        grid.add(priceField, 1, 4);
        grid.add(new Label("Niveau:"), 0, 5);
        grid.add(levelField, 1, 5);

        if (workshop != null) {
            titleField.setText(workshop.getTitle());
            if (workshop.getDate() != null) {
                datePicker.setValue(workshop.getDate().toLocalDate());
                timeField.setText(workshop.getDate().toLocalTime().toString());
            }
            instructorCombo.setValue(workshop.getInstructor());
            priceField.setText(String.valueOf(workshop.getPrice()));
            levelField.setText(workshop.getLevel());
        }

        getDialogPane().setContent(grid);

        setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                Workshop result = (workshop == null) ? new Workshop() : workshop;
                result.setTitle(titleField.getText());
                
                if (datePicker.getValue() != null) {
                    LocalTime time = LocalTime.MIDNIGHT;
                    try {
                        time = LocalTime.parse(timeField.getText());
                    } catch (Exception e) {}
                    result.setDate(LocalDateTime.of(datePicker.getValue(), time));
                }
                
                result.setInstructor(instructorCombo.getValue());
                try {
                    result.setPrice(Double.parseDouble(priceField.getText()));
                } catch (NumberFormatException e) {
                    result.setPrice(0.0);
                }
                result.setLevel(levelField.getText());
                return result;
            }
            return null;
        });
    }
}
