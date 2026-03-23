package model;

import java.time.LocalDate;

public class Membership {
    private int membershipID;
    private int memberID; // Foreign Key to Member table
    private LocalDate startDate;
    private LocalDate endDate;
    private String status; // "Active" veya "Expired"

    // TableView'de üye adını göstermek için (DAO'da JOIN ile doldurulacak)
    private String memberName;
    // TableView'de üyenin kendi üyelik tipini (Member tablosundan) göstermek için
    private String memberMembershipType;


    // Constructorlar
    public Membership() {
    }

    // DAO'dan okuma ve TableView için kullanılacak ana constructor
    public Membership(int membershipID, int memberID, LocalDate startDate, LocalDate endDate, String status, String memberName, String memberMembershipType) {
        this.membershipID = membershipID;
        this.memberID = memberID;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.memberName = memberName;
        this.memberMembershipType = memberMembershipType;
    }

    // Yeni üyelik eklerken kullanılacak constructor (ID, memberName ve memberMembershipType olmadan)
    public Membership(int memberID, LocalDate startDate, LocalDate endDate, String status) {
        this.memberID = memberID;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }

    // Getter ve Setter metodları
    public int getMembershipID() {
        return membershipID;
    }

    public void setMembershipID(int membershipID) {
        this.membershipID = membershipID;
    }

    public int getMemberID() {
        return memberID;
    }

    public void setMemberID(int memberID) {
        this.memberID = memberID;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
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

    public String getMemberMembershipType() {
        return memberMembershipType;
    }

    public void setMemberMembershipType(String memberMembershipType) {
        this.memberMembershipType = memberMembershipType;
    }

    @Override
    public String toString() {
        return "MembershipID: " + membershipID + " for " + memberName + " (" + status + ")";
    }
}
