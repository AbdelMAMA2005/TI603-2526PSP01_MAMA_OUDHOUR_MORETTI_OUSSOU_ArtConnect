package com.project.artconnect.ui;

import com.project.artconnect.model.Gallery;

import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

public class GalleryDialog extends Dialog<Gallery> {

    public GalleryDialog(Gallery gallery) {
        setTitle(gallery == null ? "Ajouter une galerie" : "Modifier la galerie");
        setHeaderText("Veuillez saisir les informations de la galerie.");

        ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField();
        nameField.setPromptText("Nom");
        TextField addressField = new TextField();
        addressField.setPromptText("Adresse");
        TextField ratingField = new TextField();
        ratingField.setPromptText("Note (0.0 - 5.0)");

        grid.add(new Label("Nom:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Adresse:"), 0, 1);
        grid.add(addressField, 1, 1);
        grid.add(new Label("Note:"), 0, 2);
        grid.add(ratingField, 1, 2);

        if (gallery != null) {
            nameField.setText(gallery.getName());
            nameField.setDisable(true);
            addressField.setText(gallery.getAddress());
            ratingField.setText(String.valueOf(gallery.getRating()));
        }

        getDialogPane().setContent(grid);

        setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                Gallery result = (gallery == null) ? new Gallery() : gallery;
                result.setName(nameField.getText());
                result.setAddress(addressField.getText());
                try {
                    result.setRating(Double.parseDouble(ratingField.getText()));
                } catch (NumberFormatException e) {
                    result.setRating(0.0);
                }
                return result;
            }
            return null;
        });
    }
}
