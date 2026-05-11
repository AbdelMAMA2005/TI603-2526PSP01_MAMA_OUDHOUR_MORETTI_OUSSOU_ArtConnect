package com.project.artconnect.ui;

import com.project.artconnect.model.CommunityMember;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class CommunityMemberDialog extends Dialog<CommunityMember> {

    public CommunityMemberDialog(CommunityMember member) {
        setTitle(member == null ? "Ajouter un membre" : "Modifier le membre");
        setHeaderText("Veuillez saisir les informations du membre.");

        ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField();
        nameField.setPromptText("Nom");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        TextField cityField = new TextField();
        cityField.setPromptText("Ville");

        grid.add(new Label("Nom:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Ville:"), 0, 2);
        grid.add(cityField, 1, 2);

        if (member != null) {
            nameField.setText(member.getName());
            emailField.setText(member.getEmail());
            cityField.setText(member.getCity());
        }

        getDialogPane().setContent(grid);

        setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                CommunityMember result = (member == null) ? new CommunityMember() : member;
                result.setName(nameField.getText());
                result.setEmail(emailField.getText());
                result.setCity(cityField.getText());
                return result;
            }
            return null;
        });
    }
}
