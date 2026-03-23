package model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import util.DBUtil; // DBUtil sınıfınızın doğru pakette olduğundan emin olun

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class WorkoutPlanDAO {

    public ObservableList<WorkoutPlans> getAllWorkoutPlans() {
        ObservableList<WorkoutPlans> planList = FXCollections.observableArrayList();
        // Trainer adını da almak için Trainer tablosuyla JOIN yapıyoruz.
        String sql = "SELECT wp.PlanID, wp.TrainerID, t.Name AS TrainerName, wp.Description, wp.DifficultyLevel, wp.Duration " +
                "FROM WorkoutPlan wp " +
                "JOIN Trainer t ON wp.TrainerID = t.TrainerID " +
                "ORDER BY wp.Description";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // WorkoutPlan model sınıfınızda (int, int, String, String, int, String)
                // parametrelerini alan bir constructor olduğundan emin olun.
                planList.add(new WorkoutPlans(
                        rs.getInt("PlanID"),
                        rs.getInt("TrainerID"),
                        rs.getString("Description"),
                        rs.getString("DifficultyLevel"),
                        rs.getInt("Duration"),
                        rs.getString("TrainerName") // TrainerName DAO'dan geliyor
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all workout plans: " + e.getMessage());
            e.printStackTrace(); // Hatanın detaylarını konsolda göster
        }
        return planList;
    }

    // Belirli bir eğitmene ait antrenman planlarını getirir
    public ObservableList<WorkoutPlans> getPlansByTrainerId(int trainerId) {
        ObservableList<WorkoutPlans> planList = FXCollections.observableArrayList();
        String sql = "SELECT wp.PlanID, wp.TrainerID, t.Name AS TrainerName, wp.Description, wp.DifficultyLevel, wp.Duration " +
                "FROM WorkoutPlan wp " +
                "JOIN Trainer t ON wp.TrainerID = t.TrainerID " + // Eğitmenin adını almak için JOIN
                "WHERE wp.TrainerID = ? " +
                "ORDER BY wp.Description";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, trainerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    planList.add(new WorkoutPlans(
                            rs.getInt("PlanID"),
                            rs.getInt("TrainerID"),
                            rs.getString("Description"),
                            rs.getString("DifficultyLevel"),
                            rs.getInt("Duration"),
                            rs.getString("TrainerName") // Eğitmenin adı
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting plans by trainer ID (" + trainerId + "): " + e.getMessage());
            e.printStackTrace();
        }
        return planList;
    }

    public void addWorkoutPlan(WorkoutPlans plan) throws SQLException {
        String sql = "INSERT INTO WorkoutPlan (TrainerID, Description, DifficultyLevel, Duration) VALUES (?, ?, ?, ?)";
        DBUtil.executeUpdatePrepared(sql,
                plan.getTrainerID(),
                plan.getDescription(),
                plan.getDifficultyLevel(),
                plan.getDuration()
        );
    }

    public void updateWorkoutPlan(WorkoutPlans plan) throws SQLException {
        String sql = "UPDATE WorkoutPlan SET TrainerID = ?, Description = ?, DifficultyLevel = ?, Duration = ? " +
                "WHERE PlanID = ?";
        DBUtil.executeUpdatePrepared(sql,
                plan.getTrainerID(),
                plan.getDescription(),
                plan.getDifficultyLevel(),
                plan.getDuration(),
                plan.getPlanID()
        );
    }

    public void deleteWorkoutPlan(int planID) throws SQLException {
        String sql = "DELETE FROM WorkoutPlan WHERE PlanID = ?";
        DBUtil.executeUpdatePrepared(sql, planID);
    }
}
