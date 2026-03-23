package com.example.data_proje;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.Parent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.MemberDashboardController;
import model.TrainerDashboardController; // <<-- BU SATIR EKLENDİ
import util.DBUtil;
// import util.PasswordHashingUtil; // Hashleme yardımcı sınıfı - şimdilik dahil değil

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginController {
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblStatus;

    @FXML
    private void handleLogin(ActionEvent event) {
        String usernameInput = txtUsername.getText().trim();
        String passwordInput = txtPassword.getText().trim();

        if (usernameInput.isEmpty() || passwordInput.isEmpty()) {
            lblStatus.setText("Please enter username and password.");
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            boolean loggedIn = false;

            // 1. Admin Kontrolü
            String adminSql = "SELECT AdminID FROM Admin WHERE Username = ? AND Password = ?";
            try (PreparedStatement psAdmin = conn.prepareStatement(adminSql)) {
                psAdmin.setString(1, usernameInput);
                psAdmin.setString(2, passwordInput);
                ResultSet rsAdmin = psAdmin.executeQuery();
                if (rsAdmin.next()) {
                    lblStatus.setText("Admin login successful!");
                    loadGenericDashboard("AdminDashboard.fxml", "Admin Dashboard");
                    closeLoginWindow();
                    loggedIn = true;
                    return;
                }
            }

            // 2. Trainer Kontrolü (Hashsiz karşılaştırma - geçici)
            String trainerSql = "SELECT TrainerID, Name, PasswordHash FROM Trainer WHERE Username = ?";
            try (PreparedStatement psTrainer = conn.prepareStatement(trainerSql)) {
                psTrainer.setString(1, usernameInput);
                ResultSet rsTrainer = psTrainer.executeQuery();

                if (rsTrainer.next()) {
                    String storedPasswordHashOrPlain = rsTrainer.getString("PasswordHash");
                    if (passwordInput.equals(storedPasswordHashOrPlain)) { // Şimdilik düz metin karşılaştırma
                        lblStatus.setText("Trainer login successful!");
                        int loggedInTrainerId = rsTrainer.getInt("TrainerID");
                        String trainerName = rsTrainer.getString("Name");

                        loadTrainerDashboard("TrainerDashboard.fxml", loggedInTrainerId, trainerName, usernameInput);
                        closeLoginWindow();
                        loggedIn = true;
                        return;
                    } else {
                        lblStatus.setText("Invalid username or password.");
                        loggedIn = false;
                    }
                } else {
                    loggedIn = false;
                }
            } catch (SQLException e) {
                System.err.println("Trainer login SQL Exception during query: " + e.getMessage());
                loggedIn = false;
            }


            // 3. Member Kontrolü (Hashsiz karşılaştırma - geçici)
            if (!loggedIn) {
                String memberSql = "SELECT MemberID, Name, PasswordHash FROM Member WHERE Username = ?";
                try (PreparedStatement psMember = conn.prepareStatement(memberSql)) {
                    psMember.setString(1, usernameInput);
                    ResultSet rsMember = psMember.executeQuery();

                    if (rsMember.next()) {
                        String storedPasswordHashOrPlain = rsMember.getString("PasswordHash");
                        if (passwordInput.equals(storedPasswordHashOrPlain)) { // Şimdilik düz metin karşılaştırma
                            lblStatus.setText("Member login successful!");
                            int loggedInMemberId = rsMember.getInt("MemberID");
                            String memberFullName = rsMember.getString("Name");
                            loadMemberDashboard("MemberDashboard.fxml", loggedInMemberId, usernameInput, memberFullName);
                            closeLoginWindow();
                            loggedIn = true;
                            return;
                        } else {
                            lblStatus.setText("Invalid username or password.");
                            loggedIn = false;
                        }
                    } else {
                        loggedIn = false;
                    }
                }
            }


            if (!loggedIn) {
                lblStatus.setText("Invalid username or password.");
            }

        } catch (SQLException e) {
            System.err.println("Database connection or general SQL error in handleLogin:");
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            showAlert(Alert.AlertType.ERROR, "Database Error", "An error occurred while connecting to the database.");
            e.printStackTrace();
        } catch (IOException e) {
            System.err.println("Error loading dashboard FXML:");
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Loading Error", "An error occurred while loading the dashboard screen.");
            System.err.println("Error loading dashboard FXML:");
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("An unexpected error occurred during login:");
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "An unexpected error occurred during login. Please try again.");
        }
    }

    private void loadGenericDashboard(String fxmlFile, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxmlFile));
        Parent root = loader.load();
        Stage dashboardStage = new Stage();
        dashboardStage.setTitle(title);
        dashboardStage.setScene(new Scene(root));
        dashboardStage.show();
    }

    private void loadMemberDashboard(String fxmlFile, int memberId, String loginUsername, String memberFullName) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxmlFile));
        Parent root = loader.load();
        MemberDashboardController controller = loader.getController();
        if (controller != null) {
            controller.initData(memberId, loginUsername, memberFullName);
        } else {
            System.err.println("MemberDashboardController could not be loaded from " + fxmlFile);
            showAlert(Alert.AlertType.ERROR, "Loading Error", "Error initializing member dashboard.");
            return;
        }
        Stage dashboardStage = new Stage();
        dashboardStage.setTitle("Member Dashboard - " + memberFullName);
        dashboardStage.setScene(new Scene(root));
        dashboardStage.show();
    }

    private void loadTrainerDashboard(String fxmlFile, int trainerId, String trainerName, String loginUsername) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxmlFile));
        Parent root = loader.load();
        // loader.getController() Object döndürür, TrainerDashboardController'a cast etmeli
        TrainerDashboardController controller = loader.getController(); // <<-- Burası TrainerDashboardController'ı bulamıyordu
        if (controller != null) {
            controller.initData(trainerId, trainerName, loginUsername); // <<-- Burası initData metodunu bulamıyordu
        } else {
            System.err.println("TrainerDashboardController could not be loaded from " + fxmlFile + ". Make sure it exists and has a controller set in the FXML.");
            showAlert(Alert.AlertType.ERROR, "Loading Error", "Error initializing trainer dashboard.");
            return;
        }
        Stage dashboardStage = new Stage();
        dashboardStage.setTitle("Trainer Dashboard - " + trainerName);
        dashboardStage.setScene(new Scene(root));
        dashboardStage.show();
    }

    private void closeLoginWindow() {
        Stage stage = (Stage) txtUsername.getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}