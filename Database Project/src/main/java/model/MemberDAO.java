package model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class MemberDAO {

    public ObservableList<Member> getAllMembers() {
        ObservableList<Member> memberList = FXCollections.observableArrayList();
        // Tüm sütunları çekiyoruz. Listeleme için PasswordHash genelde çekilmez veya kullanılmaz.
        String sql = "SELECT MemberID, Name, Email, Phone, DOB, Address, MembershipType, JoinDate, ExpiryDate, Username FROM Member ORDER BY Name";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                LocalDate dob = rs.getDate("DOB") != null ? rs.getDate("DOB").toLocalDate() : null;
                LocalDate joinDate = rs.getDate("JoinDate") != null ? rs.getDate("JoinDate").toLocalDate() : null;
                LocalDate expiryDate = rs.getDate("ExpiryDate") != null ? rs.getDate("ExpiryDate").toLocalDate() : null;

                // Member constructor'ına (passwordHash olmayan veya null geçilebilen versiyonuna) PasswordHash hariç alanları gönderiyoruz.
                // Member sınıfında uygun constructor olduğundan emin olun.
                memberList.add(new Member(
                        rs.getInt("MemberID"),
                        rs.getString("Name"),
                        rs.getString("Email"),
                        rs.getString("Phone"),
                        dob,
                        rs.getString("Address"),
                        rs.getString("MembershipType"),
                        joinDate,
                        expiryDate,
                        rs.getString("Username")
                        // PasswordHash DAO'dan çekilmediği/listeleme için kullanılmadığı için buraya dahil edilmez.
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all members: " + e.getMessage());
            e.printStackTrace();
        }
        return memberList;
    }

    // Belirli bir üyeyi ID'sine göre getirir (Login harici kullanım için)
    // LoginController PasswordHash'i çekmek için doğrudan sorgu kullanıyor.
    public Member getMemberById(int memberId) throws SQLException {
        // PasswordHash'i de çekiyoruz, Member nesnesi bu bilgiyi içerebilir.
        String sql = "SELECT MemberID, Name, Email, Phone, DOB, Address, MembershipType, JoinDate, ExpiryDate, Username, PasswordHash " +
                "FROM Member WHERE MemberID = ?";
        Member member = null;
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LocalDate dob = rs.getDate("DOB") != null ? rs.getDate("DOB").toLocalDate() : null;
                    LocalDate joinDate = rs.getDate("JoinDate") != null ? rs.getDate("JoinDate").toLocalDate() : null;
                    LocalDate expiryDate = rs.getDate("ExpiryDate") != null ? rs.getDate("ExpiryDate").toLocalDate() : null;
                    member = new Member(
                            rs.getInt("MemberID"),
                            rs.getString("Name"),
                            rs.getString("Email"),
                            rs.getString("Phone"),
                            dob,
                            rs.getString("Address"),
                            rs.getString("MembershipType"),
                            joinDate,
                            expiryDate,
                            rs.getString("Username"),
                            rs.getString("PasswordHash") // PasswordHash çekiliyor
                    );
                }
            }
        }
        return member;
    }

    // YENİ EKLENEN METOD: Üyenin profil bilgilerini günceller (Şifre hariç)
    public void updateMemberProfile(Member member) throws SQLException {
        // Sadece profil bilgilerini güncelle (isim, parola, üyelik tipi gibi şeyler hariç)
        String sql = "UPDATE Member SET Email = ?, Phone = ?, Address = ? WHERE MemberID = ?";
        DBUtil.executeUpdatePrepared(sql,
                member.getEmail(),
                member.getPhone(),
                member.getAddress(),
                member.getMemberID()
        );
    }

    // Member eklerken, Member nesnesi username ve hashlenmiş passwordHash'i içermeli.
    // Veya PasswordHash DAO metoduna ayrı bir parametre olarak gönderilebilir.
    // Mevcut kodunda passwordHash'i ayrı parametre olarak alıyor, bu da olur.
    public void addMember(Member member, String passwordHash) throws SQLException {
        String sql = "INSERT INTO Member (Name, Email, Phone, DOB, Address, MembershipType, JoinDate, ExpiryDate, Username, PasswordHash) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        DBUtil.executeUpdatePrepared(sql,
                member.getName(),
                member.getEmail(),
                member.getPhone(),
                member.getDob(),
                member.getAddress(),
                member.getMembershipType(),
                member.getJoinDate(),
                member.getExpiryDate(),
                member.getUsername(),
                passwordHash // Hashlenmiş parola
        );
    }

    // Admin'in tüm Member alanlarını (şifre dahil) güncelleyebilmesi için bir metot (isteğe bağlı, mevcut UI'da yok)
    // AdminDashboardController bu metodu çağırıyor olmalıydı.
    public void updateMember(Member member) throws SQLException {
        String sql;
        // Eğer passwordHash alanı doluysa (yani şifre güncelleniyorsa)
        if (member.getPasswordHash() != null && !member.getPasswordHash().isEmpty()) {
            sql = "UPDATE Member SET Name = ?, Email = ?, Phone = ?, DOB = ?, Address = ?, MembershipType = ?, JoinDate = ?, ExpiryDate = ?, Username = ?, PasswordHash = ? " +
                    "WHERE MemberID = ?";
            DBUtil.executeUpdatePrepared(
                    sql,
                    member.getName(),
                    member.getEmail(),
                    member.getPhone(),
                    member.getDob(),
                    member.getAddress(),
                    member.getMembershipType(),
                    member.getJoinDate(),
                    member.getExpiryDate(),
                    member.getUsername(),
                    member.getPasswordHash(), // Yeni hashlenmiş parola
                    member.getMemberID()
            );
        } else {
            // Şifre değiştirilmiyorsa, PasswordHash'i güncelleme
            sql = "UPDATE Member SET Name = ?, Email = ?, Phone = ?, DOB = ?, Address = ?, MembershipType = ?, JoinDate = ?, ExpiryDate = ?, Username = ? " +
                    "WHERE MemberID = ?";
            DBUtil.executeUpdatePrepared(
                    sql,
                    member.getName(),
                    member.getEmail(),
                    member.getPhone(),
                    member.getDob(),
                    member.getAddress(),
                    member.getMembershipType(),
                    member.getJoinDate(),
                    member.getExpiryDate(),
                    member.getUsername(),
                    member.getMemberID()
            );
        }
    }


    // deleteMember metodu eklendi. AdminDashboardController bu metodu çağırıyor olmalıydı.
    public void deleteMember(int memberID) throws SQLException {
        String sql = "DELETE FROM Member WHERE MemberID = ?";
        DBUtil.executeUpdatePrepared(sql, memberID);
    }

}