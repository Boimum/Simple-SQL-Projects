package model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class MembershipDAO {

    public ObservableList<Membership> getAllMemberships() {
        ObservableList<Membership> membershipList = FXCollections.observableArrayList();
        // Sorguya m.MembershipType AS MemberOriginalType eklendi
        String sql = "SELECT ms.MembershipID, ms.MemberID, m.Name AS MemberName, m.MembershipType AS MemberOriginalType, ms.StartDate, ms.EndDate, ms.Status " +
                "FROM Membership ms " +
                "JOIN Member m ON ms.MemberID = m.MemberID " +
                "ORDER BY ms.StartDate DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Membership constructor'ına MemberOriginalType da eklendi
                Membership m = new Membership(
                        rs.getInt("MembershipID"),
                        rs.getInt("MemberID"),
                        rs.getDate("StartDate").toLocalDate(),
                        rs.getDate("EndDate").toLocalDate(),
                        rs.getString("Status"),
                        rs.getString("MemberName"), // 6. parametre
                        rs.getString("MemberOriginalType") // 7. parametre olarak eklendi
                );
                membershipList.add(m);
            }
        } catch (SQLException e) {
            System.err.println("Error getting all memberships: " + e.getMessage());
            e.printStackTrace();
        }
        return membershipList;
    }

    // YENİ EKLENEN METOD
    public ObservableList<Membership> getMembershipsByMemberId(int memberId) {
        ObservableList<Membership> membershipList = FXCollections.observableArrayList();
        // Sorgu aynı kalacak, zaten MemberOriginalType çekiyordu
        String sql = "SELECT ms.MembershipID, ms.MemberID, m.Name AS MemberName, m.MembershipType AS MemberOriginalType, " +
                "ms.StartDate, ms.EndDate, ms.Status " +
                "FROM Membership ms " +
                "JOIN Member m ON ms.MemberID = m.MemberID " +
                "WHERE ms.MemberID = ? " +
                "ORDER BY ms.StartDate DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Membership constructor'ına MemberOriginalType da eklendi
                    Membership membership = new Membership(
                            rs.getInt("MembershipID"),
                            rs.getInt("MemberID"),
                            rs.getDate("StartDate").toLocalDate(),
                            rs.getDate("EndDate").toLocalDate(),
                            rs.getString("Status"),
                            rs.getString("MemberName"), // 6. parametre
                            rs.getString("MemberOriginalType") // 7. parametre olarak eklendi
                    );
                    membershipList.add(membership);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting memberships by member ID: " + e.getMessage());
            e.printStackTrace();
        }
        return membershipList;
    }


    public void addMembership(Membership membership) throws SQLException {
        // Bu metot, Membership modelinin 4 parametreli constructor'ını veya setter'larını kullanarak
        // oluşturulmuş bir Membership nesnesi almalı.
        // memberName veya memberMembershipType bu ekleme sırasında veritabanına kaydedilmez,
        // bunlar JOIN sonucu çekilen bilgilerdir.
        String sql = "INSERT INTO Membership (MemberID, StartDate, EndDate, Status) VALUES (?, ?, ?, ?)";
        DBUtil.executeUpdatePrepared(sql,
                membership.getMemberID(),
                membership.getStartDate(),
                membership.getEndDate(),
                membership.getStatus()
        );
    }

    public void updateMembership(Membership membership) throws SQLException {
        // Aynı şekilde, update ederken de memberName ve memberMembershipType kullanılmaz.
        String sql = "UPDATE Membership SET MemberID = ?, StartDate = ?, EndDate = ?, Status = ? " +
                "WHERE MembershipID = ?";
        DBUtil.executeUpdatePrepared(sql,
                membership.getMemberID(),
                membership.getStartDate(),
                membership.getEndDate(),
                membership.getStatus(),
                membership.getMembershipID()
        );
    }

    public void deleteMembership(int membershipID) throws SQLException {
        String sql = "DELETE FROM Membership WHERE MembershipID = ?";
        DBUtil.executeUpdatePrepared(sql, membershipID);
    }

    public int getActiveMembershipCount() {
        String sql = "SELECT COUNT(*) FROM Membership WHERE Status = 'Active'";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getExpiredMembershipCount() {
        String sql = "SELECT COUNT(*) FROM Membership WHERE Status = 'Expired'";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}