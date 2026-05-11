package com.project.artconnect.ui;

import com.project.artconnect.model.Exhibition;
import com.project.artconnect.service.ExhibitionService;
import com.project.artconnect.util.ServiceProvider;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;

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
        ExhibitionDialog dialog = new ExhibitionDialog(null, galleryService.getAllGalleries());
        dialog.showAndWait().ifPresent(newExhibition -> {
            exhibitionService.saveExhibition(newExhibition);
            refreshTable();
        });
    }

    @FXML
    private void handleUpdate() {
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


    @FXML
    private void handleDelete() {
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
