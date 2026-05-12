package com.project.artconnect.ui;

import java.time.LocalDateTime;
import java.util.List;

import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Role;
import com.project.artconnect.model.User;
import com.project.artconnect.model.Workshop;
import com.project.artconnect.service.WorkshopService;
import com.project.artconnect.util.PermissionUtil;
import com.project.artconnect.util.ServiceProvider;
import com.project.artconnect.util.SessionManager;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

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
        workshopTable.setItems(FXCollections.observableArrayList(searchVisibleWorkshops(query)));
    }

    @FXML
    private void handleReset() {
        searchField.clear();
        refreshTable();
    }

    private java.util.List<Workshop> searchVisibleWorkshops(String query) {
        String normalizedQuery = query == null ? "" : query.toLowerCase();
        return getVisibleWorkshops().stream()
                .filter(workshop -> workshop.getTitle() != null && workshop.getTitle().toLowerCase().contains(normalizedQuery)
                        || workshop.getLevel() != null && workshop.getLevel().toLowerCase().contains(normalizedQuery)
                        || workshop.getInstructor() != null && workshop.getInstructor().getName() != null && workshop.getInstructor().getName().toLowerCase().contains(normalizedQuery))
                .collect(java.util.stream.Collectors.toList());
    }

    private java.util.List<Workshop> getVisibleWorkshops() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null && currentUser.getRole() == Role.ARTIST) {
            String artistEmail = currentUser.getEmail();
            return workshopService.getAllWorkshops().stream()
                    .filter(workshop -> workshop.getInstructor() != null && workshop.getInstructor().getContactEmail() != null
                            && workshop.getInstructor().getContactEmail().equals(artistEmail))
                    .collect(java.util.stream.Collectors.toList());
        }
        return workshopService.getAllWorkshops();
    }

    @FXML
    private void handleAdd() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null || !PermissionUtil.canManageWorkshops(currentUser.getRole())) {
            showPermissionDeniedAlert();
            return;
        }
        List<Artist> availableArtists = getAvailableArtistsForUser(currentUser);
        WorkshopDialog dialog = new WorkshopDialog(null, availableArtists);
        dialog.showAndWait().ifPresent(newWorkshop -> {
            workshopService.saveWorkshop(newWorkshop);
            refreshTable();
        });
    }

    @FXML
    private void handleUpdate() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null || !PermissionUtil.canManageWorkshops(currentUser.getRole())) {
            showPermissionDeniedAlert();
            return;
        }
        Workshop selected = workshopTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            List<Artist> availableArtists = getAvailableArtistsForUser(currentUser);
            // Check if the selected workshop's instructor is in the available artists
            if (availableArtists.contains(selected.getInstructor()) || currentUser.getRole() == Role.ADMIN) {
                WorkshopDialog dialog = new WorkshopDialog(selected, availableArtists);
                dialog.showAndWait().ifPresent(updatedWorkshop -> {
                    workshopService.updateWorkshop(updatedWorkshop);
                    refreshTable();
                });
            } else {
                showPermissionDeniedAlert();
            }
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
        workshopTable.setItems(FXCollections.observableArrayList(getVisibleWorkshops()));
    }

    private java.util.List<Artist> getAvailableArtistsForUser(User user) {
        if (user.getRole() == Role.ADMIN) {
            return artistService.getAllArtists();
        } else if (user.getRole() == Role.ARTIST) {
            // Find artist with matching email
            return artistService.getAllArtists().stream()
                    .filter(artist -> artist.getContactEmail() != null && artist.getContactEmail().equals(user.getEmail()))
                    .collect(java.util.stream.Collectors.toList());
        } else {
            return java.util.Collections.emptyList();
        }
    }
}
