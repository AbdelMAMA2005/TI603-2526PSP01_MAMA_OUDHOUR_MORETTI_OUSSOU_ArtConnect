package com.project.artconnect.ui;

import com.project.artconnect.model.Workshop;
import com.project.artconnect.service.WorkshopService;
import com.project.artconnect.util.ServiceProvider;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDateTime;

public class WorkshopController {
    @FXML
    private TableView<Workshop> workshopTable;
    @FXML
    private TableColumn<Workshop, String> titleColumn;
    @FXML
    private TableColumn<Workshop, String> instructorColumn;
    @FXML
    private TableColumn<Workshop, LocalDateTime> dateColumn;
    @FXML
    private TableColumn<Workshop, Double> priceColumn;
    @FXML
    private TableColumn<Workshop, String> levelColumn;
    @FXML
    private TextField searchField;

    private final WorkshopService workshopService = ServiceProvider.getWorkshopService();
    private final com.project.artconnect.service.ArtistService artistService = ServiceProvider.getArtistService();

    @FXML
    public void initialize() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        instructorColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getInstructor() != null ? cellData.getValue().getInstructor().getName() : "Unknown"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        levelColumn.setCellValueFactory(new PropertyValueFactory<>("level"));

        refreshTable();
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText();
        workshopTable.setItems(FXCollections.observableArrayList(workshopService.searchWorkshops(query)));
    }

    @FXML
    private void handleReset() {
        searchField.clear();
        refreshTable();
    }

    @FXML
    private void handleAdd() {
        WorkshopDialog dialog = new WorkshopDialog(null, artistService.getAllArtists());
        dialog.showAndWait().ifPresent(newWorkshop -> {
            workshopService.saveWorkshop(newWorkshop);
            refreshTable();
        });
    }

    @FXML
    private void handleUpdate() {
        Workshop selected = workshopTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            WorkshopDialog dialog = new WorkshopDialog(selected, artistService.getAllArtists());
            dialog.showAndWait().ifPresent(updatedWorkshop -> {
                workshopService.updateWorkshop(updatedWorkshop);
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
        Workshop selected = workshopTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Supprimer l'atelier");
            alert.setHeaderText("Êtes-vous sûr de vouloir supprimer " + selected.getTitle() + " ?");
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    workshopService.deleteWorkshop(selected.getTitle());
                    refreshTable();
                }
            });
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aucune sélection");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez sélectionner un atelier à supprimer.");
            alert.showAndWait();
        }
    }

    private void refreshTable() {
        workshopTable.setItems(FXCollections.observableArrayList(workshopService.getAllWorkshops()));
    }
}
