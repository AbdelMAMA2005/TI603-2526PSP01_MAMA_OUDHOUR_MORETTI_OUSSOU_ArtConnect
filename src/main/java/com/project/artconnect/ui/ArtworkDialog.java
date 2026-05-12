package com.project.artconnect.ui;

import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Artwork;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.util.List;

public class ArtworkDialog extends Dialog<Artwork> {

    public ArtworkDialog(Artwork artwork, List<Artist> allArtists) {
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
        TextField typeField = new TextField();
        typeField.setPromptText("Type (Peinture, Sculpture, etc.)");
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
        grid.add(typeField, 1, 2);
        grid.add(new Label("Prix:"), 0, 3);
        grid.add(priceField, 1, 3);
        grid.add(new Label("Artiste:"), 0, 4);
        grid.add(artistCombo, 1, 4);
        grid.add(new Label("Statut:"), 0, 5);
        grid.add(statusCombo, 1, 5);

        if (artwork != null) {
            titleField.setText(artwork.getTitle());
            yearField.setText(String.valueOf(artwork.getCreationYear()));
            typeField.setText(artwork.getType());
            priceField.setText(String.valueOf(artwork.getPrice()));
            artistCombo.setValue(artwork.getArtist());
            statusCombo.setValue(artwork.getStatus());
        }

        getDialogPane().setContent(grid);

        setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                Artwork result = (artwork == null) ? new Artwork() : artwork;
                result.setTitle(titleField.getText());
                try {
                    result.setCreationYear(Integer.parseInt(yearField.getText()));
                    result.setPrice(Double.parseDouble(priceField.getText()));
                } catch (NumberFormatException e) {
                    // Default values or error handling
                }
                result.setType(typeField.getText());
                result.setArtist(artistCombo.getValue());
                result.setStatus(statusCombo.getValue());
                return result;
            }
            return null;
        });
    }
}
