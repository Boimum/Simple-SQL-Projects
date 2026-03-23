package model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import util.DBUtil;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class AdminDashboardController {

    // --- Members Tab controls ---
    @FXML private TableView<Member> tblMembers;
    @FXML private TableColumn<Member, Integer> colMemberId;
    @FXML private TableColumn<Member, String> colMemberFirst; // "Full Name" olarak kullanılacak
    @FXML private TableColumn<Member, String> colMemberEmail;
    @FXML private TableColumn<Member, String> colMemberMembership; // MembershipType gösterecek
    // FXML'de username sütunu varsa
    // @FXML private TableColumn<Member, String> colMemberUsername;


    @FXML private TextField txtMemberFirst;
    @FXML private TextField txtMemberLast;
    @FXML private TextField txtMemberEmail;
    @FXML private DatePicker dateMemberJoin;
    @FXML private DatePicker dateMemberExpire;
    @FXML private ComboBox<String> comboMemberMembership;

    @FXML private TextField txtMemberPhone;
    @FXML private DatePicker dateMemberDOB; // Bu alan NULL olmamalı
    @FXML private TextField txtMemberAddress;
    @FXML private TextField txtMemberUsername;
    @FXML private PasswordField txtMemberPassword; // Admin member şifresini doğrudan yönetiyorsa

    @FXML private Button btnAddMember, btnUpdateMember, btnDeleteMember;

    // --- Reports Tab controls ---
    @FXML private TextArea txtReports;
    @FXML private Button btnGenerateReports;

    // Logout menü öğesi için FXML bağlantısı - ARTIK YOK
    // @FXML private MenuItem menuLogout;


    private ObservableList<String> membershipTypes = FXCollections.observableArrayList("Gold", "Silver", "Bronze", "Standard");


    public void initialize() {
        setupMemberTableColumns();
        loadMembershipTypesIntoCombo();
        loadMemberData(); // Bu metod artık tüm üye bilgilerini çekecek

        tblMembers.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> populateMemberForm(newValue)); // Bu metod tüm form alanlarını dolduracak
        btnAddMember.setOnAction(e -> addMember());
        btnUpdateMember.setOnAction(e -> updateMember()); // Bu metod NULL kontrollerini yapacak
        btnDeleteMember.setOnAction(e -> deleteMember());
        btnGenerateReports.setOnAction(e -> generateReports());

        // Logout menü öğesi action handler - ARTIK YOK VE BAĞLAYICI SATIR SİLİNDİ
        // if (menuLogout != null) {
        //      menuLogout.setOnAction(this::handleLogout); // BU SATIR SİLİNDİ
        // }
    }

    private void setupMemberTableColumns() {
        colMemberId.setCellValueFactory(new PropertyValueFactory<>("memberID"));
        colMemberFirst.setText("Full Name");
        colMemberFirst.setCellValueFactory(new PropertyValueFactory<>("name"));
        colMemberEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colMemberMembership.setText("Membership Type");
        colMemberMembership.setCellValueFactory(new PropertyValueFactory<>("membershipType"));
        // FXML'de username sütunu varsa ValueFactory ekle:
        // if (colMemberUsername != null) { colMemberUsername.setCellValueFactory(new PropertyValueFactory<>("username")); }
    }

    private void loadMembershipTypesIntoCombo() {
        comboMemberMembership.setItems(membershipTypes);
    }

    private void loadMemberData() {
        ObservableList<Member> members = FXCollections.observableArrayList();
        // Artık TÜM sütunları çekiyoruz, böylece Member nesnesi tam olarak doldurulabilir.
        // Login için Username ve PasswordHash de çekilmeli (LoginController'da yapılıyor, burada listeleme için PasswordHash genelde çekilmez)
        String sql = "SELECT MemberID, Name, Email, Phone, DOB, Address, MembershipType, JoinDate, ExpiryDate, Username FROM Member"; // PasswordHash çekilmiyor

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                // Tarih alanlarını null kontrolü yaparak alıyoruz
                LocalDate dob = rs.getDate("DOB") != null ? rs.getDate("DOB").toLocalDate() : null;
                LocalDate joinDate = rs.getDate("JoinDate") != null ? rs.getDate("JoinDate").toLocalDate() : null;
                LocalDate expiryDate = rs.getDate("ExpiryDate") != null ? rs.getDate("ExpiryDate").toLocalDate() : null;

                // Member constructor'ına (passwordHash olmayan 10 parametreli) alanları gönderiyoruz.
                members.add(new Member( // Burası Member'ın 10 parametreli constructor'ını çağırıyor olmalıydı.
                        rs.getInt("MemberID"),
                        rs.getString("Name"),
                        rs.getString("Email"),
                        rs.getString("Phone"),
                        dob,
                        rs.getString("Address"),
                        rs.getString("MembershipType"),
                        joinDate,
                        expiryDate,
                        rs.getString("Username")
                        // PasswordHash bu constructor'da kullanılmaz/geçilmez.
                ));
            }
            tblMembers.setItems(members);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load member data: " + e.getMessage());
        }
    }

    private void populateMemberForm(Member member) {
        if (member != null) {
            String fullName = member.getName();
            String firstName = "";
            String lastName = "";
            if (fullName != null) {
                int lastSpaceIndex = fullName.lastIndexOf(' ');
                if (lastSpaceIndex > 0 && (lastSpaceIndex + 1 < fullName.length())) {
                    firstName = fullName.substring(0, lastSpaceIndex);
                    lastName = fullName.substring(lastSpaceIndex + 1);
                } else {
                    firstName = fullName;
                }
            }
            txtMemberFirst.setText(firstName);
            txtMemberLast.setText(lastName);
            txtMemberEmail.setText(member.getEmail());
            txtMemberPhone.setText(member.getPhone());
            dateMemberDOB.setValue(member.getDob());
            txtMemberAddress.setText(member.getAddress());
            comboMemberMembership.setValue(member.getMembershipType());
            dateMemberJoin.setValue(member.getJoinDate());
            dateMemberExpire.setValue(member.getExpiryDate());
            txtMemberUsername.setText(member.getUsername());
            txtMemberPassword.clear(); // Parola alanı güncelleme için genellikle boş bırakılır veya ayrı bir işlemle yönetilir
        } else {
            clearMemberForm();
        }
    }

    private void clearMemberForm() {
        txtMemberFirst.clear();
        txtMemberLast.clear();
        txtMemberEmail.clear();
        txtMemberPhone.clear();
        dateMemberDOB.setValue(null);
        txtMemberAddress.clear();
        comboMemberMembership.getSelectionModel().clearSelection();
        dateMemberJoin.setValue(null);
        dateMemberExpire.setValue(null);
        txtMemberUsername.clear();
        txtMemberPassword.clear();
        tblMembers.getSelectionModel().clearSelection(); // Tablo seçimini de temizle
    }

    private void addMember() {
        String firstName = txtMemberFirst.getText().trim();
        String lastName = txtMemberLast.getText().trim();
        String fullName = (firstName + " " + lastName).trim();
        String email = txtMemberEmail.getText().trim();
        String phone = txtMemberPhone.getText().trim();
        LocalDate dob = dateMemberDOB.getValue();
        String address = txtMemberAddress.getText().trim();
        String membershipType = comboMemberMembership.getValue();
        LocalDate joinDate = dateMemberJoin.getValue();
        LocalDate expiryDate = dateMemberExpire.getValue();
        String username = txtMemberUsername.getText().trim();
        String password = txtMemberPassword.getText(); // Düz metin parola - Hashing sonraya bırakıldı


        // Zorunlu alan kontrolü
        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty() || dob == null || address.isEmpty() ||
                membershipType == null || joinDate == null || expiryDate == null || username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill in all required fields. DOB, Join Date, and Expiry Date cannot be empty.");
            return;
        }

        // Şimdilik parola hashlenmiyor. Veritabanındaki PasswordHash sütunu düz metin veya hashlenmiş olmalı.
        // Eğer veritabanında düz metin saklıyorsanız burası direkt password olmalı.
        // Eğer veritabanında hash saklıyorsanız ama hashleme kodunu sonraya bıraktıysak, bu eklenen kullanıcı girişi yapılamayabilir.
        String passwordToSave = password; // Hashing sonraya bırakıldı


        // Member nesnesi oluştururken parolayı geçiriyoruz (Member sınıfında PasswordHash alanı olmalı ve bu constructor onu almalı veya set edilmeli)
        // AdminDashboardController'ın çağırdığı addMember DAO metodu Member nesnesi ve passwordHash'i ayrı alıyor.
        Member newMember = new Member( // Burası Member'ın uygun constructor'ını çağırıyor olmalı
                0, fullName, email, phone, dob, address, membershipType, joinDate, expiryDate, username // Eğer 10 parametreli constructor kullanılıyorsa
                // , passwordToSave // Eğer 11 parametreli constructor kullanılıyorsa
        );
        // Eğer 10 parametreli constructor kullandıysak, setPasswordHash metodu ile parolayı set etmeliyiz.
        // AdminDashboardController'ın önceki versiyonunda bu çağrı vardı ama Member sınıfında metot eksikti.
        // Eğer Member sınıfına setPasswordHash eklediysek, bu satır olmalı:
        newMember.setPasswordHash(passwordToSave);


        MemberDAO memberDAO = new MemberDAO(); // Veya initialize içinde oluştur

        try {
            // MemberDAO'da addMember metodu Member nesnesi ve passwordHash'i ayrı alıyor.
            memberDAO.addMember(newMember, passwordToSave); // DAO metoduna Member nesnesi ve parola gönderiliyor
            showAlert(Alert.AlertType.INFORMATION, "Success", "Member added successfully.");
            loadMemberData(); // Verileri yeniden yükle
            clearMemberForm(); // Formu temizle
        } catch (SQLException ex) {
            ex.printStackTrace();
            // Kullanıcı adı benzersiz olmalı hatası gibi durumlarda
            if (ex.getErrorCode() == 2627 || ex.getSQLState().equals("23000")) { // SQL Server UNIQUE KEY Violation code
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to add member. Username '" + username + "' might already exist.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to add member: " + ex.getMessage());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "An unexpected error occurred: " + ex.getMessage());
        }
    }


    private void updateMember() {
        Member selectedMember = tblMembers.getSelectionModel().getSelectedItem();
        if (selectedMember == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a member to update.");
            return;
        }

        String firstName = txtMemberFirst.getText().trim();
        String lastName = txtMemberLast.getText().trim();
        String fullName = (firstName + " " + lastName).trim();
        String email = txtMemberEmail.getText().trim();
        String phone = txtMemberPhone.getText().trim();
        LocalDate dob = dateMemberDOB.getValue();
        String address = txtMemberAddress.getText().trim();
        String membershipType = comboMemberMembership.getValue();
        LocalDate joinDate = dateMemberJoin.getValue();
        LocalDate expiryDate = dateMemberExpire.getValue();
        String username = txtMemberUsername.getText().trim();
        String newPassword = txtMemberPassword.getText(); // Düz metin parola (yalnızca doluysa güncellenecek) - Hashing sonraya bırakıldı


        // Zorunlu alan kontrolü (özellikle DOB, JoinDate, ExpiryDate)
        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty() || dob == null || address.isEmpty() ||
                membershipType == null || joinDate == null || expiryDate == null || username.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please ensure all required fields are filled. DOB, Join Date, and Expiry Date cannot be empty for update.");
            return;
        }

        // Seçili üye nesnesinin bilgilerini güncelle
        selectedMember.setName(fullName);
        selectedMember.setEmail(email);
        selectedMember.setPhone(phone);
        selectedMember.setDob(dob);
        selectedMember.setAddress(address);
        selectedMember.setMembershipType(membershipType);
        selectedMember.setJoinDate(joinDate);
        selectedMember.setExpiryDate(expiryDate);
        selectedMember.setUsername(username);

        // Yeni parola girilmişse, şimdilik düz metin olarak set ediyoruz (Hashing sonraya bırakıldı)
        // Member sınıfında setPasswordHash metodu olmalı.
        if (newPassword != null && !newPassword.isEmpty()) {
            selectedMember.setPasswordHash(newPassword); // Düz metin parola set ediliyor (Geçici!)
        } else {
            // Şifre değiştirilmiyorsa, PasswordHash'i null set et (DAO'nun bu durumu tanıdığını varsayalım)
            selectedMember.setPasswordHash(null);
        }

        MemberDAO memberDAO = new MemberDAO(); // Veya initialize içinde oluştur

        try {
            // MemberDAO'da tüm alanları (parola dahil) güncelleyen bir updateMember metodu olmalı.
            memberDAO.updateMember(selectedMember); // Bu metot AdminDashboardController'da çağırılıyordu.
            showAlert(Alert.AlertType.INFORMATION, "Success", "Member updated successfully.");
            loadMemberData(); // Verileri yeniden yükle
            clearMemberForm(); // Formu temizle
        } catch (SQLException ex) {
            ex.printStackTrace();
            if (ex.getErrorCode() == 2627 || ex.getSQLState().equals("23000")) { // SQL Server UNIQUE KEY Violation code
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to update member. Username '" + username + "' might already exist.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to update member: " + ex.getMessage());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "An unexpected error occurred: " + ex.getMessage());
        }
    }


    private void deleteMember() {
        Member selectedMember = tblMembers.getSelectionModel().getSelectedItem();
        if (selectedMember == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a member to delete.");
            return;
        }

        Alert confirmationDialog = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to delete " + selectedMember.getName() + "?", ButtonType.YES, ButtonType.NO);
        confirmationDialog.setTitle("Confirm Deletion");
        confirmationDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                MemberDAO memberDAO = new MemberDAO(); // Veya initialize içinde oluştur
                try {
                    // MemberDAO'da deleteMember(int memberID) metotu olmalı.
                    memberDAO.deleteMember(selectedMember.getMemberID()); // Bu metot AdminDashboardController'da çağırılıyordu.
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Member deleted successfully.");
                    loadMemberData();
                    clearMemberForm();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    // Foreign Key hatası gibi durumlarda
                    if (ex.getErrorCode() == 547 || ex.getSQLState().equals("23000")) { // SQL Server FOREIGN KEY constraint violation code
                        showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to delete member. This member might have associated memberships or sessions.");
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to delete member: " + ex.getMessage());
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Error", "An unexpected error occurred: " + ex.getMessage());
                }
            }
        });
    }

    private void generateReports() {
        MembershipDAO membershipDAO = new MembershipDAO(); // Veya initialize içinde oluştur
        // Raporlama kodu önceki gibi kalabilir, gerekirse güncellenir.
        StringBuilder sb = new StringBuilder();
        String sqlExpirations = "SELECT Name, ExpiryDate FROM Member WHERE ExpiryDate BETWEEN GETDATE() AND DATEADD(day, 30, GETDATE()) ORDER BY ExpiryDate";
        try (Connection conn = DBUtil.getConnection()) {
            sb.append("Upcoming Expirations (next 30 days):\n");
            try (PreparedStatement pstmt = conn.prepareStatement(sqlExpirations);
                 ResultSet rs = pstmt.executeQuery()) {
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    sb.append(rs.getString("Name")).append(" - Expires: ")
                            .append(rs.getDate("ExpiryDate").toLocalDate().toString()).append("\n");
                }
                if (!found) {
                    sb.append("No upcoming expirations in the next 30 days.\n");
                }
            }

            sb.append("\nMembership Counts:\n");
            sb.append("Active Memberships: ").append(membershipDAO.getActiveMembershipCount()).append("\n");
            sb.append("Expired Memberships: ").append(membershipDAO.getExpiredMembershipCount()).append("\n");

            txtReports.setText(sb.toString());

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Report Error", "Failed to generate reports: " + e.getMessage());
            txtReports.setText("Error generating reports: " + e.getMessage());
        }
    }

    // Hata/Bilgi mesajları için yardımcı metod
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // handleLogout metodu - BU METOT KALDIRILMIŞTI. FXML BAĞLAYICISI DA KALDIRILDI.
    // @FXML
    // private void handleLogout(ActionEvent event) {
    //     // ... metod içeriği
    // }

}