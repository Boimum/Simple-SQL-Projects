package model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import util.DBUtil;
// import util.PasswordHashingUtil; // Parola hashleme - şimdilik dahil değil

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TrainerDAO {

    public ObservableList<Trainer> getAllTrainers() {
        ObservableList<Trainer> list = FXCollections.observableArrayList();
        // Username'i de çekiyoruz. PasswordHash genellikle listelemede gösterilmez veya çekilmez.
        String sql = "SELECT TrainerID, Name, Specialty, Email, Phone, AvailabilityStatus, Username FROM Trainer ORDER BY Name";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Trainer constructor'ını username dahil alanlarla çağırıyoruz.
                // PasswordHash listeleme için çekilmediğinden null geçiyoruz.
                list.add(new Trainer(
                        rs.getInt("TrainerID"),
                        rs.getString("Name"),
                        rs.getString("Specialty"),
                        rs.getString("Email"),
                        rs.getString("Phone"),
                        rs.getString("AvailabilityStatus"),
                        rs.getString("Username"), // Username çekiliyor
                        null // PasswordHash listeleme için null
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error in getAllTrainers: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    // YENİ METOT: Belirli bir availabilityStatus'a sahip trainerları getirir (Örn: 'Available') - BU METOT KALDIRILDI
    // public ObservableList<Trainer> getTrainersByAvailabilityStatus(String status) { /* ... */ }


    // Trainer eklerken, Trainer nesnesi Controller tarafından hashlenmiş username ve passwordHash'i içermeli.
    public void addTrainer(Trainer trainer) throws SQLException {
        // Controller'da hashleme yapıldığı varsayılıyor.
        // Eğer passwordHash Trainer nesnesinde boşsa, Controller hashlememiş demektir (HATA).
        if (trainer.getPasswordHash() == null || trainer.getPasswordHash().isEmpty()) {
            // Güvenlik: Şifre hashlenmeden buraya gelmemeli
            System.err.println("Security Warning: Attempted to add trainer with missing password hash.");
            throw new IllegalArgumentException("Password hash is missing for adding trainer.");
        }

        String sql = "INSERT INTO Trainer (Name, Specialty, Email, Phone, AvailabilityStatus, Username, PasswordHash) VALUES (?,?,?,?,?,?,?)";
        DBUtil.executeUpdatePrepared(
                sql,
                trainer.getName(),
                trainer.getSpecialty(),
                trainer.getEmail(),
                trainer.getPhone(),
                trainer.getAvailabilityStatus(),
                trainer.getUsername(),
                trainer.getPasswordHash() // Hashlenmiş parola
        );
    }

    // Trainer güncellerken, Trainer nesnesi güncel username ve (eğer şifre değiştirildiyse) yeni passwordHash'i içermeli.
    // Controller şifre alanı boşsa, Trainer nesnesine passwordHash'i null set etmeli.
    public void updateTrainer(Trainer trainer) throws SQLException {
        String sql;
        // Eğer Trainer nesnesindeki passwordHash alanı doluysa (Controller şifre alanına yeni değer girilmiş ve hashlenmişse)
        if (trainer.getPasswordHash() != null && !trainer.getPasswordHash().isEmpty()) {
            sql = "UPDATE Trainer SET Name=?, Specialty=?, Email=?, Phone=?, AvailabilityStatus=?, Username=?, PasswordHash=? WHERE TrainerID=?";
            DBUtil.executeUpdatePrepared(
                    sql,
                    trainer.getName(),
                    trainer.getSpecialty(),
                    trainer.getEmail(),
                    trainer.getPhone(),
                    trainer.getAvailabilityStatus(),
                    trainer.getUsername(),
                    trainer.getPasswordHash(), // Yeni hashlenmiş parola
                    trainer.getTrainerId()
            );
        } else {
            // Şifre değiştirilmiyorsa (Controller şifre alanını boş bıraktıysa ve null set ettiyse), PasswordHash'i güncelleme.
            sql = "UPDATE Trainer SET Name=?, Specialty=?, Email=?, Phone=?, AvailabilityStatus=?, Username=? WHERE TrainerID=?";
            DBUtil.executeUpdatePrepared(
                    sql,
                    trainer.getName(),
                    trainer.getSpecialty(),
                    trainer.getEmail(),
                    trainer.getPhone(),
                    trainer.getAvailabilityStatus(),
                    trainer.getUsername(),
                    trainer.getTrainerId()
            );
        }
    }

    public void deleteTrainer(int trainerId) throws SQLException {
        String sql = "DELETE FROM Trainer WHERE TrainerID=?";
        DBUtil.executeUpdatePrepared(sql, trainerId);
    }

    // Login Controller, PasswordHash'i çekmek için doğrudan sorgu kullanıyor, bu DAO metodu Login için kullanılmıyor.
    // Ancak başka bir yerde ID'ye göre Trainer nesnesini PasswordHash dahil getirmek gerekirse eklenebilir.
    public Trainer getTrainerById(int trainerId) throws SQLException {
        String sql = "SELECT TrainerID, Name, Specialty, Email, Phone, AvailabilityStatus, Username, PasswordHash FROM Trainer WHERE TrainerID = ?";
        Trainer trainer = null;
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, trainerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    trainer = new Trainer(
                            rs.getInt("TrainerID"),
                            rs.getString("Name"),
                            rs.getString("Specialty"),
                            rs.getString("Email"),
                            rs.getString("Phone"),
                            rs.getString("AvailabilityStatus"),
                            rs.getString("Username"),
                            rs.getString("PasswordHash")
                    );
                }
            }
        }
        return trainer;
    }
}