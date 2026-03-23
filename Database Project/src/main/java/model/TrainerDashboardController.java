package model;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.MenuItem; // MenuItem için import (handleLogout MenuItem kaynağı olursa)
import javafx.scene.control.MenuBar; // MenuBar için import (handleLogout MenuItem kaynağı olursa)
import javafx.scene.control.Menu; // Menu için import (handleLogout MenuItem kaynağı olursa)


import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import java.io.IOException; // <<-- IOException için import eklendi
// java.sql.SQLException import'ına artık bu metot içinde ihtiyaç olmayabilir
// import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;


public class TrainerDashboardController {

    @FXML private Label lblTrainerWelcome;

    // Eğitmenin Seansları için TableView ve Sütunlar (Eski FXML'deki gibi)
    @FXML private TableView<WorkoutSession> tblTrainerSessions;
    @FXML private TableColumn<WorkoutSession, LocalDate> colSessionDate;
    @FXML private TableColumn<WorkoutSession, LocalTime> colSessionTime;
    @FXML private TableColumn<WorkoutSession, String> colSessionMemberName; // Seanstaki üyenin adı
    @FXML private TableColumn<WorkoutSession, String> colSessionPlanDescription; // Plan açıklaması
    @FXML private TableColumn<WorkoutSession, String> colSessionStatus;

    // Eğitmenin Antrenman Planları için TableView ve Sütunlar (Eski FXML'deki gibi)
    @FXML private TableView<WorkoutPlans> tblTrainerWorkoutPlans;
    @FXML private TableColumn<WorkoutPlans, String> colPlanDescription;
    @FXML private TableColumn<WorkoutPlans, String> colPlanDifficulty;
    @FXML private TableColumn<WorkoutPlans, Integer> colPlanDuration;

    // Logout butonu için FXML bağlantısı (Eski FXML'deki gibi)
    @FXML private Button btnLogout;


    private int loggedInTrainerId;
    private String loggedInTrainerName;
    private String loggedInTrainerUsername;

    // DAO nesneleri (Doğrudan burada kullanılacaklar)
    private WorkoutSessionDAO workoutSessionDAO;
    private WorkoutPlanDAO workoutPlanDAO;


    // initData metodu LoginController'dan çağrılır
    public void initData(int trainerId, String trainerName, String username) {
        this.loggedInTrainerId = trainerId;
        this.loggedInTrainerName = trainerName;
        this.loggedInTrainerUsername = username;

        if (lblTrainerWelcome != null) {
            lblTrainerWelcome.setText("Welcome, Trainer " + loggedInTrainerName + " (Username: " + loggedInTrainerUsername + ")!");
        } else {
            System.err.println("lblTrainerWelcome not injected in TrainerDashboardController.");
        }

        // Veriyi initialize anında yükle (Platform.runLater içinde)
        Platform.runLater(this::loadTrainerSpecificData);
    }

    @FXML
    public void initialize() {
        // DAO nesnelerini initialize metodu içinde oluştur
        workoutSessionDAO = new WorkoutSessionDAO();
        workoutPlanDAO = new WorkoutPlanDAO();

        // Tablo sütunlarını initialize metodu içinde set et
        setupSessionTableColumns();
        setupWorkoutPlanTableColumns();

        // Logout butonu action handler (TrainerDashboard FXML'inde Logout butonu varsa)
        if (btnLogout != null) {
            btnLogout.setOnAction(this::handleLogout); // Metod referansı
        } else {
            System.err.println("btnLogout not injected in TrainerDashboardController.");
        }

        // Veri yüklemesi Platform.runLater içinde yapılıyor.
    }

    private void setupSessionTableColumns() {
        if (tblTrainerSessions == null || colSessionDate == null) {
            System.err.println("Session Table or Columns not injected in TrainerDashboardController.");
            return;
        }
        colSessionDate.setCellValueFactory(new PropertyValueFactory<>("sessionDate"));
        colSessionTime.setCellValueFactory(new PropertyValueFactory<>("sessionTime"));
        colSessionMemberName.setCellValueFactory(new PropertyValueFactory<>("memberName"));
        colSessionPlanDescription.setCellValueFactory(new PropertyValueFactory<>("workoutPlanDescription"));
        colSessionStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        System.out.println("Trainer Sessions Table columns setup complete.");
    }

    private void setupWorkoutPlanTableColumns() {
        if (tblTrainerWorkoutPlans == null || colPlanDescription == null) {
            System.err.println("Workout Plan Table or Columns not injected in TrainerDashboardController.");
            return;
        }
        colPlanDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colPlanDifficulty.setCellValueFactory(new PropertyValueFactory<>("difficultyLevel"));
        colPlanDuration.setCellValueFactory(new PropertyValueFactory<>("duration"));
        System.out.println("Trainer Workout Plans Table columns setup complete.");
    }

    // Eğitmene özel seansları ve planları yükler
    private void loadTrainerSpecificData() {
        if (loggedInTrainerId <= 0) {
            System.err.println("Trainer ID not set for loadTrainerSpecificData.");
            if (lblTrainerWelcome != null) lblTrainerWelcome.setText("Error loading data: Trainer ID not available.");
            return;
        }
        System.out.println("Loading trainer specific data for Trainer ID: " + loggedInTrainerId);

        // Eğitmenin seanslarını yükle
        if (workoutSessionDAO != null && tblTrainerSessions != null) {
            // try-catch (SQLException) kaldırıldı, çünkü DAO kendi içinde yakalıyor.
            // WorkoutSessionDAO'da getSessionsByTrainerId metodu SQLException fırlatmamalı.
            ObservableList<WorkoutSession> trainerSessions = workoutSessionDAO.getSessionsByTrainerId(loggedInTrainerId); // Trainer ID'ye göre seansları al
            tblTrainerSessions.setItems(trainerSessions);
            System.out.println("Trainer sessions loaded. Total: " + (trainerSessions != null ? trainerSessions.size() : 0));

            // Eğer DAO hata yakalayıp boş liste döndürdüyse, burada hata mesajı gösterebiliriz (isteğe bağlı)
            // Örneğin: if (trainerSessions == null || trainerSessions.isEmpty()) { showMessage("No sessions found or error loading."); }

        } else {
            System.err.println("WorkoutSessionDAO or tblTrainerSessions is null, cannot load sessions.");
        }


        // Eğitmenin antrenman planlarını yükle
        if (workoutPlanDAO != null && tblTrainerWorkoutPlans != null) {
            // try-catch (SQLException) kaldırıldı, çünkü DAO kendi içinde yakalıyor.
            // WorkoutPlanDAO'da getPlansByTrainerId metodu SQLException fırlatmamalı.
            ObservableList<WorkoutPlans> trainerPlans = workoutPlanDAO.getPlansByTrainerId(loggedInTrainerId); // Trainer ID'ye göre planları al
            tblTrainerWorkoutPlans.setItems(trainerPlans);
            System.out.println("Trainer workout plans loaded. Total: " + (trainerPlans != null ? trainerPlans.size() : 0));

            // Eğer DAO hata yakalayıp boş liste döndürdüyse, burada hata mesajı gösterebiliriz (isteğe bağlı)
            // Örneğin: if (trainerPlans == null || trainerPlans.isEmpty()) { showMessage("No plans found or error loading."); }
        } else {
            System.err.println("WorkoutPlanDAO or tblTrainerWorkoutPlans is null, cannot load workout plans.");
        }
    }

    // Hata/Bilgi mesajları için yardımcı metod (TrainerDashboardController için merkezi Alert)
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // handleLogout metodu (Trainer dashboard'da Logout butonu varsa) - KORUNDU ve PUBLIC YAPILDI
    @FXML
    public void handleLogout(ActionEvent event) {
        Stage currentStage = (Stage) btnLogout.getScene().getWindow();
        currentStage.close();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
            Parent root = loader.load();
            Stage loginStage = new Stage();
            loginStage.setScene(new Scene(root));
            loginStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            // Hata mesajı göstermek istersen:
            new Alert(Alert.AlertType.ERROR, "Giriş ekranı yüklenemedi:\n" + e.getMessage())
                    .showAndWait();
        }
    }


}