package model;

public class Trainer {
    private int trainerId;
    private String name;
    private String specialty;
    private String email;
    private String phone;
    private String availabilityStatus;
    private String username;     // YENİ EKLENDİ
    private String passwordHash; // YENİ EKLENDİ

    public Trainer() { }

    /** Tüm alanları içeren constructor (8 parametre) */
    public Trainer(int trainerId,
                   String name,
                   String specialty,
                   String email,
                   String phone,
                   String availabilityStatus,
                   String username,
                   String passwordHash) {
        this.trainerId = trainerId;
        this.name = name;
        this.specialty = specialty;
        this.email = email;
        this.phone = phone;
        this.availabilityStatus = availabilityStatus;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    /** Admin panelindeki ekleme/güncelleme için (7 parametre) */
    public Trainer(int trainerId,
                   String name,
                   String specialty,
                   String email,
                   String phone,
                   String availabilityStatus,
                   String username) {
        this(trainerId, name, specialty, email, phone, availabilityStatus, username, "");
    }

    // Getter / setter’lar

    public int getTrainerId() { return trainerId; }
    public void setTrainerId(int trainerId) { this.trainerId = trainerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(String availabilityStatus) { this.availabilityStatus = availabilityStatus; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    @Override
    public String toString() {
        return name + " (ID: " + trainerId + ")";
    }
}
