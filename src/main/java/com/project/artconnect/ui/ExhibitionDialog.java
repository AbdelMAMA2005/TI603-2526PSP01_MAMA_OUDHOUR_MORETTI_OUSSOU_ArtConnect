package com.project.artconnect.ui;

import com.project.artconnect.model.Exhibition;
import com.project.artconnect.model.Gallery;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.util.List;

public class ExhibitionDialog extends Dialog<Exhibition> {

    public ExhibitionDialog(Exhibition exhibition, List<Gallery> allGalleries) {
        setTitle(exhibition == null ? "Ajouter une exposition" : "Modifier l'exposition");
        setHeaderText("Veuillez saisir les informations de l'exposition.");

        ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField titleField = new TextField();
        titleField.setPromptText("Titre");
        TextField themeField = new TextField();
        themeField.setPromptText("Thème");
        
        DatePicker startDatePicker = new DatePicker();
        DatePicker endDatePicker = new DatePicker();
        
        ComboBox<Gallery> galleryCombo = new ComboBox<>();
        galleryCombo.getItems().addAll(allGalleries);
        galleryCombo.setPromptText("Sélectionner la galerie");

        grid.add(new Label("Titre:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Thème:"), 0, 1);
        grid.add(themeField, 1, 1);
        grid.add(new Label("Date début:"), 0, 2);
        grid.add(startDatePicker, 1, 2);
        grid.add(new Label("Date fin:"), 0, 3);
        grid.add(endDatePicker, 1, 3);
        grid.add(new Label("Galerie:"), 0, 4);
        grid.add(galleryCombo, 1, 4);

        if (exhibition != null) {
            titleField.setText(exhibition.getTitle());
            themeField.setText(exhibition.getTheme());
            startDatePicker.setValue(exhibition.getStartDate());
            endDatePicker.setValue(exhibition.getEndDate());
            galleryCombo.setValue(exhibition.getGallery());
        }

        getDialogPane().setContent(grid);

        setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                Exhibition result = (exhibition == null) ? new Exhibition() : exhibition;
                result.setTitle(titleField.getText());
                result.setTheme(themeField.getText());
                result.setStartDate(startDatePicker.getValue());
                result.setEndDate(endDatePicker.getValue());
                result.setGallery(galleryCombo.getValue());
                return result;
            }
            return null;
        });
    }
}
