package model;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import java.sql.SQLException;
import java.sql.Time; // java.sql.Time için import
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

// Gerekli DAO sınıfları
// import model.WorkoutSessionDAO;
// import model.MemberDAO;
// import model.TrainerDAO;
// import model.WorkoutPlanDAO;


public class WorkoutSessionsController {

    @FXML private VBox rootVBoxSessions; // FXML'deki kök VBox için fx:id

    @FXML private TableView<WorkoutSession> tblSessions;
    @FXML private TableColumn<WorkoutSession, Integer> colSessionID;
    @FXML private TableColumn<WorkoutSession, String> colMemberName;
    @FXML private TableColumn<WorkoutSession, String> colTrainerName;
    @FXML private TableColumn<WorkoutSession, LocalDate> colSessionDate;
    @FXML private TableColumn<WorkoutSession, LocalTime> colSessionTime;
    @FXML private TableColumn<WorkoutSession, String> colWorkoutPlan;
    @FXML private TableColumn<WorkoutSession, String> colSessionStatus;

    // Session ekleme/güncelleme için form alanları
    @FXML private ComboBox<Member> comboMember;
    @FXML private ComboBox<Trainer> comboTrainer;
    @FXML private ComboBox<WorkoutPlans> comboWorkoutPlan;
    @FXML private DatePicker dateSession; // <<-- Tarih Seçici
    @FXML private TextField txtSessionTime; // Saat Girişi
    @FXML private ComboBox<String> comboStatus; // Durum Seçimi

    @FXML private Button btnScheduleSession; // <<-- Ekle/Planla butonu
    @FXML private Button btnUpdateSession; // Güncelle butonu
    @FXML private Button btnCancelSession; // İptal butonu (Güncelle mantığı içinde status değiştirilebilir)

    private WorkoutSessionDAO workoutSessionDAO;
    private MemberDAO memberDAO;
    private TrainerDAO trainerDAO;
    private WorkoutPlanDAO workoutPlanDAO;

    private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
    private boolean initialDataLoaded = false;


    @FXML
    public void initialize() {
        workoutSessionDAO = new WorkoutSessionDAO();
        memberDAO = new MemberDAO();
        trainerDAO = new TrainerDAO();
        workoutPlanDAO = new WorkoutPlanDAO();

        setupTableColumns();

        // Kök VBox'ın görünürlük durumunu dinle (Sekme görünür olduğunda veriyi yüklemek için)
        if (rootVBoxSessions != null) {
            rootVBoxSessions.visibleProperty().addListener((obs, oldIsVisible, newIsVisible) -> {
                if (newIsVisible) {
                    System.out.println("Sessions tab became visible, reloading ComboBox and session data.");
                    refreshAllDataForTab(); // Sekme görünür olduğunda tüm verileri yenile
                }
            });

            // Eğer ilk sekme Sessions ise, initialize anında yükleme Platform.runLater içinde
            Platform.runLater(() -> {
                if (rootVBoxSessions.isVisible() && !initialDataLoaded) {
                    System.out.println("Sessions tab is already visible after FXML load, performing initial data load.");
                    refreshAllDataForTab();
                }
            });
        } else {
            // rootVBoxSessions null ise (FXML hatası olabilir), doğrudan yüklemeyi dene (fallback)
            System.out.println("rootVBoxSessions is null in initialize, loading data directly (potential FXML issue).");
            refreshAllDataForTab();
        }


        // Tablodaki seçim değiştiğinde formu doldurma listener'ı
        tblSessions.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        populateForm(newSelection);
                    } else {
                        clearForm();
                    }
                });

        // Buton Action Handlers
        if (btnScheduleSession != null) { // Null kontrolü ekle
            btnScheduleSession.setOnAction(e -> handleScheduleSession()); // <<-- Planla/Ekle butonu
        }
        if (btnUpdateSession != null) { // Null kontrolü ekle
            btnUpdateSession.setOnAction(e -> handleUpdateSession()); // Güncelle butonu
        }
        if (btnCancelSession != null) { // Null kontrolü ekle
            btnCancelSession.setOnAction(e -> handleCancelSession()); // İptal butonu (statusu Cancelled yapar)
        }


        // Durum ComboBox'ını doldur
        if (comboStatus != null) { // Null kontrolü ekle
            comboStatus.getItems().addAll("Scheduled", "Completed", "Cancelled");
        }
    }

    /**
     * Bu metod, sekme için tüm verileri (ComboBox'lar ve TableView) yeniden yükler.
     * Sekme görünür olduğunda veya veri eklendiğinde/güncellendiğinde/silindiğinde çağrılır.
     */
    public void refreshAllDataForTab() {
        System.out.println("Refreshing all data for Sessions tab...");
        loadComboBoxData(); // ComboBox'ları yeniden doldur
        loadSessionData(); // Tabloyu yeniden doldur
        // Raporlama yok bu sekmede
        initialDataLoaded = true; // İlk yüklemenin yapıldığını işaretle
    }

    // Member, Trainer, WorkoutPlan ComboBox'larını doldurur
    private void loadComboBoxData() {
        System.out.println("Loading Sessions ComboBox data...");
        // Null kontrolleri ekle
        if (comboMember == null || comboTrainer == null || comboWorkoutPlan == null) {
            System.err.println("Sessions ComboBoxes not injected.");
            return;
        }


        Member selectedMember = comboMember.getValue();
        Trainer selectedTrainer = comboTrainer.getValue();
        WorkoutPlans selectedWorkoutPlan = comboWorkoutPlan.getValue();

        // Member ComboBox'ı
        ObservableList<Member> members = memberDAO.getAllMembers(); // MemberDAO'dan tüm üyeleri al
        comboMember.setItems(members); // ComboBox'a üyeleri set et
        if (selectedMember != null) { // ID ile karşılaştırma daha güvenli olur
            members.stream().filter(m -> m.getMemberID() == selectedMember.getMemberID()).findFirst().ifPresent(comboMember::setValue);
        }
        comboMember.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Member item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.getName() == null) {setText(null);} else {setText(item.getName() + " (ID: " + item.getMemberID() + ")");}
            }
        });
        comboMember.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Member item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.getName() == null) {setText(null);} else {setText(item.getName());}
            }
        });

        // Trainer ComboBox'ı
        ObservableList<Trainer> trainers = trainerDAO.getAllTrainers(); // TrainerDAO'dan eğitmenleri al
        // İsteğe bağlı eğitmen için "Yok" seçeneği ekleyebiliriz
        Trainer optionalNoneTrainer = new Trainer(0, "None", "", "", "", "", "", ""); // ID=0, name="None" gibi (PasswordHash null olabilir constructor'da)
        ObservableList<Trainer> trainersWithNone = FXCollections.observableArrayList(trainers);
        trainersWithNone.add(0, optionalNoneTrainer); // Listenin başına ekle
        comboTrainer.setItems(trainersWithNone); // ComboBox'a eğitmenleri set et
        if (selectedTrainer != null) { // ID ile karşılaştırma daha güvenli olur
            trainersWithNone.stream().filter(t -> t != null && t.getTrainerId() == selectedTrainer.getTrainerId()).findFirst().ifPresent(comboTrainer::setValue);
        }
        comboTrainer.setCellFactory(param -> new ListCell<Trainer>() { // Generic tip eklendi
            @Override
            protected void updateItem(Trainer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { // Trainer nesnesi null olabilir
                    setText(null);
                } else if (item.getName() == null || item.getName().isEmpty()) { // "None" trainer için özel gösterim
                    setText(item.getTrainerId() == 0 ? "None" : "Unnamed Trainer (ID: " + item.getTrainerId() + ")");
                }
                else {
                    setText(item.getName()); // Sadece adı göster
                }
            }
        });
        comboTrainer.setButtonCell(new ListCell<Trainer>() { // Generic tip eklendi
            @Override
            protected void updateItem(Trainer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else if (item.getName() == null || item.getName().isEmpty()) {
                    setText(item.getTrainerId() == 0 ? "None" : "Unnamed Trainer (ID: " + item.getTrainerId() + ")");
                }
                else {
                    setText(item.getName());
                }
            }
        });


        // WorkoutPlan ComboBox'ı
        ObservableList<WorkoutPlans> plans = workoutPlanDAO.getAllWorkoutPlans(); // WorkoutPlanDAO'dan tüm planları al
        comboWorkoutPlan.setItems(plans); // ComboBox'a planları set et
        if (selectedWorkoutPlan != null) { // ID ile karşılaştırma daha güvenli olur
            plans.stream().filter(p -> p.getPlanID() == selectedWorkoutPlan.getPlanID()).findFirst().ifPresent(comboWorkoutPlan::setValue);
        }
        comboWorkoutPlan.setCellFactory(param -> new ListCell<WorkoutPlans>() { // Generic tip eklendi
            @Override
            protected void updateItem(WorkoutPlans item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.getDescription() == null) {
                    setText(null);
                } else {
                    setText(item.getDescription()); // Sadece açıklamayı göster
                }
            }
        });
        comboWorkoutPlan.setButtonCell(new ListCell<WorkoutPlans>() { // Generic tip eklendi
            @Override
            protected void updateItem(WorkoutPlans item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.getDescription() == null) {
                    setText(null);
                } else {
                    setText(item.getDescription());
                }
            }
        });


        System.out.println("Sessions ComboBox data loading complete.");
    }


    private void setupTableColumns() {
        if (tblSessions == null || colSessionID == null) {
            System.err.println("Sessions Table or Columns not injected.");
            return;
        }
        // PropertyValueFactory'deki string'ler WorkoutSession modelindeki getter metodlarıyla eşleşmeli
        colSessionID.setCellValueFactory(new PropertyValueFactory<>("sessionID"));
        colMemberName.setCellValueFactory(new PropertyValueFactory<>("memberName")); // WorkoutSession modelinde memberName olmalı
        colTrainerName.setCellValueFactory(new PropertyValueFactory<>("trainerName")); // WorkoutSession modelinde trainerName olmalı
        colSessionDate.setCellValueFactory(new PropertyValueFactory<>("sessionDate"));
        colSessionTime.setCellValueFactory(new PropertyValueFactory<>("sessionTime"));
        colWorkoutPlan.setCellValueFactory(new PropertyValueFactory<>("workoutPlanDescription")); // WorkoutSession modelinde workoutPlanDescription olmalı
        colSessionStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        System.out.println("Sessions Table columns setup complete.");
    }


    private void loadSessionData() {
        System.out.println("Loading Sessions Table data...");
        if (workoutSessionDAO == null || tblSessions == null) {
            System.err.println("WorkoutSessionDAO or tblSessions is null, cannot load sessions.");
            return;
        }
        ObservableList<WorkoutSession> sessions = workoutSessionDAO.getAllWorkoutSessions(); // WorkoutSessionDAO'dan tüm seansları al
        tblSessions.setItems(sessions); // TableView'e seansları set et
        System.out.println("Sessions data loaded. Total sessions: " + (sessions != null ? sessions.size() : 0));
    }


    // Tabloda bir seans seçildiğinde form alanlarını doldurur
    private void populateForm(WorkoutSession session) {
        if (session == null) { clearForm(); return; } // Ekstra güvenlik

        // Member ComboBox'ını doldur (seçimi yapmak için gerekli olabilir)
        if (comboMember == null) loadComboBoxData(); // Eğer daha doldurulmadıysa doldur

        // Üye seçimi
        boolean memberFound = false;
        if (comboMember != null && comboMember.getItems() != null) {
            for (Member member : comboMember.getItems()) {
                if (member != null && member.getMemberID() == session.getMemberID()) {
                    comboMember.setValue(member);
                    memberFound = true;
                    break;
                }
            }
        }
        if (comboMember != null && !memberFound) comboMember.getSelectionModel().clearSelection();

        // Trainer seçimi (TrainerID NULL olabilir)
        boolean trainerFound = false;
        if (comboTrainer != null && comboTrainer.getItems() != null) {
            if (session.getTrainerID() != null) {
                for (Trainer trainer : comboTrainer.getItems()) {
                    if (trainer != null && trainer.getTrainerId() == session.getTrainerID()) {
                        comboTrainer.setValue(trainer);
                        trainerFound = true;
                        break;
                    }
                }
            } else { // Session'ın TrainerID'si NULL ise "None" seçeneğini seç
                for (Trainer trainer : comboTrainer.getItems()) {
                    if (trainer != null && trainer.getTrainerId() == 0) { // "None" Trainer'ın ID'si 0 ise
                        comboTrainer.setValue(trainer);
                        trainerFound = true;
                        break;
                    }
                }
            }
        }
        if (comboTrainer != null && !trainerFound) comboTrainer.getSelectionModel().clearSelection();


        // Diğer form alanlarını doldur
        if (dateSession != null) dateSession.setValue(session.getSessionDate());
        if (txtSessionTime != null) txtSessionTime.setText(session.getSessionTime() != null ? session.getSessionTime().format(timeFormatter) : ""); // Saat formatı

        // WorkoutPlan seçimi
        boolean planFound = false;
        if (comboWorkoutPlan != null && comboWorkoutPlan.getItems() != null) {
            for (WorkoutPlans plan : comboWorkoutPlan.getItems()) {
                // WorkoutPlan modelinde getDescription() olmalı
                if (plan != null && plan.getDescription() != null && plan.getDescription().equals(session.getWorkoutPlanDescription())) { // Session modelinde getWorkoutPlanDescription() olmalı
                    comboWorkoutPlan.setValue(plan);
                    planFound = true;
                    break;
                }
            }
        }
        if (comboWorkoutPlan != null && !planFound) comboWorkoutPlan.getSelectionModel().clearSelection();

        // Durum seçimi
        if (comboStatus != null) comboStatus.setValue(session.getStatus());


        System.out.println("Session form populated for ID: " + session.getSessionID());
    }


    // Form alanlarını temizler
    private void clearForm() {
        if (comboMember != null) comboMember.getSelectionModel().clearSelection();
        if (comboTrainer != null) comboTrainer.getSelectionModel().clearSelection();
        if (dateSession != null) dateSession.setValue(null);
        if (txtSessionTime != null) txtSessionTime.clear();
        if (comboWorkoutPlan != null) comboWorkoutPlan.getSelectionModel().clearSelection();
        if (comboStatus != null) comboStatus.getSelectionModel().clearSelection();
        if (tblSessions != null) tblSessions.getSelectionModel().clearSelection();

        System.out.println("Sessions form cleared.");
    }


    // Yeni seans ekleme action handler
    private void handleScheduleSession() {
        System.out.println("Attempting to schedule new session...");
        // Gerekli alanların null olmadığından emin ol
        if (comboMember == null || comboWorkoutPlan == null || dateSession == null || txtSessionTime == null || comboStatus == null) {
            System.err.println("Session form UI elements not injected.");
            showAlert(Alert.AlertType.ERROR, "UI Error", "Session form not initialized correctly.");
            return;
        }


        Member selectedMember = comboMember.getValue();
        Trainer selectedTrainer = comboTrainer.getValue(); // Trainer optional olabilir
        WorkoutPlans selectedPlan = comboWorkoutPlan.getValue();
        LocalDate sessionDateValue = dateSession.getValue(); // <<-- Seçilen tarih
        String timeText = txtSessionTime.getText();
        String status = comboStatus.getValue(); // Admin Status'u seçebilir

        // Alanların dolu olup olmadığını kontrol et (Trainer isteğe bağlı)
        if (selectedMember == null || selectedPlan == null || sessionDateValue == null || timeText.isEmpty() || status == null) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please fill in all required fields (Member, Plan, Date, Time, Status).");
            return;
        }

        // <<-- GEÇMİŞ TARİH KONTROLÜ BU KISIMDAN ÇIKARILDI -->>

        LocalTime sessionTimeValue;
        try {
            // Saati HH:mm formatında parse et
            sessionTimeValue = LocalTime.parse(timeText, timeFormatter);
        } catch (DateTimeParseException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid Time Format", "Please enter time in HH:mm format (e.g., 14:30).");
            return;
        }

        // Seçilen eğitmenin ID'sini al (eğer bir eğitmen seçildiyse ve ID'si 0 değilse)
        Integer trainerId = (selectedTrainer != null && selectedTrainer.getTrainerId() != 0) ? selectedTrainer.getTrainerId() : null;
        String planDescription = selectedPlan.getDescription(); // Planın açıklamasını al


        // Yeni WorkoutSession nesnesi oluştur (DAO'ya ekleme için kullanılan constructor veya setter'lar)
        // WorkoutSession modelinde uygun constructor olmalı
        WorkoutSession newSession = new WorkoutSession(
                0, // SessionID veritabanı tarafından atanacak, 0 geçilebilir veya DAO'da set edilebilir
                selectedMember.getMemberID(), // Seçili üyenin ID'si
                trainerId, // Seçili veya NULL Trainer ID
                sessionDateValue,
                sessionTimeValue,
                planDescription, // Planın açıklaması
                status, // Seçili durum
                selectedMember.getName(), // MemberName (UI için, veritabanına kaydedilmez)
                selectedTrainer != null ? selectedTrainer.getName() : null // TrainerName (UI için)
        );

        try {
            // WorkoutSessionDAO'da addWorkoutSession(WorkoutSession session) metodu olmalı
            workoutSessionDAO.addWorkoutSession(newSession);

            showAlert(Alert.AlertType.INFORMATION, "Success", "Workout session scheduled successfully!");
            refreshAllDataForTab(); // Verileri yeniden yükle
            clearForm(); // Formu temizle

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("SQL Error scheduling session: " + e.getMessage());
            // FOREIGN KEY (MemberID veya TrainerID yoksa)
            if (e.getErrorCode() == 547 || e.getSQLState().equals("23000")) { // SQL Server FOREIGN KEY constraint violation
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to schedule session. Please ensure Member and Trainer are valid.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to schedule session: " + e.getMessage());
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Unexpected Error scheduling session: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "An unexpected error occurred while scheduling: " + e.getMessage());
        }
        System.out.println("Schedule session handler finished.");
    }

    // Mevcut seansı güncelleme action handler
    private void handleUpdateSession() {
        System.out.println("Attempting to update session...");
        WorkoutSession selectedSession = tblSessions.getSelectionModel().getSelectedItem(); // Tabloda seçili seans kaydı
        if (selectedSession == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a session to update.");
            return;
        }

        // Gerekli alanların null olmadığından emin ol
        if (comboMember == null || comboWorkoutPlan == null || dateSession == null || txtSessionTime == null || comboStatus == null) {
            System.err.println("Session form UI elements not injected for update.");
            showAlert(Alert.AlertType.ERROR, "UI Error", "Session form not initialized correctly for update.");
            return;
        }


        // Form alanlarından güncel değerleri al
        Member selectedMember = comboMember.getValue();
        Trainer selectedTrainer = comboTrainer.getValue(); // Trainer optional olabilir
        WorkoutPlans selectedPlan = comboWorkoutPlan.getValue(); // Planı comboWorkoutPlan'dan almalıyız
        LocalDate sessionDateValue = dateSession.getValue(); // <<-- Seçilen tarih
        String timeText = txtSessionTime.getText();
        String status = comboStatus.getValue(); // Admin Status'u seçebilir

        // Alanların dolu olup olmadığını kontrol et (Trainer isteğe bağlı)
        if (selectedMember == null || selectedPlan == null || sessionDateValue == null || timeText.isEmpty() || status == null) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please fill in all required fields (Member, Plan, Date, Time, Status).");
            return;
        }

        // <<-- GEÇMİŞ TARİH KONTROLÜ BU KISIMDAN ÇIKARILDI -->>

        LocalTime sessionTimeValue;
        try {
            // Saati HH:mm formatında parse et
            sessionTimeValue = LocalTime.parse(timeText, timeFormatter);
        } catch (DateTimeParseException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid Time Format", "Please enter time in HH:mm format (e.g., 14:30).");
            return;
        }

        // Seçilen eğitmenin ID'sini al (eğer bir eğitmen seçildiyse ve ID'si 0 değilse)
        Integer trainerId = (selectedTrainer != null && selectedTrainer.getTrainerId() != 0) ? selectedTrainer.getTrainerId() : null;
        String planDescription = selectedPlan.getDescription(); // Planın açıklamasını al


        // Seçili seans nesnesinin güncellenebilir alanlarını set et
        selectedSession.setMemberID(selectedMember.getMemberID()); // Üye değiştirilmiş olabilir
        selectedSession.setTrainerID(trainerId); // Trainer değiştirilmiş olabilir (NULL olabilir)
        selectedSession.setSessionDate(sessionDateValue);
        selectedSession.setSessionTime(sessionTimeValue);
        selectedSession.setWorkoutPlanDescription(planDescription);
        selectedSession.setStatus(status);

        // UI göstermek için kullanılan alanları da güncelleyebiliriz (isteğe bağlı)
        selectedSession.setMemberName(selectedMember.getName());
        selectedSession.setTrainerName(selectedTrainer != null ? selectedTrainer.getName() : null);


        try {
            // WorkoutSessionDAO'da updateWorkoutSession(WorkoutSession session) metodu olmalı
            workoutSessionDAO.updateWorkoutSession(selectedSession);

            showAlert(Alert.AlertType.INFORMATION, "Success", "Workout session updated successfully!");
            refreshAllDataForTab(); // Verileri yeniden yükle
            clearForm(); // Formu temizle

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("SQL Error updating session: " + e.getMessage());
            // FOREIGN KEY (MemberID veya TrainerID yoksa)
            if (e.getErrorCode() == 547 || e.getSQLState().equals("23000")) { // SQL Server FOREIGN KEY constraint violation
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to update session. Please ensure Member and Trainer are valid.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to update session: " + e.getMessage());
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Unexpected Error updating session: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "An unexpected error occurred while updating session: " + e.getMessage());
        }
        System.out.println("Update session handler finished.");
    }


    // Seansı iptal etme action handler (Status'u Cancelled yapar)
    private void handleCancelSession() {
        System.out.println("Attempting to cancel session...");
        WorkoutSession selectedSession = tblSessions.getSelectionModel().getSelectedItem(); // Tabloda seçili seans kaydı
        if (selectedSession == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a session to cancel.");
            return;
        }

        // İptal onayı için Alert dialog göster
        Alert confirmationDialog = new Alert(Alert.AlertType.CONFIRMATION,
                // WorkoutSession modelinde getSessionID(), getMemberName(), getSessionDate(), getSessionTime() olmalı
                "Are you sure you want to cancel the session for " + selectedSession.getMemberName() + " on " + selectedSession.getSessionDate() + " at " + selectedSession.getSessionTime() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmationDialog.setTitle("Confirm Cancellation");
        confirmationDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) { // Kullanıcı Yes'e tıkladıysa
                try {
                    // Status'u "Cancelled" olarak güncelle
                    selectedSession.setStatus("Cancelled");
                    // WorkoutSessionDAO'da updateWorkoutSession(WorkoutSession session) metodu olmalı
                    workoutSessionDAO.updateWorkoutSession(selectedSession); // Durumu güncelle

                    showAlert(Alert.AlertType.INFORMATION, "Success", "Workout session cancelled.");
                    refreshAllDataForTab(); // Verileri yeniden yükle
                    clearForm(); // Formu temizle

                } catch (SQLException e) {
                    e.printStackTrace();
                    System.err.println("SQL Error cancelling session: " + e.getMessage());
                    // Hata durumunda kullanıcıya bilgi ver
                    showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to cancel session: " + e.getMessage());
                } catch (Exception e) {
                    e.printStackTrace();
                    System.err.println("Unexpected Error cancelling session: " + e.getMessage());
                    showAlert(Alert.AlertType.ERROR, "Error", "An unexpected error occurred while cancelling session: " + e.getMessage());
                }
            }
        });
        System.out.println("Cancel session handler finished.");
    }


    // Hata/Bilgi mesajları için yardımcı metod (Bu Controller'da merkezi Alert)
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message); // Mesajı contentText olarak set et
        alert.showAndWait();
    }
}