package com.project.artconnect.ui;

import java.time.LocalDate;

import com.project.artconnect.model.Exhibition;
import com.project.artconnect.model.Role;
import com.project.artconnect.model.User;
import com.project.artconnect.service.ExhibitionService;
import com.project.artconnect.util.PermissionUtil;
import com.project.artconnect.util.ServiceProvider;
import com.project.artconnect.util.SessionManager;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class ExhibitionController {
    @FXML
    private TableView<Exhibition> exhibitionTable;
    @FXML
    private TableColumn<Exhibition, String> titleColumn;
    @FXML
    private TableColumn<Exhibition, String> themeColumn;
    @FXML
    private TableColumn<Exhibition, LocalDate> startColumn;
    @FXML
    private TableColumn<Exhibition, LocalDate> endColumn;
    @FXML
    private TableColumn<Exhibition, String> galleryColumn;
    @FXML
    private TextField searchField;

    @FXML
    private Button addButton;
    @FXML
    private Button updateButton;
    @FXML
    private Button deleteButton;

    private final ExhibitionService exhibitionService = ServiceProvider.getExhibitionService();
    private final com.project.artconnect.service.GalleryService galleryService = ServiceProvider.getGalleryService();

    @FXML
    public void initialize() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        themeColumn.setCellValueFactory(new PropertyValueFactory<>("theme"));
        startColumn.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        endColumn.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        galleryColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getGallery() != null ? cellData.getValue().getGallery().getName() : "Unknown"));

        refreshTable();

        // Disable buttons for ARTIST role
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null && currentUser.getRole() == Role.ARTIST) {
            addButton.setDisable(true);
            updateButton.setDisable(true);
            deleteButton.setDisable(true);
        }
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText();
        exhibitionTable.setItems(FXCollections.observableArrayList(exhibitionService.searchExhibitions(query)));
    }

    @FXML
    private void handleReset() {
        searchField.clear();
        refreshTable();
    }

    @FXML
    private void handleAdd() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null || !PermissionUtil.canManageExhibitions(currentUser.getRole())) {
            showPermissionDeniedAlert();
            return;
        }
        ExhibitionDialog dialog = new ExhibitionDialog(null, galleryService.getAllGalleries());
        dialog.showAndWait().ifPresent(newExhibition -> {
            exhibitionService.saveExhibition(newExhibition);
            refreshTable();
        });
    }

    @FXML
    private void handleUpdate() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null || !PermissionUtil.canManageExhibitions(currentUser.getRole())) {
            showPermissionDeniedAlert();
            return;
        }
        Exhibition selected = exhibitionTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            ExhibitionDialog dialog = new ExhibitionDialog(selected, galleryService.getAllGalleries());
            dialog.showAndWait().ifPresent(updatedExhibition -> {
                exhibitionService.updateExhibition(updatedExhibition);
                refreshTable();
            });
        } else {
            showNoSelectionAlert();
        }
    }

    private void showNoSelectionAlert() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Aucune sélection");
        alert.setHeaderText(null);
        alert.setContentText("Veuillez sélectionner un élément à modifier.");
        alert.showAndWait();
    }

    private void showPermissionDeniedAlert() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Permission refusée");
        alert.setHeaderText(null);
        alert.setContentText("Vous n'avez pas les permissions nécessaires pour effectuer cette action.");
        alert.showAndWait();
    }


    @FXML
    private void handleDelete() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null || !PermissionUtil.canDelete(currentUser.getRole())) {
            showPermissionDeniedAlert();
            return;
        }
        Exhibition selected = exhibitionTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Supprimer l'exposition");
            alert.setHeaderText("Êtes-vous sûr de vouloir supprimer " + selected.getTitle() + " ?");
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    exhibitionService.deleteExhibition(selected.getTitle());
                    refreshTable();
                }
            });
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aucune sélection");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez sélectionner une exposition à supprimer.");
            alert.showAndWait();
        }
    }

    private void refreshTable() {
        exhibitionTable.setItems(FXCollections.observableArrayList(exhibitionService.getAllExhibitions()));
    }
}
