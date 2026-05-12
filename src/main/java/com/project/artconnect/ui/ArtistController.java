package com.project.artconnect.ui;

import java.util.stream.Collectors;

import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Artwork;
import com.project.artconnect.model.Discipline;
import com.project.artconnect.model.Role;
import com.project.artconnect.model.User;
import com.project.artconnect.service.ArtistService;
import com.project.artconnect.service.ArtworkService;
import com.project.artconnect.util.PermissionUtil;
import com.project.artconnect.util.ServiceProvider;
import com.project.artconnect.util.SessionManager;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class ArtistController {
    @FXML
    private TableView<Artist> artistTable;
    @FXML
    private TableColumn<Artist, String> nameColumn;
    @FXML
    private TableColumn<Artist, String> bioColumn;
    @FXML
    private TableColumn<Artist, String> cityColumn;
    @FXML
    private TableColumn<Artist, String> emailColumn;
    @FXML
    private TableColumn<Artist, Integer> yearColumn;
    @FXML
    private TableColumn<Artist, String> disciplinesColumn;
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> disciplineFilter;
    @FXML
    private Label statusLabel;
    
    @FXML
    private Button addButton;
    @FXML
    private Button updateButton;
    @FXML
    private Button deleteButton;
    
    @FXML
    private Label artworksLabel;
    @FXML
    private TableView<Artwork> artworkTable;
    @FXML
    private TableColumn<Artwork, String> artTitleColumn;
    @FXML
    private TableColumn<Artwork, String> artTypeColumn;
    @FXML
    private TableColumn<Artwork, Double> artPriceColumn;
    @FXML
    private TableColumn<Artwork, String> artStatusColumn;

    private final ArtistService artistService = ServiceProvider.getArtistService();
    private final ArtworkService artworkService = ServiceProvider.getArtworkService();

    @FXML
    public void initialize() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        bioColumn.setCellValueFactory(new PropertyValueFactory<>("bio"));
        cityColumn.setCellValueFactory(new PropertyValueFactory<>("city"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("contactEmail"));
        yearColumn.setCellValueFactory(new PropertyValueFactory<>("birthYear"));

        disciplinesColumn.setCellValueFactory(cellData -> {
            String disciplines = cellData.getValue().getDisciplines().stream()
                    .map(Discipline::getName)
                    .collect(Collectors.joining(", "));
            return new javafx.beans.property.SimpleStringProperty(disciplines);
        });

        // Artwork table setup
        artTitleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        artTypeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        artPriceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        artStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Selection listener
        artistTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                updateArtworksForArtist(newSelection);
            } else {
                artworkTable.setItems(FXCollections.observableArrayList());
                artworksLabel.setText("Artworks by Selected Artist");
            }
        });

        // Populate discipline filter
        refreshDisciplineFilter();

        refreshTable();

        // Disable buttons based on permissions
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            Role role = currentUser.getRole();
            addButton.setDisable(!PermissionUtil.canManageUsers(role));
            updateButton.setDisable(!PermissionUtil.canManageUsers(role)); // Disable update for ARTIST
            deleteButton.setDisable(!PermissionUtil.canDelete(role));
        } else {
            addButton.setDisable(true);
            updateButton.setDisable(true);
            deleteButton.setDisable(true);
        }
    }

    private void refreshDisciplineFilter() {
        disciplineFilter.getItems().clear();
        disciplineFilter.getItems().add("All");
        artistService.getAllDisciplines().forEach(d -> disciplineFilter.getItems().add(d.getName()));
        if (!disciplineFilter.getItems().contains(disciplineFilter.getValue())) {
            disciplineFilter.setValue("All");
        }
    }

    private void updateArtworksForArtist(Artist artist) {
        artworksLabel.setText("Artworks by " + artist.getName());
        artworkTable.setItems(FXCollections.observableArrayList(artworkService.getArtworksByArtist(artist)));
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText();
        String discipline = disciplineFilter.getValue();
        if ("All".equals(discipline))
            discipline = null;

        artistTable.setItems(FXCollections.observableArrayList(
                artistService.searchArtists(query, discipline, null)));
    }

    @FXML
    private void handleReset() {
        searchField.clear();
        disciplineFilter.setValue("All");
        refreshTable();
    }

    @FXML
    private void handleAdd() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null || !PermissionUtil.canManageUsers(currentUser.getRole())) {
            showPermissionDeniedAlert();
            return;
        }
        ArtistDialog dialog = new ArtistDialog(null, artistService.getAllDisciplines());
        dialog.showAndWait().ifPresent(newArtist -> {
            try {
                artistService.createArtist(newArtist);
                refreshTable();
                showStatus(true, "Artiste ajouté avec succès.");
            } catch (Exception e) {
                showStatus(false, e.getMessage());
            }
        });
    }

    @FXML
    private void handleUpdate() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null || !PermissionUtil.canViewAllArtists(currentUser.getRole())) {
            showPermissionDeniedAlert();
            return;
        }
        Artist selected = artistTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            ArtistDialog dialog = new ArtistDialog(selected, artistService.getAllDisciplines());
            dialog.showAndWait().ifPresent(updatedArtist -> {
                try {
                    artistService.updateArtist(updatedArtist);
                    refreshTable();
                    updateArtworksForArtist(updatedArtist);
                    showStatus(true, "Artiste mis à jour avec succès.");
                } catch (Exception e) {
                    showStatus(false, e.getMessage());
                }
            });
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
        if (currentUser == null || !PermissionUtil.canDelete(currentUser.getRole())) {
            showPermissionDeniedAlert();
            return;
        }

        Artist selected = artistTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Supprimer l'artiste");
            alert.setHeaderText("Êtes-vous sûr de vouloir supprimer " + selected.getName() + " ?");
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    artistService.deleteArtist(selected.getName());
                    refreshTable();
                }
            });
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aucune sélection");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez sélectionner un artiste à supprimer.");
            alert.showAndWait();
        }
    }

    private void refreshTable() {
        artistTable.setItems(FXCollections.observableArrayList(artistService.getAllArtists()));
    }
}
