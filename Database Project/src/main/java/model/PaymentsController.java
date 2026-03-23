package model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import java.sql.SQLException;
import java.time.LocalDate;
import javafx.application.Platform;

// Gerekli DAO sınıfları
// import model.PaymentDAO;
// import model.MemberDAO; // Üye seçimi ComboBox için gerekli


public class PaymentsController {

    @FXML
    private VBox rootVBoxPayments; // FXML'deki kök VBox için fx:id

    @FXML
    private TableView<Payment> tblPayments; // Ödeme kayıtlarını gösterecek tablo
    @FXML
    private TableColumn<Payment, Integer> colPaymentID; // Ödeme ID sütunu
    @FXML
    private TableColumn<Payment, String> colMemberName; // Üye Adı sütunu (JOIN ile gelecek)
    @FXML
    private TableColumn<Payment, Double> colAmount; // Miktar sütunu
    @FXML
    private TableColumn<Payment, LocalDate> colPaymentDate; // Ödeme Tarihi sütunu
    @FXML
    private TableColumn<Payment, String> colPaymentMethod; // Ödeme Yöntemi sütunu
    @FXML
    private TableColumn<Payment, String> colStatus; // Durum sütunu

    // Yeni ödeme ekleme/güncelleme için form alanları
    @FXML
    private ComboBox<Member> comboSelectMember; // Üye seçimi ComboBox'ı
    @FXML
    private TextField txtAmount; // Miktar girişi
    @FXML
    private DatePicker datePayment; // Ödeme tarihi seçimi
    @FXML
    private ComboBox<String> comboPaymentMethod; // Ödeme Yöntemi seçimi
    @FXML
    private ComboBox<String> comboStatus; // Durum seçimi

    @FXML
    private Button btnAddPayment; // Ekle butonu
    @FXML
    private Button btnUpdatePayment; // Güncelle butonu
    @FXML
    private Button btnDeletePayment; // Sil butonu

    // İsteğe bağlı: Toplam gelir gibi rapor bilgisi gösterecek Label
    @FXML
    private Label lblTotalRevenue;


    private PaymentDAO paymentDAO; // Payment işlemleri için DAO
    private MemberDAO memberDAO; // Üye ComboBox'ını doldurmak için DAO

    private boolean initialDataLoaded = false; // İlk yüklemenin yapılıp yapılmadığını takip etmek için


    @FXML
    public void initialize() {
        // DAO nesnelerini oluştur
        paymentDAO = new PaymentDAO();
        memberDAO = new MemberDAO();

        setupTableColumns(); // Tablo sütunlarını ayarla

        // Ödeme Yöntemi ve Durum ComboBox'larını doldur
        comboPaymentMethod.setItems(FXCollections.observableArrayList("Cash", "Credit Card", "EFT", "Transfer", "Other")); // CHECK kısıtlamasına uygun değerleri ekle
        comboStatus.setItems(FXCollections.observableArrayList("Completed", "Pending", "Failed", "Cancelled")); // CHECK kısıtlamasına uygun değerleri ekle

        // Sekme görünür olduğunda veriyi yüklemek için listener
        if (rootVBoxPayments != null) { // Kök elementin FXML'de fx:id="rootVBoxPayments" olduğundan emin ol
            rootVBoxPayments.visibleProperty().addListener((obs, oldIsVisible, newIsVisible) -> {
                if (newIsVisible) {
                    System.out.println("Payments tab became visible, reloading data.");
                    refreshAllDataForTab(); // Sekme görünür olduğunda tüm verileri yenile
                }
            });

            // Eğer ilk sekme Payments ise, initialize anında yükleme Platform.runLater içinde
            Platform.runLater(() -> {
                if (rootVBoxPayments.isVisible() && !initialDataLoaded) {
                    System.out.println("Payments tab is already visible after FXML load, performing initial data load.");
                    refreshAllDataForTab();
                }
            });
        } else {
            // rootVBoxPayments null ise (FXML hatası olabilir), doğrudan yüklemeyi dene (fallback)
            System.out.println("rootVBoxPayments is null in initialize for Payments tab, loading data directly.");
            refreshAllDataForTab();
        }


        // Tablodaki seçim değiştiğinde formu doldurma listener'ı
        tblPayments.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        populateForm(newSelection); // newSelection Payment tipinde olmalı
                    } else {
                        clearForm();
                    }
                });

        // Buton Action Handlers
        btnAddPayment.setOnAction(e -> handleAddPayment());
        btnUpdatePayment.setOnAction(e -> handleUpdatePayment());
        btnDeletePayment.setOnAction(e -> handleDeletePayment());
    }

    /**
     * Bu metod, sekme için tüm verileri (ComboBox'lar ve TableView) yeniden yükler.
     * Sekme görünür olduğunda veya veri eklendiğinde/güncellendiğinde/silindiğinde çağrılır.
     */
    public void refreshAllDataForTab() {
        System.out.println("Refreshing all data for Payments tab...");
        loadMemberComboBox(); // Üye ComboBox'ını yeniden doldur
        loadPaymentData(); // Ödeme TableView'ini yeniden doldur
        generatePaymentReport(); // Raporu yeniden oluştur (örn: toplam gelir)
        initialDataLoaded = true; // İlk yüklemenin yapıldığını işaretle
    }


    private void setupTableColumns() {
        if (tblPayments == null || colPaymentID == null) {
            System.err.println("Payments Table or Columns not injected in PaymentsController.");
            return; // FXML'den yüklenmediyse metodu sonlandır
        }
        // PropertyValueFactory'deki string'ler Payment modelindeki getter metodlarıyla eşleşmeli
        colPaymentID.setCellValueFactory(new PropertyValueFactory<>("paymentID"));
        colMemberName.setCellValueFactory(new PropertyValueFactory<>("memberName")); // Payment modelinde memberName olmalı (JOIN sonucu gelen)
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colPaymentDate.setCellValueFactory(new PropertyValueFactory<>("paymentDate"));
        colPaymentMethod.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        System.out.println("Payments Table columns setup complete.");
    }


    // Üye ComboBox'ını doldurur (Hangi üye ödeme yaptı?)
    private void loadMemberComboBox() {
        System.out.println("Loading Member ComboBox data for Payments tab...");
        Member selectedMember = comboSelectMember.getValue(); // Mevcut seçili üyeyi al

        // MemberDAO'dan tüm üyeleri al
        // Eğer MemberDAO'da getAllMembers metodu yoksa veya farklıysa düzelt
        ObservableList<Member> members = memberDAO.getAllMembers();

        if (comboSelectMember != null) {
            comboSelectMember.setItems(members); // ComboBox'a üyeleri set et

            // Eğer daha önce bir üye seçiliyse, listede o üyeyi bul ve tekrar seçili yap
            if (selectedMember != null && members != null) {
                members.stream()
                        .filter(m -> m != null && m.getMemberID() == selectedMember.getMemberID()) // Member modelinde getMemberID() metodu olmalı
                        .findFirst()
                        .ifPresent(comboSelectMember::setValue); // Bulunan üyeyi seçili yap
            }

            // ComboBox elemanlarının nasıl görüneceğini belirleyen CellFactory'ler
            comboSelectMember.setCellFactory(param -> new ListCell<>() {
                @Override
                protected void updateItem(Member item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null || item.getName() == null) {
                        setText(null);
                    } else {
                        setText(item.getName() + " (ID: " + item.getMemberID() + ")"); // Member modelinde getName() ve getMemberID() olmalı
                    }
                }
            });
            // ComboBox'ın buton kısmında (seçim yapılınca) ne görüneceğini belirleyen CellFactory
            comboSelectMember.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(Member item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null || item.getName() == null) {
                        setText(null);
                    } else {
                        setText(item.getName()); // Member modelinde getName() olmalı
                    }
                }
            });
            System.out.println("Member ComboBox loading complete. Total members: " + (members != null ? members.size() : 0));
        } else {
            System.err.println("comboSelectMember not injected in PaymentsController.");
        }
    }


    // Ödeme kayıtlarını tabloya yükler
    private void loadPaymentData() {
        System.out.println("Loading Payments Table data...");
        if (paymentDAO == null || tblPayments == null) {
            System.err.println("PaymentDAO or tblPayments is null, cannot load payments.");
            return;
        }
        ObservableList<Payment> payments = paymentDAO.getAllPayments(); // PaymentDAO'dan tüm ödemeleri al
        tblPayments.setItems(payments); // TableView'e ödemeleri set et
        System.out.println("Payments data loaded. Total payments: " + (payments != null ? payments.size() : 0));
    }


    // Tabloda bir ödeme seçildiğinde form alanlarını doldurur
    private void populateForm(Payment payment) {
        if (payment == null) { // Ekstra güvenlik
            clearForm();
            return;
        }
        // Payment nesnesindeki MemberID'ye göre Member ComboBox'ında doğru üyeyi bul ve seçili yap
        boolean memberFound = false;
        if (comboSelectMember != null && comboSelectMember.getItems() != null) {
            for (Member member : comboSelectMember.getItems()) {
                // Member modelinde getMemberID() metodu olmalı
                if (member != null && member.getMemberID() == payment.getMemberID()) { // Payment modelinde getMemberID() metodu olmalı
                    comboSelectMember.setValue(member);
                    memberFound = true;
                    break;
                }
            }
        }
        // Eğer listede ilgili üye bulunamazsa ComboBox'ı temizle
        if (comboSelectMember != null && !memberFound) comboSelectMember.getSelectionModel().clearSelection();

        // Payment nesnesindeki diğer alanları forma doldur
        // Payment modelinde getAmount(), getPaymentDate(), getPaymentMethod(), getStatus() metodları olmalı
        if (txtAmount != null) txtAmount.setText(String.valueOf(payment.getAmount()));
        if (datePayment != null) datePayment.setValue(payment.getPaymentDate());
        if (comboPaymentMethod != null) comboPaymentMethod.setValue(payment.getPaymentMethod());
        if (comboStatus != null) comboStatus.setValue(payment.getStatus());

        System.out.println("Payment form populated for ID: " + payment.getPaymentID());
    }


    // Form alanlarını temizler
    private void clearForm() {
        if (comboSelectMember != null) comboSelectMember.getSelectionModel().clearSelection();
        if (txtAmount != null) txtAmount.clear();
        if (datePayment != null) datePayment.setValue(null);
        if (comboPaymentMethod != null) comboPaymentMethod.getSelectionModel().clearSelection();
        if (comboStatus != null) comboStatus.getSelectionModel().clearSelection();
        if (tblPayments != null) tblPayments.getSelectionModel().clearSelection(); // Tablo seçimini de temizle

        System.out.println("Payment form cleared.");
    }


    // Yeni ödeme kaydı ekleme action handler
    private void handleAddPayment() {
        System.out.println("Attempting to add new payment...");
        // Gerekli alanların null olmadığından emin ol
        if (comboSelectMember == null || txtAmount == null || datePayment == null || comboPaymentMethod == null || comboStatus == null) {
            System.err.println("Payment form UI elements not injected.");
            showAlert(Alert.AlertType.ERROR, "UI Error", "Payment form not initialized correctly.");
            return;
        }


        Member selectedMember = comboSelectMember.getValue();
        String amountText = txtAmount.getText().trim();
        LocalDate paymentDate = datePayment.getValue();
        String paymentMethod = comboPaymentMethod.getValue();
        String status = comboStatus.getValue();

        // Alanların dolu olup olmadığını kontrol et
        if (selectedMember == null || amountText.isEmpty() || paymentDate == null || paymentMethod == null || status == null) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill in all fields.");
            return;
        }

        // Miktar (Amount) alanını double'a çevir
        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount < 0) { // Miktar negatif olamaz
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Amount cannot be negative.");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Invalid amount format. Please enter a number.");
            return;
        }


        // Yeni Payment nesnesi oluştur (DAO'ya ekleme için kullanılan constructor veya setter'lar)
        // Bu constructor ID'yi almaz, ID veritabanı tarafından atanır.
        Payment newPayment = new Payment(
                selectedMember.getMemberID(), // Seçili üyenin ID'si
                amount,
                paymentDate,
                paymentMethod,
                status
        );

        try {
            // PaymentDAO'da addPayment(Payment payment) metodu olmalı
            paymentDAO.addPayment(newPayment);
            showAlert(Alert.AlertType.INFORMATION, "Success", "Payment added successfully.");
            refreshAllDataForTab(); // Verileri yeniden yükle
            clearForm(); // Formu temizle

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("SQL Error adding payment: " + e.getMessage());
            // FOREIGN KEY hatası olabilir (MemberID yoksa), CHECK kısıtlaması (Method/Status yanlışsa)
            if (e.getErrorCode() == 547 || e.getSQLState().equals("23000")) { // SQL Server FOREIGN KEY or CHECK constraint violation
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to add payment. Please ensure Member, Method, and Status are valid.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to add payment: " + e.getMessage());
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Unexpected Error adding payment: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "An unexpected error occurred while adding payment: " + e.getMessage());
        }
        System.out.println("Add payment handler finished.");
    }


    // Mevcut ödeme kaydını güncelleme action handler
    private void handleUpdatePayment() {
        System.out.println("Attempting to update payment...");
        Payment selectedPayment = tblPayments.getSelectionModel().getSelectedItem(); // Tabloda seçili ödeme kaydı
        if (selectedPayment == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a payment to update.");
            return;
        }

        // Gerekli alanların null olmadığından emin ol
        if (comboSelectMember == null || txtAmount == null || datePayment == null || comboPaymentMethod == null || comboStatus == null) {
            System.err.println("Payment form UI elements not injected for update.");
            showAlert(Alert.AlertType.ERROR, "UI Error", "Payment form not initialized correctly for update.");
            return;
        }


        // Form alanlarından güncel değerleri al
        Member selectedMemberInForm = comboSelectMember.getValue(); // ComboBox'tan seçili üye
        String amountText = txtAmount.getText().trim();
        LocalDate paymentDate = datePayment.getValue();
        String paymentMethod = comboPaymentMethod.getValue();
        String status = comboStatus.getValue();

        // Alanların dolu olup olmadığını kontrol et
        if (selectedMemberInForm == null || amountText.isEmpty() || paymentDate == null || paymentMethod == null || status == null) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill in all fields.");
            return;
        }

        // Miktar (Amount) alanını double'a çevir
        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount < 0) { // Miktar negatif olamaz
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Amount cannot be negative.");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Invalid amount format. Please enter a number.");
            return;
        }

        // Seçili ödeme nesnesinin güncellenebilir alanlarını set et
        // Payment modelinde setMemberID, setAmount, setPaymentDate, setPaymentMethod, setStatus metodları olmalı
        selectedPayment.setMemberID(selectedMemberInForm.getMemberID()); // Üye değiştirilmiş olabilir
        selectedPayment.setAmount(amount);
        selectedPayment.setPaymentDate(paymentDate);
        selectedPayment.setPaymentMethod(paymentMethod);
        selectedPayment.setStatus(status);
        // memberName alanı JOIN sonucu geldiği için doğrudan set edilmez, ancak TableView'in anlık güncellenmesi için nesne üzerinde set edilebilir (isteğe bağlı).
        // selectedPayment.setMemberName(selectedMemberInForm.getName());


        try {
            // PaymentDAO'da updatePayment(Payment payment) metodu olmalı
            paymentDAO.updatePayment(selectedPayment);
            showAlert(Alert.AlertType.INFORMATION, "Success", "Payment updated successfully.");
            refreshAllDataForTab(); // Verileri yeniden yükle
            clearForm(); // Formu temizle

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("SQL Error updating payment: " + e.getMessage());
            if (e.getErrorCode() == 2627 || e.getSQLState().equals("23000")) { // UNIQUE KEY (nadiren olur ödemede) veya CHECK/FOREIGN KEY
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to update payment. Please check if Member, Method, or Status are valid or if there's a duplicate.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to update payment: " + e.getMessage());
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Unexpected Error updating payment: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "An unexpected error occurred while updating payment: " + e.getMessage());
        }
        System.out.println("Update payment handler finished.");
    }


    // Ödeme kaydını silme action handler
    private void handleDeletePayment() {
        System.out.println("Attempting to delete payment...");
        Payment selectedPayment = tblPayments.getSelectionModel().getSelectedItem(); // Tabloda seçili ödeme kaydı
        if (selectedPayment == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a payment to delete.");
            return;
        }

        // Silme onayı için Alert dialog göster
        Alert confirmationDialog = new Alert(Alert.AlertType.CONFIRMATION,
                // Payment modelinde getPaymentID() ve getMemberName() metodları olmalı
                "Are you sure you want to delete this payment (ID: " + selectedPayment.getPaymentID() + ") for " + (selectedPayment.getMemberName() != null ? selectedPayment.getMemberName() : "selected member") + "?",
                ButtonType.YES, ButtonType.NO);
        confirmationDialog.setTitle("Confirm Deletion");
        confirmationDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) { // Kullanıcı Yes'e tıkladıysa
                try {
                    // PaymentDAO'da deletePayment(int paymentID) ve Payment modelinde getPaymentID() metodu olmalı
                    paymentDAO.deletePayment(selectedPayment.getPaymentID());
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Payment deleted successfully.");
                    refreshAllDataForTab(); // Verileri yeniden yükle
                    clearForm(); // Formu temizle
                } catch (SQLException e) {
                    e.printStackTrace();
                    System.err.println("SQL Error deleting payment: " + e.getMessage());
                    // FOREIGN KEY hatası (nadiren olur, başka tablo payment'a bağlıysa)
                    if (e.getErrorCode() == 547 || e.getSQLState().equals("23000")) { // SQL Server FOREIGN KEY constraint violation code
                        showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to delete payment. This payment might be referenced by another record.");
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to delete payment: " + e.getMessage());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    System.err.println("Unexpected Error deleting payment: " + e.getMessage());
                    showAlert(Alert.AlertType.ERROR, "Error", "An unexpected error occurred while deleting payment: " + e.getMessage());
                }
            }
        });
        System.out.println("Delete payment handler finished.");
    }

    // Toplam gelir gibi raporları hesaplar ve gösterir
    private void generatePaymentReport() {
        if (lblTotalRevenue == null) {
            System.err.println("lblTotalRevenue not injected in PaymentsController.");
            return;
        }
        System.out.println("Generating payment report...");
        try {
            double totalRevenue = paymentDAO.getTotalRevenue(); // PaymentDAO'da getTotalRevenue metodu olmalı
            lblTotalRevenue.setText(String.format("Total Completed Revenue: %.2f", totalRevenue)); // %.2f formatı 2 ondalık basamak gösterir
        } catch (Exception e) { // getTotalRevenue SQLException fırlatmıyorsa sadece Exception yakala
            e.printStackTrace();
            System.err.println("Error generating payment report: " + e.getMessage());
            lblTotalRevenue.setText("Report Error: Failed to calculate total revenue.");
            // showAlert(Alert.AlertType.ERROR, "Report Error", "Failed to generate revenue report."); // Çok sık mesaj göstermemek için Alert yerine Label kullandık
        }
        System.out.println("Payment report generated.");
    }


    // Hata/Bilgi mesajları için yardımcı metod (Bu Controller'da merkezi Alert)
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
    }
}