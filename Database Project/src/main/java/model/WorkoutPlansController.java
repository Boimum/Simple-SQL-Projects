package model;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import java.sql.SQLException;

public class WorkoutPlansController {

    @FXML private VBox rootVBoxWorkoutPlans;
    @FXML private TableView<WorkoutPlans> tblWorkoutPlans;
    @FXML private TableColumn<WorkoutPlans, Integer> colPlanID;
    @FXML private TableColumn<WorkoutPlans, String> colPlanTrainerName;
    @FXML private TableColumn<WorkoutPlans, String> colPlanDescription;
    @FXML private TableColumn<WorkoutPlans, String> colPlanDifficulty;
    @FXML private TableColumn<WorkoutPlans, Integer> colPlanDuration;

    @FXML private ComboBox<Trainer> comboPlanTrainer;
    @FXML private TextArea areaPlanDescription;
    @FXML private ComboBox<String> comboPlanDifficulty;
    @FXML private TextField txtPlanDuration;

    @FXML private Button btnAddPlan;
    @FXML private Button btnUpdatePlan;
    @FXML private Button btnDeletePlan;

    private WorkoutPlanDAO workoutPlanDAO;
    private TrainerDAO trainerDAO;

    private boolean initialDataLoaded = false;

    @FXML
    public void initialize() {
        // DAO nesnelerinin oluşturulduğundan emin oluyoruz.
        // Bu sınıfların (WorkoutPlanDAO, TrainerDAO) projenizde 'model' paketi altında
        // ve doğru içerikle bulunduğundan emin olun.
        workoutPlanDAO = new WorkoutPlanDAO();
        trainerDAO = new TrainerDAO();

        setupTableColumns();

        if (rootVBoxWorkoutPlans != null) {
            rootVBoxWorkoutPlans.visibleProperty().addListener((obs, oldIsVisible, newIsVisible) -> {
                if (newIsVisible) {
                    System.out.println("Workout Plans tab became visible, reloading data.");
                    refreshData();
                }
            });
            Platform.runLater(() -> {
                if (rootVBoxWorkoutPlans.isVisible() && !initialDataLoaded) {
                    System.out.println("Workout Plans tab is already visible after FXML load, performing initial data load.");
                    refreshData();
                }
            });
        } else {
            System.out.println("rootVBoxWorkoutPlans is null in initialize for WorkoutPlans, loading data directly.");
            refreshData();
        }

        tblWorkoutPlans.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        populateForm(newSelection); // newSelection WorkoutPlan tipinde olmalı
                    } else {
                        clearForm();
                    }
                });

        btnAddPlan.setOnAction(e -> handleAddPlan());
        btnUpdatePlan.setOnAction(e -> handleUpdatePlan());
        btnDeletePlan.setOnAction(e -> handleDeletePlan());
    }

    private void refreshData() {
        loadTrainerComboBox();
        loadWorkoutPlanData();
        initialDataLoaded = true;
    }

    private void setupTableColumns() {
        colPlanID.setCellValueFactory(new PropertyValueFactory<>("planID"));
        colPlanTrainerName.setCellValueFactory(new PropertyValueFactory<>("trainerName"));
        colPlanDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colPlanDifficulty.setCellValueFactory(new PropertyValueFactory<>("difficultyLevel"));
        colPlanDuration.setCellValueFactory(new PropertyValueFactory<>("duration"));
    }

    private void loadTrainerComboBox() {
        Trainer selectedTrainer = comboPlanTrainer.getValue();
        ObservableList<Trainer> trainers = trainerDAO.getAllTrainers(); // TrainerDAO'dan eğitmenleri al
        comboPlanTrainer.setItems(trainers);
        if (selectedTrainer != null && trainers != null) {
            trainers.stream()
                    .filter(t -> t != null && t.getTrainerId() == selectedTrainer.getTrainerId())
                    .findFirst()
                    .ifPresent(comboPlanTrainer::setValue);
        }

        comboPlanTrainer.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Trainer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.getName() == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " (ID: " + item.getTrainerId() + ")");
                }
            }
        });
        comboPlanTrainer.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Trainer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.getName() == null) {
                    setText(null);
                } else {
                    setText(item.getName());
                }
            }
        });
    }

    private void loadWorkoutPlanData() {
        ObservableList<WorkoutPlans> plans = workoutPlanDAO.getAllWorkoutPlans(); // WorkoutPlanDAO'dan planları al
        tblWorkoutPlans.setItems(plans);
        System.out.println("Workout plan data loaded. Total plans: " + (plans != null ? plans.size() : 0));
    }

    private void populateForm(WorkoutPlans plan) { // Parametre WorkoutPlan olmalı
        if (plan == null) return; // Ekstra güvenlik

        boolean trainerFound = false;
        if (comboPlanTrainer.getItems() != null) {
            for (Trainer trainer : comboPlanTrainer.getItems()) {
                // WorkoutPlan modelinde getTrainerID() metodu olmalı
                if (trainer != null && trainer.getTrainerId() == plan.getTrainerID()) {
                    comboPlanTrainer.setValue(trainer);
                    trainerFound = true;
                    break;
                }
            }
        }
        if(!trainerFound) comboPlanTrainer.getSelectionModel().clearSelection();

        // WorkoutPlan modelinde getDescription(), getDifficultyLevel(), getDuration() metodları olmalı
        areaPlanDescription.setText(plan.getDescription());
        comboPlanDifficulty.setValue(plan.getDifficultyLevel());
        txtPlanDuration.setText(String.valueOf(plan.getDuration()));
    }

    private void clearForm() {
        comboPlanTrainer.getSelectionModel().clearSelection();
        areaPlanDescription.clear();
        comboPlanDifficulty.getSelectionModel().clearSelection();
        txtPlanDuration.clear();
        tblWorkoutPlans.getSelectionModel().clearSelection();
    }

    private void handleAddPlan() {
        Trainer selectedTrainer = comboPlanTrainer.getValue();
        String description = areaPlanDescription.getText().trim();
        String difficulty = comboPlanDifficulty.getValue();
        String durationStr = txtPlanDuration.getText().trim();

        if (selectedTrainer == null || description.isEmpty() || difficulty == null || durationStr.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill in all fields.");
            return;
        }
        int duration;
        try {
            duration = Integer.parseInt(durationStr);
            if (duration <= 0) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Duration must be a positive number.");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Duration must be a valid number.");
            return;
        }
        // WorkoutPlan constructor'ının bu parametreleri aldığından emin ol
        WorkoutPlans newPlan = new WorkoutPlans(selectedTrainer.getTrainerId(), description, difficulty, duration);
        try {
            workoutPlanDAO.addWorkoutPlan(newPlan); // WorkoutPlanDAO'da addWorkoutPlan(WorkoutPlan plan) metodu olmalı
            showAlert(Alert.AlertType.INFORMATION, "Success", "Workout plan added successfully.");
            refreshData();
            clearForm();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to add workout plan: " + e.getMessage());
        }
    }

    private void handleUpdatePlan() {
        WorkoutPlans selectedPlan = tblWorkoutPlans.getSelectionModel().getSelectedItem();
        if (selectedPlan == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a plan to update.");
            return;
        }
        Trainer selectedTrainer = comboPlanTrainer.getValue();
        String description = areaPlanDescription.getText().trim();
        String difficulty = comboPlanDifficulty.getValue();
        String durationStr = txtPlanDuration.getText().trim();

        if (selectedTrainer == null || description.isEmpty() || difficulty == null || durationStr.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill in all fields.");
            return;
        }
        int duration;
        try {
            duration = Integer.parseInt(durationStr);
            if (duration <= 0) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Duration must be a positive number.");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Duration must be a valid number.");
            return;
        }
        // WorkoutPlan modelinde setTrainerID, setDescription, setDifficultyLevel, setDuration, setTrainerName metodları olmalı
        selectedPlan.setTrainerID(selectedTrainer.getTrainerId());
        selectedPlan.setDescription(description);
        selectedPlan.setDifficultyLevel(difficulty);
        selectedPlan.setDuration(duration);
        selectedPlan.setTrainerName(selectedTrainer.getName()); // Bu TableView'in anlık güncellenmesi için
        try {
            // WorkoutPlanDAO'da updateWorkoutPlan(WorkoutPlan plan) metodu olmalı
            workoutPlanDAO.updateWorkoutPlan(selectedPlan);
            showAlert(Alert.AlertType.INFORMATION, "Success", "Workout plan updated successfully.");
            refreshData();
            clearForm();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to update workout plan: " + e.getMessage());
        }
    }

    private void handleDeletePlan() {
        WorkoutPlans selectedPlan = tblWorkoutPlans.getSelectionModel().getSelectedItem();
        if (selectedPlan == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a plan to delete.");
            return;
        }
        Alert confirmationDialog = new Alert(Alert.AlertType.CONFIRMATION,
                // WorkoutPlan modelinde getDescription() metodu olmalı
                "Are you sure you want to delete this plan: " + selectedPlan.getDescription() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmationDialog.setTitle("Confirm Deletion");
        confirmationDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try {
                    // WorkoutPlanDAO'da deleteWorkoutPlan(int planID) ve WorkoutPlan modelinde getPlanID() metodu olmalı
                    workoutPlanDAO.deleteWorkoutPlan(selectedPlan.getPlanID());
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Workout plan deleted successfully.");
                    refreshData();
                    clearForm();
                } catch (SQLException e) {
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to delete workout plan: " + e.getMessage());
                }
            }
        });
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
