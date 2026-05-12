package com.project.artconnect.ui;

import com.project.artconnect.model.Role;
import com.project.artconnect.model.User;
import com.project.artconnect.util.SessionManager;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class MainController {
    @FXML
    private TabPane mainTabPane;

    @FXML
    private Label connectedAsLabel;

    @FXML
    private Label modeLabel;

    @FXML
    private Tab discoverTab;

    @FXML
    private Tab artistsTab;

    @FXML
    private Tab artworksTab;

    @FXML
    private Tab galleriesTab;

    @FXML
    private Tab exhibitionsTab;

    @FXML
    private Tab workshopsTab;

    @FXML
    private Tab communityTab;

    private java.util.List<Tab> allTabs;

    @FXML
    public void initialize() {
        User currentUser = SessionManager.getCurrentUser();
        Role effectiveRole = Role.MEMBER;
        if (currentUser != null) {
            effectiveRole = currentUser.getRole();
            connectedAsLabel.setText("Connecté en tant que : " + currentUser.getUsername());
        } else {
            connectedAsLabel.setText("Connecté en tant que : invité");
        }

        allTabs = java.util.List.of(
                discoverTab,
                artistsTab,
                artworksTab,
                galleriesTab,
                exhibitionsTab,
                workshopsTab,
                communityTab);
        updateInterfaceForRole(effectiveRole);
    }

    private void updateInterfaceForRole(Role role) {
        modeLabel.setText("Mode: " + role.name());
        mainTabPane.getTabs().setAll(getTabsForRole(role));
    }

    private java.util.List<Tab> getTabsForRole(Role role) {
        switch (role) {
            case ADMIN:
                return allTabs;
            case ARTIST:
                return java.util.List.of(discoverTab, artistsTab, artworksTab, exhibitionsTab, workshopsTab);
            case MEMBER:
                return java.util.List.of(discoverTab, artworksTab, galleriesTab, exhibitionsTab, communityTab);
            default:
                return java.util.List.of(discoverTab);
        }
    }

    @FXML
    private void handleLogout() {
        SessionManager.clear();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/project/artconnect/ui/LoginView.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) mainTabPane.getScene().getWindow();
            Scene scene = new Scene(root, 600, 400);
            scene.getStylesheets().add(getClass().getResource("/com/project/artconnect/ui/style.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("ArtConnect Pro - Connexion");
        } catch (Exception e) {
            System.err.println("Erreur lors de la déconnexion : " + e.getMessage());
            Platform.exit();
        }
    }

    @FXML
    private void handleExit() {
        Platform.exit();
    }

    @FXML
    private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, "ArtConnect Pro v1.0\n\nAide et informations :\n- ADMIN : accès complet\n- ARTIST : gestion de vos œuvres, workshops et expositions\n- MEMBER : consultation et interaction communautaire\n\nPour toute question, consultez la documentation ou contactez l'administrateur.", ButtonType.OK);
        alert.setTitle("À propos");
        alert.setHeaderText("ArtConnect Pro - Aide");
        alert.showAndWait();
    }
}
