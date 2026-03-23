package model;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent; // ActionEvent için eklendi
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader; // FXML Loader için eklendi
import javafx.scene.Node; // Olay kaynağından sahneye erişmek için
import javafx.scene.Parent; // FXML yükleme sonucu için
import javafx.scene.Scene; // Yeni sahne oluşturmak için
import javafx.stage.Stage; // Yeni pencere (Stage) oluşturmak için

import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import util.DBUtil;

import java.io.IOException; // FXML yükleme hataları için
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class MemberDashboardController {

    @FXML private Label lblWelcomeMessage;
    @FXML private Label lblMembershipStatus;
    @FXML private Label lblExpiryDate;
    @FXML private Label lblMembershipType;
    @FXML private Label lblNextSessionInfo;

    @FXML private TableView<Membership> tblMyMemberships;
    @FXML private TableColumn<Membership, LocalDate> colMyMembershipStartDate;
    @FXML private TableColumn<Membership, LocalDate> colMyMembershipEndDate;
    @FXML private TableColumn<Membership, String> colMyMembershipTypeFromList; // Member modelindeki üyelik tipi
    @FXML private TableColumn<Membership, String> colMyMembershipStatusFromList;

    @FXML private TableView<WorkoutSession> tblMySessions;
    @FXML private TableColumn<WorkoutSession, LocalDate> colMySessionDate;
    @FXML private TableColumn<WorkoutSession, LocalTime> colMySessionTime;
    @FXML private TableColumn<WorkoutSession, String> colMySessionTrainer; // Trainer adı
    @FXML private TableColumn<WorkoutSession, String> colMySessionPlan; // Plan açıklaması
    @FXML private TableColumn<WorkoutSession, String> colMySessionStatus;

    @FXML private TextField txtProfileName;
    @FXML private TextField txtProfileEmail;
    @FXML private TextField txtProfilePhone;
    @FXML private TextField txtProfileAddress;
    @FXML private Button btnUpdateProfile;

    // Logout butonu için FXML bağlantısı (Eğer FXML'e buton eklediysen)
    @FXML private Button btnLogout;


    @FXML private TabPane memberTabPane;
    @FXML private VBox rootVBoxMemberDashboard; // Kök VBox'a fx:id eklediysek

    private int loggedInMemberId;
    private String loggedInUsername; // Giriş yapılan kullanıcı adı
    private String loggedInMemberFullName; // Üyenin tam adı
    private Member loggedInMemberFullDetails;

    private MemberDAO memberDAO;
    private MembershipDAO membershipDAO;
    private WorkoutSessionDAO workoutSessionDAO;

    private boolean initialDataLoaded = false;


    public void initData(int memberId, String loginUsername, String memberFullName) {
        this.loggedInMemberId = memberId;
        this.loggedInUsername = loginUsername;
        this.loggedInMemberFullName = memberFullName;

        // Karşılama mesajında giriş yapılan kullanıcı adını kullan
        if (lblWelcomeMessage != null) {
            lblWelcomeMessage.setText("Hello, " + this.loggedInUsername + "!");
        }

        // Tam üye detaylarını yükle (Profil sekmesi için gerekli)
        loadFullMemberDetails();

        // Sekme görünür olduğunda veri yüklemek için listener
        // Eğer dashboard açıldığında My Overview sekmesi default görünürse,
        // Platform.runLater içinde ilk yüklemeyi yaparız.
        if (memberTabPane != null && memberTabPane.getScene() != null) {
            // Sahne zaten hazırsa ve ilk yükleme yapılmadıysa hemen yükle
            if (!initialDataLoaded && loggedInMemberId > 0) {
                System.out.println("MemberDashboard scene is ready, performing initial data load for Overview tab.");
                loadOverviewTabData();
                initialDataLoaded = true;
            }
        } else if (memberTabPane != null) {
            // Sahne hazır değilse, hazır olunca yüklemek için listener ekle
            memberTabPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
                if (newScene != null && !initialDataLoaded && loggedInMemberId > 0) { // ID set edildiğinden emin ol
                    System.out.println("MemberDashboard scene became available, performing initial data load for Overview tab.");
                    loadOverviewTabData();
                    initialDataLoaded = true;
                }
            });
        } else { // Fallback if tabPane is null or not ready
            // Çok nadir bir durum veya FXML'de fx:id hatası olabilir.
            // Platform.runLater içinde yüklemeyi dene.
            Platform.runLater(() -> {
                if (!initialDataLoaded && loggedInMemberId > 0) { // Ensure ID is set
                    System.out.println("MemberDashboard attempting initial load via Platform.runLater as tabPane is not ready.");
                    loadOverviewTabData();
                    initialDataLoaded = true;
                }
            });
        }
    }

    @FXML
    public void initialize() {
        memberDAO = new MemberDAO();
        membershipDAO = new MembershipDAO();
        workoutSessionDAO = new WorkoutSessionDAO();

        setupMyMembershipsTable();
        setupMySessionsTable();

        if (btnUpdateProfile != null) { // Null kontrolü eklendi
            btnUpdateProfile.setOnAction(e -> handleUpdateProfile());
        }

        // Logout butonu action handler
        if (btnLogout != null) { // Butonun FXML'de tanımlı olduğundan emin ol
            btnLogout.setOnAction(this::handleLogout); // Metod referansı
        }


        if (memberTabPane != null) {
            memberTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
                if (newTab != null) {
                    System.out.println("Selected tab: " + newTab.getText());
                    // Veri yükleme metodlarını çağırmadan önce loggedInMemberId'nin set edildiğinden emin ol (initData çağrılmış olmalı)
                    if (loggedInMemberId > 0) {
                        // Sekme isimlerine göre veri yükle
                        switch (newTab.getText()) {
                            case "My Overview":
                                loadOverviewTabData();
                                break;
                            case "My Memberships":
                                loadMyMembershipsData();
                                break;
                            case "My Sessions":
                                loadMySessionsData();
                                break;
                            case "My Profile":
                                // loadFullMemberDetails initData'da veya Profile sekmesine ilk geçildiğinde çağrılıyor
                                // Formu doldurmak yeterli olabilir
                                populateProfileForm();
                                break;
                            default:
                                // Bilinmeyen sekme
                                break;
                        }
                    } else {
                        System.err.println("loggedInMemberId not set when changing tabs in MemberDashboardController.");
                    }
                }
            });
        }
    }

    private void loadFullMemberDetails() {
        if (loggedInMemberId > 0) {
            try {
                // MemberDAO getMemberById metodu PasswordHash dahil tüm bilgileri çekmeli
                this.loggedInMemberFullDetails = memberDAO.getMemberById(loggedInMemberId);
                if (this.loggedInMemberFullDetails != null) {
                    // Eğer initData'da tam ad gelmediyse veya boşsa, DAO'dan geleni kullan
                    if (this.loggedInMemberFullName == null || this.loggedInMemberFullName.isEmpty()) {
                        this.loggedInMemberFullName = this.loggedInMemberFullDetails.getName();
                        if (lblWelcomeMessage != null) {
                            lblWelcomeMessage.setText("Hello, " + this.loggedInMemberFullDetails.getUsername() + "!"); // Veya tam ad
                        }
                    }
                    // Eğer "My Profile" sekmesi aktifse formu doldur (initial load için)
                    if (memberTabPane != null && memberTabPane.getSelectionModel().getSelectedItem() != null &&
                            memberTabPane.getSelectionModel().getSelectedItem().getText().equals("My Profile")) {
                        populateProfileForm();
                    }
                } else {
                    System.err.println("Could not load full details for member ID: " + loggedInMemberId);
                    showAlert(Alert.AlertType.ERROR, "Data Error", "Could not load your full profile details.");
                }
            } catch (Exception e) {
                e.printStackTrace();
                System.err.println("Error loading full member details: " + e.getMessage());
                showAlert(Alert.AlertType.ERROR, "Database Error", "Error loading your profile details: " + e.getMessage());
            }
        }
    }

    private void loadOverviewTabData() {
        if (loggedInMemberId <= 0) {
            System.err.println("loggedInMemberId not set for loadOverviewTabData.");
            return;
        }
        // Üyelik detaylarını yükle (En son ve aktif/süresi dolmamış olanı tercih edilebilir)
        String sqlMembership = "SELECT TOP 1 m.MembershipType, ms.Status, ms.EndDate FROM Membership ms " +
                "JOIN Member m ON ms.MemberID = m.MemberID " +
                "WHERE ms.MemberID = ? ORDER BY ms.EndDate DESC"; // En son biten

        // Aktif üyeliği tercih etmek için:
        // String sqlMembershipActive = "SELECT TOP 1 m.MembershipType, ms.Status, ms.EndDate FROM Membership ms " +
        //         "JOIN Member m ON ms.MemberID = m.MemberID " +
        //         "WHERE ms.MemberID = ? AND ms.Status = 'Active' ORDER BY ms.EndDate DESC";


        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlMembership)) { // veya sqlMembershipActive
            pstmt.setInt(1, loggedInMemberId);
            ResultSet rs = pstmt.executeQuery();
            if (lblMembershipStatus != null && lblExpiryDate != null && lblMembershipType != null) { // Null kontrolleri
                if (rs.next()) {
                    lblMembershipStatus.setText("Current Status: " + rs.getString("Status"));
                    lblExpiryDate.setText("Expires on: " + (rs.getDate("EndDate") != null ? rs.getDate("EndDate").toLocalDate().format(DateTimeFormatter.ISO_DATE) : "-"));
                    lblMembershipType.setText("Type: " + rs.getString("MembershipType"));
                } else {
                    lblMembershipStatus.setText("Status: No active membership found.");
                    lblExpiryDate.setText("Expires on: -");
                    lblMembershipType.setText("Type: -");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("SQL Error loading overview membership data: " + e.getMessage());
            if (lblMembershipStatus != null) lblMembershipStatus.setText("Status: Error loading details.");
            if (lblExpiryDate != null) lblExpiryDate.setText("Expires on: Error");
            if (lblMembershipType != null) lblMembershipType.setText("Type: Error");
        }

        // Sıradaki seansı yükle (Bugünden sonraki en yakın Scheduled seans)
        String sqlSession = "SELECT TOP 1 SessionDate, SessionTime, WorkoutPlan FROM WorkoutSession " +
                "WHERE MemberID = ? AND Status = 'Scheduled' AND SessionDate >= ? " +
                "ORDER BY SessionDate ASC, SessionTime ASC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlSession)) {
            pstmt.setInt(1, loggedInMemberId);
            pstmt.setObject(2, LocalDate.now());
            ResultSet rs = pstmt.executeQuery();
            if (lblNextSessionInfo != null) { // Null kontrolü
                if (rs.next()) {
                    LocalDate date = rs.getDate("SessionDate").toLocalDate();
                    LocalTime time = rs.getTime("SessionTime").toLocalTime();
                    String plan = rs.getString("WorkoutPlan"); // WorkoutPlanDescription değil, kolon adı WorkoutPlan
                    lblNextSessionInfo.setText(date.format(DateTimeFormatter.ISO_DATE) + " at " + time.format(DateTimeFormatter.ofPattern("HH:mm")) + " - Plan: " + (plan != null ? plan : "N/A"));
                } else {
                    lblNextSessionInfo.setText("No upcoming sessions.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("SQL Error loading overview session data: " + e.getMessage());
            if (lblNextSessionInfo != null) lblNextSessionInfo.setText("Error loading next session.");
        }
        System.out.println("Overview tab data loaded.");
    }

    private void setupMyMembershipsTable() {
        if (colMyMembershipStartDate == null) {
            System.err.println("Membership TableColumns not injected in MemberDashboardController.");
            return; // FXML'den yüklenmediyse metodu sonlandır
        }
        colMyMembershipStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        colMyMembershipEndDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        // colMyMembershipTypeFromList -> Member modelindeki üyelik tipini Membership nesnesine eklediysen bunu kullan
        colMyMembershipTypeFromList.setCellValueFactory(new PropertyValueFactory<>("memberMembershipType")); // Membership modelindeki Member'ın asıl üyelik tipi
        // Eğer Membership modelinde sadece "Membership" tablosundaki Status alanını göstereceksen:
        // colMyMembershipStatusFromList.setCellValueFactory(new PropertyValueFactory<>("status")); // Membership tablosundaki Status

        // Düzeltme: Membership modelinde zaten status alanı var, bu kolon Membership tablosunun statusunu göstermeli.
        colMyMembershipStatusFromList.setCellValueFactory(new PropertyValueFactory<>("status"));
        System.out.println("My Memberships Table columns setup complete.");
    }

    private void loadMyMembershipsData() {
        if (loggedInMemberId <= 0) {
            System.err.println("loggedInMemberId not set for loadMyMembershipsData.");
            return;
        }
        if (tblMyMemberships == null) {
            System.err.println("tblMyMemberships not injected in MemberDashboardController.");
            return;
        }
        System.out.println("Loading memberships for member ID: " + loggedInMemberId);
        ObservableList<Membership> memberMemberships = membershipDAO.getMembershipsByMemberId(loggedInMemberId);
        tblMyMemberships.setItems(memberMemberships);
        System.out.println("My Memberships data loaded. Total: " + (memberMemberships != null ? memberMemberships.size() : 0));
    }

    private void setupMySessionsTable() {
        if (colMySessionDate == null) {
            System.err.println("Session TableColumns not injected in MemberDashboardController.");
            return; // FXML'den yüklenmediyse metodu sonlandır
        }
        colMySessionDate.setCellValueFactory(new PropertyValueFactory<>("sessionDate"));
        colMySessionTime.setCellValueFactory(new PropertyValueFactory<>("sessionTime"));
        // Trainer adı ve Plan açıklaması için WorkoutSession modelindeki alanları kullan
        colMySessionTrainer.setCellValueFactory(new PropertyValueFactory<>("trainerName")); // WorkoutSession modelinde trainerName olmalı
        colMySessionPlan.setCellValueFactory(new PropertyValueFactory<>("workoutPlanDescription")); // WorkoutSession modelinde workoutPlanDescription olmalı
        colMySessionStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        System.out.println("My Sessions Table columns setup complete.");
    }

    private void loadMySessionsData() {
        if (loggedInMemberId <= 0) {
            System.err.println("loggedInMemberId not set for loadMySessionsData.");
            return;
        }
        if (tblMySessions == null) {
            System.err.println("tblMySessions not injected in MemberDashboardController.");
            return;
        }
        System.out.println("Loading sessions for member ID: " + loggedInMemberId);
        ObservableList<WorkoutSession> memberSessions = workoutSessionDAO.getSessionsByMemberId(loggedInMemberId);
        tblMySessions.setItems(memberSessions);
        System.out.println("My Sessions data loaded. Total: " + (memberSessions != null ? memberSessions.size() : 0));
    }

    private void populateProfileForm() {
        if (loggedInMemberFullDetails != null) {
            if (txtProfileName != null) txtProfileName.setText(loggedInMemberFullDetails.getName());
            if (txtProfileEmail != null) txtProfileEmail.setText(loggedInMemberFullDetails.getEmail());
            if (txtProfilePhone != null) txtProfilePhone.setText(loggedInMemberFullDetails.getPhone());
            if (txtProfileAddress != null) txtProfileAddress.setText(loggedInMemberFullDetails.getAddress());
            // Username ve PasswordHash profil formunda gösterilmez
        } else if (loggedInMemberFullName != null && txtProfileName != null) {
            // Tam detaylar yüklenmediyse sadece adı göster (fallback)
            txtProfileName.setText(loggedInMemberFullName);
        } else {
            System.err.println("loggedInMemberFullDetails is null, cannot populate profile form.");
            // Belki alanları temizle
            if (txtProfileName != null) txtProfileName.clear();
            if (txtProfileEmail != null) txtProfileEmail.clear();
            if (txtProfilePhone != null) txtProfilePhone.clear();
            if (txtProfileAddress != null) txtProfileAddress.clear();
        }
        System.out.println("Profile form populated.");
    }

    private void handleUpdateProfile() {
        if (loggedInMemberFullDetails == null) {
            showAlert(Alert.AlertType.ERROR, "Error", "Member details not loaded. Cannot update.");
            return;
        }
        // Null kontrolleri eklendi
        String email = (txtProfileEmail != null) ? txtProfileEmail.getText().trim() : loggedInMemberFullDetails.getEmail();
        String phone = (txtProfilePhone != null) ? txtProfilePhone.getText().trim() : loggedInMemberFullDetails.getPhone();
        String address = (txtProfileAddress != null) ? txtProfileAddress.getText().trim() : loggedInMemberFullDetails.getAddress();

        if (email.isEmpty() || phone.isEmpty() || address.isEmpty()) { // Address de boş bırakılamaz varsayalım
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Email, Phone, and Address cannot be empty.");
            return;
        }

        // Sadece güncellenebilir alanları set et
        loggedInMemberFullDetails.setEmail(email);
        loggedInMemberFullDetails.setPhone(phone);
        loggedInMemberFullDetails.setAddress(address);

        try {
            // MemberDAO'da updateMemberProfile metodu sadece bu 3 alanı güncelliyor.
            memberDAO.updateMemberProfile(loggedInMemberFullDetails);
            showAlert(Alert.AlertType.INFORMATION, "Success", "Profile updated successfully!");
            // Güncellenen bilgileri tekrar yüklemeye gerek yok, zaten nesne güncellendi.
            // loadFullMemberDetails(); // Tekrar yükleyebiliriz ama gerekli değil.
            populateProfileForm(); // Formu yeniden doldur (opsiyonel, zaten güncel)
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("SQL Error updating member profile: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to update profile: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Unexpected Error updating member profile: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "An unexpected error occurred during profile update: " + e.getMessage());
        }
        System.out.println("Update profile handler finished.");
    }

    // Hata/Bilgi mesajları için yardımcı metod
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Çıkış Yap metodu
    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            // 1. Mevcut dashboard penceresini kapat
            Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            currentStage.close();

            // 2. Login ekranını yeniden yükle
            // Login FXML yolunuzun doğru olduğundan emin olun: src/main/resources/fxml/Login.fxml
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
            Parent root = loader.load();

            // 3. Yeni bir Login penceresi aç
            Stage loginStage = new Stage();
            loginStage.setTitle("Gym Management Login");
            loginStage.setScene(new Scene(root));
            loginStage.show();

        } catch (IOException e) {
            e.printStackTrace();
            // Çıkış yaparken hata olursa kullanıcıya bilgi verilebilir
            showAlert(Alert.AlertType.ERROR, "Logout Error", "An error occurred during logout: " + e.getMessage());
        }
    }
}