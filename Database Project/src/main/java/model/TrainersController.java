package model;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import util.DBUtil;
// import util.PasswordHashingUtil; // Parola hashleme - şimdilik dahil değil

import java.sql.SQLException;

public class TrainersController {

    @FXML private TableView<Trainer> tblTrainers;
    @FXML private TableColumn<Trainer, Integer> colTrainerId;
    @FXML private TableColumn<Trainer, String> colTrainerName;
    @FXML private TableColumn<Trainer, String> colTrainerSpecialty;
    @FXML private TableColumn<Trainer, String> colTrainerEmail;
    @FXML private TableColumn<Trainer, String> colTrainerPhone;
    @FXML private TableColumn<Trainer, String> colTrainerStatus;
    // FXML'deki Username sütunu için @FXML eklendi
    @FXML private TableColumn<Trainer, String> colTrainerUsername;


    @FXML private TextField txtTrainerName;
    @FXML private TextField txtTrainerSpecialty;
    @FXML private TextField txtTrainerEmail;
    @FXML private TextField txtTrainerPhone;
    @FXML private ComboBox<String> comboTrainerStatus;

    // FXML'e eklenen kullanıcı adı ve parola alanları için @FXML eklendi
    @FXML private TextField txtTrainerFormUsername;
    @FXML private PasswordField txtTrainerFormPassword; // Yeni şifre veya ilk şifre için

    @FXML private Button btnAddTrainer;
    @FXML private Button btnUpdateTrainer;
    @FXML private Button btnDeleteTrainer;

    private TrainerDAO dao;

    @FXML
    public void initialize() {
        dao = new TrainerDAO();

        colTrainerId.setCellValueFactory(new PropertyValueFactory<>("trainerId"));
        colTrainerName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colTrainerSpecialty.setCellValueFactory(new PropertyValueFactory<>("specialty"));
        colTrainerEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTrainerPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colTrainerStatus.setCellValueFactory(new PropertyValueFactory<>("availabilityStatus"));
        // FXML'e eklenen Username sütunu için ValueFactory set edildi
        if (colTrainerUsername != null) { // FXML'de olduğundan emin olmak için null kontrolü
            colTrainerUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        }

        // Status ComboBox öğelerini doldurmak gerekebilir, FXML'de yapılmış.

        loadData();

        tblTrainers.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                fillForm(newSel);
            } else {
                clearForm();
            }
        });

        btnAddTrainer.setOnAction(e -> addTrainer());
        btnUpdateTrainer.setOnAction(e -> updateTrainer());
        btnDeleteTrainer.setOnAction(e -> deleteTrainer());
    }

    private void loadData() {
        try {
            ObservableList<Trainer> list = dao.getAllTrainers();
            tblTrainers.setItems(list);
            clearForm();
        } catch (Exception e) {
            e.printStackTrace();
            alert("Load Error", "Failed to load trainers: " + e.getMessage());
        }
    }

    private void fillForm(Trainer t) {
        if (t == null) {
            clearForm();
            return;
        }
        txtTrainerName.setText(t.getName());
        txtTrainerSpecialty.setText(t.getSpecialty());
        txtTrainerEmail.setText(t.getEmail());
        txtTrainerPhone.setText(t.getPhone());
        comboTrainerStatus.setValue(t.getAvailabilityStatus());

        // Kullanıcı adı ve şifre alanlarını doldur
        if (txtTrainerFormUsername != null) { // Null kontrolü
            txtTrainerFormUsername.setText(t.getUsername());
        }
        if (txtTrainerFormPassword != null) { // Null kontrolü
            txtTrainerFormPassword.clear(); // Şifre genellikle forma geri yüklenmez
        }
    }

    private void clearForm() {
        txtTrainerName.clear();
        txtTrainerSpecialty.clear();
        txtTrainerEmail.clear();
        txtTrainerPhone.clear();
        comboTrainerStatus.getSelectionModel().clearSelection();
        // Kullanıcı adı ve şifre alanlarını temizle
        if (txtTrainerFormUsername != null) txtTrainerFormUsername.clear();
        if (txtTrainerFormPassword != null) txtTrainerFormPassword.clear();

        tblTrainers.getSelectionModel().clearSelection();
    }

    private void addTrainer() {
        String name = txtTrainerName.getText().trim();
        String specialty = txtTrainerSpecialty.getText().trim();
        String email = txtTrainerEmail.getText().trim();
        String phone = txtTrainerPhone.getText().trim();
        String status = comboTrainerStatus.getValue();

        // Kullanıcı adı ve şifre alanlarından değerleri al
        String username = "";
        if (txtTrainerFormUsername != null) username = txtTrainerFormUsername.getText().trim();
        String password = ""; // Düz metin parola
        if (txtTrainerFormPassword != null) password = txtTrainerFormPassword.getText();


        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || status == null || username.isEmpty() || password.isEmpty()) {
            alert("Validation Error", "All fields including Username and Password are required for new trainer.");
            return;
        }

        // ** ŞİMDİLİK PAROLA HASHLENMİYOR (GÜVENLİ DEĞİL!) **
        // GERÇEK UYGULAMADA: String hashedPassword = PasswordHashingUtil.hashPassword(password);
        // Geçici olarak düz metin parolayı kullanıyoruz:
        String passwordToSave = password;


        // Trainer nesnesi oluştururken parolayı (şimdilik düz metin) kullanıyoruz
        Trainer newTrainer = new Trainer(0, name, specialty, email, phone, status, username, passwordToSave);


        try {
            dao.addTrainer(newTrainer); // DAO'ya Trainer nesnesi gönderilir
            loadData(); // Verileri yeniden yükle
            alert("Success", "Trainer added successfully.");
            clearForm(); // Formu temizle
        } catch (SQLException ex) {
            ex.printStackTrace();
            // Kullanıcı adı benzersiz olmalı hatası gibi durumlarda daha bilgilendirici mesaj verilebilir
            if (ex.getErrorCode() == 2627 || ex.getSQLState().equals("23000")) { // SQL Server UNIQUE KEY Violation code
                alert("Database Error", "Failed to add trainer. Username '" + username + "' might already exist.");
            } else {
                alert("Database Error", "Failed to add trainer: " + ex.getMessage());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            alert("Error", "An unexpected error occurred: " + ex.getMessage());
        }
    }

    private void updateTrainer() {
        Trainer selectedTrainer = tblTrainers.getSelectionModel().getSelectedItem();
        if (selectedTrainer == null) {
            alert("Warning", "Please select a trainer to update.");
            return;
        }

        String name = txtTrainerName.getText().trim();
        String specialty = txtTrainerSpecialty.getText().trim();
        String email = txtTrainerEmail.getText().trim();
        String phone = txtTrainerPhone.getText().trim();
        String status = comboTrainerStatus.getValue();

        // Kullanıcı adı alanından değeri al (Username güncellenebilir varsayıyoruz)
        String username = "";
        if (txtTrainerFormUsername != null) username = txtTrainerFormUsername.getText().trim();

        // Şifre alanından değeri al (yalnızca doluysa güncellenecek)
        String newPassword = "";
        if (txtTrainerFormPassword != null) newPassword = txtTrainerFormPassword.getText(); // Düz metin (eğer girildiyse)


        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || status == null || username.isEmpty()) {
            alert("Validation Error", "Name, Email, Phone, Status, and Username are required.");
            return;
        }

        // Seçili antrenör nesnesinin bilgilerini güncelle
        selectedTrainer.setName(name);
        selectedTrainer.setSpecialty(specialty);
        selectedTrainer.setEmail(email);
        selectedTrainer.setPhone(phone);
        selectedTrainer.setAvailabilityStatus(status);
        selectedTrainer.setUsername(username); // Username'i güncelle

        // ** YENİ ŞİFRE GİRİLMİŞSE, ŞİMDİLİK DÜZ METİN OLARAK SET EDİYORUZ (GÜVENLİ DEĞİL!) **
        // DAO metodu, passwordHash null veya boş ise şifreyi güncellemeyek şekilde ayarlandı.
        if (newPassword != null && !newPassword.isEmpty()) {
            selectedTrainer.setPasswordHash(newPassword); // Düz metin parola set ediliyor (Geçici!)
        } else {
            // Şifre alanı boş bırakıldıysa, DAO'nun şifreyi değiştirmemesi için null set et
            selectedTrainer.setPasswordHash(null); // DAO'nun bu durumu tanıdığını varsayalım
        }

        try {
            dao.updateTrainer(selectedTrainer); // Güncellenmiş Trainer nesnesini DAO'ya gönder
            loadData(); // Verileri yeniden yükle
            alert("Success", "Trainer updated successfully.");
            clearForm(); // Formu temizle
        } catch (SQLException ex) {
            ex.printStackTrace();
            if (ex.getErrorCode() == 2627 || ex.getSQLState().equals("23000")) { // SQL Server UNIQUE KEY Violation code
                alert("Database Error", "Failed to update trainer. Username '" + username + "' might already exist.");
            } else {
                alert("Database Error", "Failed to update trainer: " + ex.getMessage());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            alert("Error", "An unexpected error occurred: " + ex.getMessage());
        }
    }

    // deleteTrainer ve alert metodları önceki gibi kalabilir...
    private void deleteTrainer() {
        Trainer selectedTrainer = tblTrainers.getSelectionModel().getSelectedItem();
        if (selectedTrainer == null) {
            alert("Warning", "Please select a trainer to delete.");
            return;
        }
        Alert confirmationDialog = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete trainer: " + selectedTrainer.getName() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmationDialog.setTitle("Confirm Deletion");
        confirmationDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try {
                    dao.deleteTrainer(selectedTrainer.getTrainerId());
                    loadData();
                    alert("Success", "Trainer deleted successfully.");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    // Foreign Key hatası gibi durumlarda daha bilgilendirici mesaj
                    if (ex.getErrorCode() == 547 || ex.getSQLState().equals("23000")) { // SQL Server FOREIGN KEY constraint violation code
                        alert("Database Error", "Failed to delete trainer. This trainer might be assigned to workout sessions or plans. Please reassign them first.");
                    } else {
                        alert("Database Error", "Failed to delete trainer: " + ex.getMessage() +
                                "\n(This trainer might be assigned to workout sessions or plans.)");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    alert("Error", "An unexpected error occurred: " + ex.getMessage());
                }
            }
        });
    }

    // Helper method for showing alerts
    private void alert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        if (title != null) {
            // Başlıkta "Error" veya "Warning" geçiyorsa alert tipini ayarla
            if (title.toLowerCase().contains("error")) {
                a.setAlertType(Alert.AlertType.ERROR);
            } else if (title.toLowerCase().contains("warning")) {
                a.setAlertType(Alert.AlertType.WARNING);
            }
        }
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}