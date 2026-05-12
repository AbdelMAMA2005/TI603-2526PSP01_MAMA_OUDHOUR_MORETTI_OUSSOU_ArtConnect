package com.project.artconnect.ui;

import java.util.List;

import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Artwork;
import com.project.artconnect.model.Role;
import com.project.artconnect.model.User;
import com.project.artconnect.service.ArtworkService;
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

    private final ArtworkService artworkService = ServiceProvider.getArtworkService();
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
        ArtworkDialog dialog = new ArtworkDialog(null, availableArtists);
        dialog.showAndWait().ifPresent(newArtwork -> {
            artworkService.createArtwork(newArtwork);
            refreshTable();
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
            // Check if the selected artwork's artist is in the available artists
            if (availableArtists.contains(selected.getArtist()) || currentUser.getRole() == Role.ADMIN) {
                ArtworkDialog dialog = new ArtworkDialog(selected, availableArtists);
                dialog.showAndWait().ifPresent(updatedArtwork -> {
                    artworkService.updateArtwork(updatedArtwork);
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
