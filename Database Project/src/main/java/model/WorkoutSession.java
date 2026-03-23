package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class WorkoutSession {
    private int sessionID;
    private int memberID;
    private Integer trainerID; // Null olabileceği için Integer
    private LocalDate sessionDate;
    private LocalTime sessionTime;
    private String workoutPlanDescription; // dbo.WorkoutSession.WorkoutPlan sütununa karşılık gelecek
    private String status;

    // TableView'de göstermek için ek alanlar (DAO'da JOIN ile doldurulacak)
    private String memberName;
    private String trainerName; // Null olabilir

    // Constructorlar
    public WorkoutSession() {
    }

    // Veritabanından okuma ve TableView için kullanılacak constructor
    public WorkoutSession(int sessionID, int memberID, Integer trainerID, LocalDate sessionDate, LocalTime sessionTime, String workoutPlanDescription, String status, String memberName, String trainerName) {
        this.sessionID = sessionID;
        this.memberID = memberID;
        this.trainerID = trainerID;
        this.sessionDate = sessionDate;
        this.sessionTime = sessionTime;
        this.workoutPlanDescription = workoutPlanDescription;
        this.status = status;
        this.memberName = memberName;
        this.trainerName = trainerName;
    }

    // Yeni seans eklerken kullanılacak daha basit bir constructor (ID'ler ve isimler olmadan)
    public WorkoutSession(int memberID, Integer trainerID, LocalDate sessionDate, LocalTime sessionTime, String workoutPlanDescription, String status) {
        this.memberID = memberID;
        this.trainerID = trainerID;
        this.sessionDate = sessionDate;
        this.sessionTime = sessionTime;
        this.workoutPlanDescription = workoutPlanDescription;
        this.status = status;
    }


    // Getter ve Setter metodları
    public int getSessionID() {
        return sessionID;
    }

    public void setSessionID(int sessionID) {
        this.sessionID = sessionID;
    }

    public int getMemberID() {
        return memberID;
    }

    public void setMemberID(int memberID) {
        this.memberID = memberID;
    }

    public Integer getTrainerID() {
        return trainerID;
    }

    public void setTrainerID(Integer trainerID) {
        this.trainerID = trainerID;
    }

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(LocalDate sessionDate) {
        this.sessionDate = sessionDate;
    }

    public LocalTime getSessionTime() {
        return sessionTime;
    }

    public void setSessionTime(LocalTime sessionTime) {
        this.sessionTime = sessionTime;
    }

    public String getWorkoutPlanDescription() {
        return workoutPlanDescription;
    }

    public void setWorkoutPlanDescription(String workoutPlanDescription) {
        this.workoutPlanDescription = workoutPlanDescription;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getTrainerName() {
        return trainerName;
    }

    public void setTrainerName(String trainerName) {
        this.trainerName = trainerName;
    }

    // ComboBox'larda Member nesnelerini göstermek için toString (isteğe bağlı, daha iyi bir yol Member nesnesini saklayıp CellFactory kullanmak)
    // Şimdilik ComboBox'lar için MemberDAO ve TrainerDAO'dan sadece isim listeleri alacağız.
}
