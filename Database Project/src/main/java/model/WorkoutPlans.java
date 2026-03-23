package model;

public class WorkoutPlans {
    private int planID;
    private int trainerID;
    private String description;
    private String difficultyLevel;
    private int duration; // Dakika cinsinden

    // TableView'de göstermek için (isteğe bağlı, DAO'da JOIN ile doldurulabilir)
    private String trainerName;

    // Constructorlar
    public WorkoutPlans() {
    }

    // Tüm alanları içeren constructor (DAO'dan okuma için)
    public WorkoutPlans(int planID, int trainerID, String description, String difficultyLevel, int duration, String trainerName) {
        this.planID = planID;
        this.trainerID = trainerID;
        this.description = description;
        this.difficultyLevel = difficultyLevel;
        this.duration = duration;
        this.trainerName = trainerName;
    }

    // Yeni plan eklerken kullanılacak constructor (trainerName olmadan)
    public WorkoutPlans(int trainerID, String description, String difficultyLevel, int duration) {
        this.trainerID = trainerID;
        this.description = description;
        this.difficultyLevel = difficultyLevel;
        this.duration = duration;
    }

    // Sadece ID ve Açıklama (ComboBox için bir seçenek)
    public WorkoutPlans(int planID, String description) {
        this.planID = planID;
        this.description = description;
    }


    // Getter ve Setter metodları
    public int getPlanID() {
        return planID;
    }

    public void setPlanID(int planID) {
        this.planID = planID;
    }

    public int getTrainerID() {
        return trainerID;
    }

    public void setTrainerID(int trainerID) {
        this.trainerID = trainerID;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(String difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getTrainerName() {
        return trainerName;
    }

    public void setTrainerName(String trainerName) {
        this.trainerName = trainerName;
    }

    // ComboBox'ta okunabilir bir şekilde göstermek için (isteğe bağlı)
    @Override
    public String toString() {
        return description + (trainerName != null ? " (by " + trainerName + ")" : "");
    }
}
