package com.project.artconnect.ui;

import java.util.List;

import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Artwork;
import com.project.artconnect.model.Discipline;
import com.project.artconnect.model.Role;
import com.project.artconnect.model.User;
import com.project.artconnect.service.ArtworkService;
import com.project.artconnect.service.DisciplineService;
import com.project.artconnect.util.PermissionUtil;
import com.project.artconnect.util.ServiceProvider;
import com.project.artconnect.util.SessionManager;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class ArtworkController {
    @FXML
    private TableView<Artwork> artworkTable;
    @FXML
    private TableColumn<Artwork, String> titleColumn;
    @FXML
    private TableColumn<Artwork, String> artistColumn;
    @FXML
    private TableColumn<Artwork, String> typeColumn;
    @FXML
    private TableColumn<Artwork, Double> priceColumn;
    @FXML
    private TableColumn<Artwork, String> statusColumn;
    @FXML
    private TextField searchField;
    @FXML
    private Label statusLabel;
    @FXML
    private Button addButton;
    @FXML
    private Button updateButton;
    @FXML
    private Button deleteButton;

    private final ArtworkService artworkService = ServiceProvider.getArtworkService();
    private DisciplineService disciplineService = ServiceProvider.getDisciplineService();
    private final com.project.artconnect.service.ArtistService artistService = ServiceProvider.getArtistService();

    @FXML
    public void initialize() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        artistColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getArtist() != null ? cellData.getValue().getArtist().getName() : "Unknown"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Disable buttons based on permissions
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            Role role = currentUser.getRole();
            addButton.setDisable(!PermissionUtil.canEditArtwork(role));
            updateButton.setDisable(!PermissionUtil.canEditArtwork(role));
            deleteButton.setDisable(role != Role.ADMIN && role != Role.ARTIST);
        } else {
            addButton.setDisable(true);
            updateButton.setDisable(true);
            deleteButton.setDisable(true);
        }

        refreshTable();
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText();
        artworkTable.setItems(FXCollections.observableArrayList(searchVisibleArtworks(query)));
    }

    @FXML
    private void handleReset() {
        searchField.clear();
        refreshTable();
    }

    private java.util.List<Artwork> searchVisibleArtworks(String query) {
        String normalizedQuery = query == null ? "" : query.toLowerCase();
        return getVisibleArtworks().stream()
                .filter(artwork -> artwork.getTitle() != null && artwork.getTitle().toLowerCase().contains(normalizedQuery)
                        || artwork.getType() != null && artwork.getType().toLowerCase().contains(normalizedQuery)
                        || artwork.getArtist() != null && artwork.getArtist().getName() != null && artwork.getArtist().getName().toLowerCase().contains(normalizedQuery))
                .collect(java.util.stream.Collectors.toList());
    }

    private java.util.List<Artwork> getVisibleArtworks() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null && currentUser.getRole() == Role.ARTIST) {
            String artistEmail = currentUser.getEmail();
            return artworkService.getAllArtworks().stream()
                    .filter(artwork -> artwork.getArtist() != null && artwork.getArtist().getContactEmail() != null
                            && artwork.getArtist().getContactEmail().equals(artistEmail))
                    .collect(java.util.stream.Collectors.toList());
        }
        return artworkService.getAllArtworks();
    }

    @FXML
    private void handleAdd() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null || !PermissionUtil.canEditArtwork(currentUser.getRole())) {
            showPermissionDeniedAlert();
            return;
        }
        List<Artist> availableArtists = getAvailableArtistsForUser(currentUser);
        List<Discipline> allDisciplines = disciplineService.getAllDisciplines();
        ArtworkDialog dialog = new ArtworkDialog(null, availableArtists, allDisciplines);
        dialog.showAndWait().ifPresent(newArtwork -> {
            try {
                artworkService.createArtwork(newArtwork);
                refreshTable();
                showStatus(true, "Œuvre ajoutée avec succès.");
            } catch (Exception e) {
                showStatus(false, e.getMessage());
            }
        });
    }

    @FXML
    private void handleUpdate() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null || !PermissionUtil.canEditArtwork(currentUser.getRole())) {
            showPermissionDeniedAlert();
            return;
        }
        Artwork selected = artworkTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            List<Artist> availableArtists = getAvailableArtistsForUser(currentUser);
            // For artists, allow editing their own artworks (those they can see)
            // For admins, allow editing any artwork
            if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.ARTIST) {
                List<Discipline> allDisciplines = disciplineService.getAllDisciplines();
                ArtworkDialog dialog = new ArtworkDialog(selected, availableArtists, allDisciplines);
                dialog.showAndWait().ifPresent(updatedArtwork -> {
                    try {
                        artworkService.updateArtwork(updatedArtwork);
                        refreshTable();
                        showStatus(true, "Œuvre mise à jour avec succès.");
                    } catch (Exception e) {
                        showStatus(false, e.getMessage());
                    }
                });
            } else {
                showPermissionDeniedAlert();
            }
        } else {
            showNoSelectionAlert();
        }
    }

    private void showNoSelectionAlert() {
        String message = "Veuillez sélectionner un élément à modifier.";
        showStatus(false, message);
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Aucune sélection");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showPermissionDeniedAlert() {
        String message = "Vous n'avez pas les permissions nécessaires pour effectuer cette action.";
        showStatus(false, message);
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Permission refusée");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showStatus(boolean success, String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
            statusLabel.getStyleClass().removeAll("error-message", "success-message");
            statusLabel.getStyleClass().add(success ? "success-message" : "error-message");
        }
    }


    @FXML
    private void handleDelete() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) {
            showPermissionDeniedAlert();
            return;
        }
        // Allow admins to delete any artwork, artists to delete their own artworks
        if (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.ARTIST) {
            showPermissionDeniedAlert();
            return;
        }
        Artwork selected = artworkTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Supprimer l'œuvre");
            alert.setHeaderText("Êtes-vous sûr de vouloir supprimer " + selected.getTitle() + " ?");
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    artworkService.deleteArtwork(selected.getTitle());
                    refreshTable();
                }
            });
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aucune sélection");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez sélectionner une œuvre à supprimer.");
            alert.showAndWait();
        }
    }

    private void refreshTable() {
        artworkTable.setItems(FXCollections.observableArrayList(getVisibleArtworks()));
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
