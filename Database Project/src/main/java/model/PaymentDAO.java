package model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import util.DBUtil; // DBUtil sınıfınızın doğru pakette olduğundan emin olun

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class PaymentDAO {

    // Tüm ödeme kayıtlarını Member adıyla birlikte getirir
    public ObservableList<Payment> getAllPayments() {
        ObservableList<Payment> paymentList = FXCollections.observableArrayList();
        // Member adını da almak için Member tablosuyla JOIN yapıyoruz.
        // Payment tablosunda MemberID NOT NULL olduğu için INNER JOIN yeterli.
        String sql = "SELECT p.PaymentID, p.MemberID, m.Name AS MemberName, p.Amount, p.PaymentDate, p.PaymentMethod, p.Status " +
                "FROM Payment p " +
                "JOIN Member m ON p.MemberID = m.MemberID " +
                "ORDER BY p.PaymentDate DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                paymentList.add(new Payment(
                        rs.getInt("PaymentID"),
                        rs.getInt("MemberID"),
                        rs.getDouble("Amount"),
                        rs.getDate("PaymentDate").toLocalDate(),
                        rs.getString("PaymentMethod"),
                        rs.getString("Status"),
                        rs.getString("MemberName") // MemberName DAO'dan geliyor
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all payments: " + e.getMessage());
            e.printStackTrace(); // Hatanın detaylarını konsolda göster
        }
        return paymentList;
    }

    // Belirli bir üyeye ait ödeme kayıtlarını getirir (İsteğe bağlı - Üye Dashboard için)
    public ObservableList<Payment> getPaymentsByMemberId(int memberId) {
        ObservableList<Payment> paymentList = FXCollections.observableArrayList();
        String sql = "SELECT p.PaymentID, p.MemberID, m.Name AS MemberName, p.Amount, p.PaymentDate, p.PaymentMethod, p.Status " +
                "FROM Payment p " +
                "JOIN Member m ON p.MemberID = m.MemberID " +
                "WHERE p.MemberID = ? " +
                "ORDER BY p.PaymentDate DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    paymentList.add(new Payment(
                            rs.getInt("PaymentID"),
                            rs.getInt("MemberID"),
                            rs.getDouble("Amount"),
                            rs.getDate("PaymentDate").toLocalDate(),
                            rs.getString("PaymentMethod"),
                            rs.getString("Status"),
                            rs.getString("MemberName")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting payments by member ID (" + memberId + "): " + e.getMessage());
            e.printStackTrace();
        }
        return paymentList;
    }


    // Yeni ödeme kaydı ekler
    public void addPayment(Payment payment) throws SQLException {
        // Payment nesnesi memberID, amount, paymentDate, paymentMethod, status içermeli
        String sql = "INSERT INTO Payment (MemberID, Amount, PaymentDate, PaymentMethod, Status) VALUES (?, ?, ?, ?, ?)";
        DBUtil.executeUpdatePrepared(sql,
                payment.getMemberID(),
                payment.getAmount(),
                payment.getPaymentDate(),
                payment.getPaymentMethod(),
                payment.getStatus()
        );
    }

    // Ödeme kaydını günceller
    public void updatePayment(Payment payment) throws SQLException {
        // Payment nesnesi tüm alanları içermeli (güncellenecek olanlar)
        String sql = "UPDATE Payment SET MemberID = ?, Amount = ?, PaymentDate = ?, PaymentMethod = ?, Status = ? " +
                "WHERE PaymentID = ?";
        DBUtil.executeUpdatePrepared(sql,
                payment.getMemberID(),
                payment.getAmount(),
                payment.getPaymentDate(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getPaymentID()
        );
    }

    // Ödeme kaydını siler
    public void deletePayment(int paymentID) throws SQLException {
        String sql = "DELETE FROM Payment WHERE PaymentID = ?";
        DBUtil.executeUpdatePrepared(sql, paymentID);
    }

    // Toplam gelir gibi raporlama metodları buraya eklenebilir (isteğe bağlı)
    public double getTotalRevenue() {
        String sql = "SELECT SUM(Amount) FROM Payment WHERE Status = 'Completed'"; // Sadece tamamlanmış ödemeler
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1); // İlk sütundaki SUM değerini al
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0; // Hata veya kayıt yoksa 0 döndür
    }
}