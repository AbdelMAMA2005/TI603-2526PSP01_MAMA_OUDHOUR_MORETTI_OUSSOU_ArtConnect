package com.project.artconnect.ui;

import com.project.artconnect.model.CommunityMember;
import com.project.artconnect.model.User;
import com.project.artconnect.service.CommunityService;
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

public class CommunityController {
    @FXML
    private TableView<CommunityMember> memberTable;
    @FXML
    private TableColumn<CommunityMember, String> nameColumn;
    @FXML
    private TableColumn<CommunityMember, String> emailColumn;
    @FXML
    private TableColumn<CommunityMember, String> cityColumn;
    @FXML
    private TextField searchField;

    private final CommunityService communityService = ServiceProvider.getCommunityService();

    @FXML
    public void initialize() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        cityColumn.setCellValueFactory(new PropertyValueFactory<>("city"));

        refreshTable();
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText();
        memberTable.setItems(FXCollections.observableArrayList(communityService.searchMembers(query)));
    }

    @FXML
    private void handleReset() {
        searchField.clear();
        refreshTable();
    }

    @FXML
    private void handleAdd() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null || !PermissionUtil.canManageUsers(currentUser.getRole())) {
            showPermissionDeniedAlert();
            return;
        }
        CommunityMemberDialog dialog = new CommunityMemberDialog(null);
        dialog.showAndWait().ifPresent(newMember -> {
            communityService.saveMember(newMember);
            refreshTable();
        });
    }

    @FXML
    private void handleUpdate() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null || !PermissionUtil.canManageUsers(currentUser.getRole())) {
            showPermissionDeniedAlert();
            return;
        }
        CommunityMember selected = memberTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            CommunityMemberDialog dialog = new CommunityMemberDialog(selected);
            dialog.showAndWait().ifPresent(updatedMember -> {
                communityService.updateMember(updatedMember);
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
        CommunityMember selected = memberTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Supprimer le membre");
            alert.setHeaderText("Êtes-vous sûr de vouloir supprimer " + selected.getName() + " ?");
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    communityService.deleteMember(selected.getEmail());
                    refreshTable();
                }
            });
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aucune sélection");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez sélectionner un membre à supprimer.");
            alert.showAndWait();
        }
    }

    private void refreshTable() {
        memberTable.setItems(FXCollections.observableArrayList(communityService.getAllMembers()));
    }
}
