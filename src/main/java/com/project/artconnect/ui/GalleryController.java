package com.project.artconnect.ui;

import com.project.artconnect.model.Gallery;
import com.project.artconnect.service.GalleryService;
import com.project.artconnect.util.ServiceProvider;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class GalleryController {
    @FXML
    private TableView<Gallery> galleryTable;
    @FXML
    private TableColumn<Gallery, String> nameColumn;
    @FXML
    private TableColumn<Gallery, String> addressColumn;
    @FXML
    private TableColumn<Gallery, Double> ratingColumn;
    @FXML
    private TextField searchField;

    private final GalleryService galleryService = ServiceProvider.getGalleryService();

    @FXML
    public void initialize() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));
        ratingColumn.setCellValueFactory(new PropertyValueFactory<>("rating"));

        refreshTable();
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText();
        galleryTable.setItems(FXCollections.observableArrayList(galleryService.searchGalleries(query)));
    }

    @FXML
    private void handleReset() {
        searchField.clear();
        refreshTable();
    }

    @FXML
    private void handleAdd() {
        GalleryDialog dialog = new GalleryDialog(null);
        dialog.showAndWait().ifPresent(newGallery -> {
            galleryService.saveGallery(newGallery);
            refreshTable();
        });
    }

    @FXML
    private void handleUpdate() {
        Gallery selected = galleryTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            GalleryDialog dialog = new GalleryDialog(selected);
            dialog.showAndWait().ifPresent(updatedGallery -> {
                galleryService.updateGallery(updatedGallery);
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
        Gallery selected = galleryTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Supprimer la galerie");
            alert.setHeaderText("Êtes-vous sûr de vouloir supprimer " + selected.getName() + " ?");
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    galleryService.deleteGallery(selected.getName());
                    refreshTable();
                }
            });
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aucune sélection");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez sélectionner une galerie à supprimer.");
            alert.showAndWait();
        }
    }

    private void refreshTable() {
        galleryTable.setItems(FXCollections.observableArrayList(galleryService.getAllGalleries()));
    }
}
