package model;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDate;

public class MembershipsController {

    @FXML private VBox rootVBoxMemberships;
    @FXML private TableView<Membership> tblMemberships;
    @FXML private TableColumn<Membership, Integer> colMembershipID;
    @FXML private TableColumn<Membership, String> colMemberName;
    @FXML private TableColumn<Membership, String> colMemberOriginalType; // Üyenin asıl üyelik tipini göstermek için
    @FXML private TableColumn<Membership, LocalDate> colStartDate;
    @FXML private TableColumn<Membership, LocalDate> colEndDate;
    @FXML private TableColumn<Membership, String> colMembershipStatus;

    @FXML private ComboBox<Member> comboSelectMember;
    @FXML private DatePicker dateMembershipStart;
    @FXML private DatePicker dateMembershipEnd;
    @FXML private ComboBox<String> comboMembershipStatus;

    @FXML private Button btnAddMembership;
    @FXML private Button btnUpdateMembership;
    @FXML private Button btnDeleteMembership;
    @FXML private Label lblMembershipReport;

    private MembershipDAO membershipDAO;
    private MemberDAO memberDAO;

    private boolean initialDataLoaded = false;

    @FXML
    public void initialize() {
        membershipDAO = new MembershipDAO();
        memberDAO = new MemberDAO();

        setupTableColumns();

        if (rootVBoxMemberships != null) {
            rootVBoxMemberships.visibleProperty().addListener((obs, oldIsVisible, newIsVisible) -> {
                if (newIsVisible) {
                    System.out.println("Memberships tab became visible, reloading data.");
                    refreshAllDataForTab();
                }
            });
            Platform.runLater(() -> {
                if (rootVBoxMemberships.isVisible() && !initialDataLoaded) {
                    System.out.println("Memberships tab is already visible after FXML load, performing initial data load.");
                    refreshAllDataForTab();
                }
            });
        } else {
            System.out.println("rootVBoxMemberships is null in initialize for Memberships tab, loading data directly.");
            refreshAllDataForTab();
        }

        tblMemberships.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        populateForm(newSelection);
                    } else {
                        clearForm();
                    }
                });

        btnAddMembership.setOnAction(e -> handleAddMembership());
        btnUpdateMembership.setOnAction(e -> handleUpdateMembership());
        btnDeleteMembership.setOnAction(e -> handleDeleteMembership());
    }

    private void refreshAllDataForTab() {
        loadMemberComboBox();
        loadMembershipData();
        generateMembershipReport();
        initialDataLoaded = true;
    }

    private void setupTableColumns() {
        colMembershipID.setCellValueFactory(new PropertyValueFactory<>("membershipID"));
        colMemberName.setCellValueFactory(new PropertyValueFactory<>("memberName"));
        colMemberOriginalType.setCellValueFactory(new PropertyValueFactory<>("memberMembershipType")); // Membership modelindeki yeni alana bağlanır
        colStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        colEndDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        colMembershipStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void loadMemberComboBox() {
        Member selectedMember = comboSelectMember.getValue();
        ObservableList<Member> members = memberDAO.getAllMembers();
        comboSelectMember.setItems(members);
        if(selectedMember != null && members != null){
            members.stream()
                    .filter(m -> m != null && m.getMemberID() == selectedMember.getMemberID())
                    .findFirst()
                    .ifPresent(comboSelectMember::setValue);
        }

        comboSelectMember.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Member item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.getName() == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " (ID: " + item.getMemberID() + ")");
                }
            }
        });
        comboSelectMember.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Member item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.getName() == null) {
                    setText(null);
                } else {
                    setText(item.getName());
                }
            }
        });
    }

    private void loadMembershipData() {
        ObservableList<Membership> memberships = membershipDAO.getAllMemberships();
        tblMemberships.setItems(memberships);
        System.out.println("Membership data loaded. Total memberships: " + (memberships != null ? memberships.size() : 0));
    }

    private void populateForm(Membership membership) {
        boolean memberFound = false;
        if (comboSelectMember.getItems() != null) {
            for (Member member : comboSelectMember.getItems()) {
                if (member != null && member.getMemberID() == membership.getMemberID()) {
                    comboSelectMember.setValue(member);
                    memberFound = true;
                    break;
                }
            }
        }
        if(!memberFound) comboSelectMember.getSelectionModel().clearSelection();

        dateMembershipStart.setValue(membership.getStartDate());
        dateMembershipEnd.setValue(membership.getEndDate());
        comboMembershipStatus.setValue(membership.getStatus());
    }

    private void clearForm() {
        comboSelectMember.getSelectionModel().clearSelection();
        dateMembershipStart.setValue(null);
        dateMembershipEnd.setValue(null);
        comboMembershipStatus.getSelectionModel().clearSelection();
        tblMemberships.getSelectionModel().clearSelection();
    }

    private void handleAddMembership() {
        Member selectedMember = comboSelectMember.getValue();
        LocalDate startDate = dateMembershipStart.getValue();
        LocalDate endDate = dateMembershipEnd.getValue();
        String status = comboMembershipStatus.getValue();

        if (selectedMember == null || startDate == null || endDate == null || status == null) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill in all fields.");
            return;
        }
        if (endDate.isBefore(startDate)) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "End date cannot be before start date.");
            return;
        }

        Membership newMembership = new Membership(
                selectedMember.getMemberID(),
                startDate,
                endDate,
                status
        );

        try {
            membershipDAO.addMembership(newMembership);
            showAlert(Alert.AlertType.INFORMATION, "Success", "Membership added successfully.");
            refreshAllDataForTab();
            clearForm();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to add membership: " + e.getMessage());
        }
    }

    private void handleUpdateMembership() {
        Membership selectedMembership = tblMemberships.getSelectionModel().getSelectedItem();
        if (selectedMembership == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a membership to update.");
            return;
        }

        Member selectedMemberInForm = comboSelectMember.getValue();
        LocalDate startDate = dateMembershipStart.getValue();
        LocalDate endDate = dateMembershipEnd.getValue();
        String status = comboMembershipStatus.getValue();

        if (selectedMemberInForm == null || startDate == null || endDate == null || status == null) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill in all fields.");
            return;
        }
        if (endDate.isBefore(startDate)) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "End date cannot be before start date.");
            return;
        }

        selectedMembership.setMemberID(selectedMemberInForm.getMemberID());
        selectedMembership.setStartDate(startDate);
        selectedMembership.setEndDate(endDate);
        selectedMembership.setStatus(status);
        selectedMembership.setMemberName(selectedMemberInForm.getName());
        // Eğer Membership modelinde memberMembershipType alanı varsa ve güncelleniyorsa:
        // selectedMembership.setMemberMembershipType(selectedMemberInForm.getMembershipType()); // Member'dan gelen asıl tipi

        try {
            membershipDAO.updateMembership(selectedMembership);
            showAlert(Alert.AlertType.INFORMATION, "Success", "Membership updated successfully.");
            refreshAllDataForTab();
            clearForm();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to update membership: " + e.getMessage());
        }
    }

    private void handleDeleteMembership() {
        Membership selectedMembership = tblMemberships.getSelectionModel().getSelectedItem();
        if (selectedMembership == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a membership to delete.");
            return;
        }

        Alert confirmationDialog = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete this membership for " + selectedMembership.getMemberName() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmationDialog.setTitle("Confirm Deletion");
        confirmationDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try {
                    membershipDAO.deleteMembership(selectedMembership.getMembershipID());
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Membership deleted successfully.");
                    refreshAllDataForTab();
                    clearForm();
                } catch (SQLException e) {
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to delete membership: " + e.getMessage());
                }
            }
        });
    }

    private void generateMembershipReport() {
        int activeCount = membershipDAO.getActiveMembershipCount();
        int expiredCount = membershipDAO.getExpiredMembershipCount();
        lblMembershipReport.setText(String.format("Report: Active Memberships: %d, Expired Memberships: %d", activeCount, expiredCount));
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
