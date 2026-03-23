package model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;

public class WorkoutSessionDAO {

    public ObservableList<WorkoutSession> getAllWorkoutSessions() {
        ObservableList<WorkoutSession> sessionList = FXCollections.observableArrayList();
        String sql = "SELECT ws.SessionID, ws.MemberID, m.Name AS MemberName, " +
                "ws.TrainerID, t.Name AS TrainerName, ws.SessionDate, ws.SessionTime, " +
                "ws.WorkoutPlan AS WorkoutPlanDescription, ws.Status " +
                "FROM WorkoutSession ws " +
                "JOIN Member m ON ws.MemberID = m.MemberID " +
                "LEFT JOIN Trainer t ON ws.TrainerID = t.TrainerID " +
                "ORDER BY ws.SessionDate DESC, ws.SessionTime DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Integer trainerIdResult = rs.getObject("TrainerID") != null ? rs.getInt("TrainerID") : null;
                String trainerNameResult = rs.getString("TrainerName");

                sessionList.add(new WorkoutSession(
                        rs.getInt("SessionID"),
                        rs.getInt("MemberID"),
                        trainerIdResult, // Değişken adı düzeltildi
                        rs.getDate("SessionDate").toLocalDate(),
                        rs.getTime("SessionTime").toLocalTime(),
                        rs.getString("WorkoutPlanDescription"),
                        rs.getString("Status"),
                        rs.getString("MemberName"),
                        trainerNameResult // Değişken adı düzeltildi
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all workout sessions: " + e.getMessage());
            e.printStackTrace();
        }
        return sessionList;
    }

    // YENİ EKLENEN METOD: Belirli bir üyeye ait seansları getirir
    public ObservableList<WorkoutSession> getSessionsByMemberId(int memberId) {
        ObservableList<WorkoutSession> sessionList = FXCollections.observableArrayList();
        String sql = "SELECT ws.SessionID, ws.MemberID, m.Name AS MemberName, " +
                "ws.TrainerID, t.Name AS TrainerName, ws.SessionDate, ws.SessionTime, " +
                "ws.WorkoutPlan AS WorkoutPlanDescription, ws.Status " +
                "FROM WorkoutSession ws " +
                "JOIN Member m ON ws.MemberID = m.MemberID " +
                "LEFT JOIN Trainer t ON ws.TrainerID = t.TrainerID " +
                "WHERE ws.MemberID = ? " +
                "ORDER BY ws.SessionDate DESC, ws.SessionTime DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Integer trainerIdResult = rs.getObject("TrainerID") != null ? rs.getInt("TrainerID") : null;
                    String trainerNameResult = rs.getString("TrainerName");

                    sessionList.add(new WorkoutSession(
                            rs.getInt("SessionID"),
                            rs.getInt("MemberID"),
                            trainerIdResult,
                            rs.getDate("SessionDate").toLocalDate(),
                            rs.getTime("SessionTime").toLocalTime(),
                            rs.getString("WorkoutPlanDescription"),
                            rs.getString("Status"),
                            rs.getString("MemberName"),
                            trainerNameResult
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting sessions by member ID: " + e.getMessage());
            e.printStackTrace();
        }
        return sessionList;
    }

    // YENİ EKLENEN METOD: Belirli bir eğitmene ait seansları getirir
    public ObservableList<WorkoutSession> getSessionsByTrainerId(int trainerId) {
        ObservableList<WorkoutSession> sessionList = FXCollections.observableArrayList();
        String sql = "SELECT ws.SessionID, ws.MemberID, m.Name AS MemberName, " +
                "ws.TrainerID, t.Name AS TrainerName, ws.SessionDate, ws.SessionTime, " +
                "ws.WorkoutPlan AS WorkoutPlanDescription, ws.Status " +
                "FROM WorkoutSession ws " +
                "JOIN Member m ON ws.MemberID = m.MemberID " +
                "JOIN Trainer t ON ws.TrainerID = t.TrainerID " + // Eğitmen olduğu kesin olduğu için INNER JOIN
                "WHERE ws.TrainerID = ? " +
                "ORDER BY ws.SessionDate DESC, ws.SessionTime DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, trainerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sessionList.add(new WorkoutSession(
                            rs.getInt("SessionID"),
                            rs.getInt("MemberID"),
                            rs.getInt("TrainerID"), // TrainerID burada null olamaz
                            rs.getDate("SessionDate").toLocalDate(),
                            rs.getTime("SessionTime").toLocalTime(),
                            rs.getString("WorkoutPlanDescription"),
                            rs.getString("Status"),
                            rs.getString("MemberName"),
                            rs.getString("TrainerName")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting sessions by trainer ID: " + e.getMessage());
            e.printStackTrace();
        }
        return sessionList;
    }

    public void addWorkoutSession(WorkoutSession session) throws SQLException {
        String sql = "INSERT INTO WorkoutSession (MemberID, TrainerID, SessionDate, SessionTime, WorkoutPlan, Status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        DBUtil.executeUpdatePrepared(sql,
                session.getMemberID(),
                session.getTrainerID(),
                session.getSessionDate(),
                Time.valueOf(session.getSessionTime()),
                session.getWorkoutPlanDescription(),
                session.getStatus()
        );
    }

    public void updateWorkoutSession(WorkoutSession session) throws SQLException {
        String sql = "UPDATE WorkoutSession SET MemberID = ?, TrainerID = ?, SessionDate = ?, SessionTime = ?, " +
                "WorkoutPlan = ?, Status = ? WHERE SessionID = ?";
        DBUtil.executeUpdatePrepared(sql,
                session.getMemberID(),
                session.getTrainerID(),
                session.getSessionDate(),
                Time.valueOf(session.getSessionTime()),
                session.getWorkoutPlanDescription(),
                session.getStatus(),
                session.getSessionID()
        );
    }

    public void deleteWorkoutSession(int sessionID) throws SQLException {
        String sql = "DELETE FROM WorkoutSession WHERE SessionID = ?";
        DBUtil.executeUpdatePrepared(sql, sessionID);
    }
}