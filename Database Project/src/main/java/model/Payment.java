package model;

import java.time.LocalDate; // Tarih alanları için

public class Payment {
    private int paymentID;
    private int memberID; // Foreign Key to Member table
    private double amount;
    private LocalDate paymentDate;
    private String paymentMethod; // "Credit Card", "Cash", "EFT", etc.
    private String status; // "Completed", "Pending", "Failed", etc.

    // TableView'de üye adını göstermek için (DAO'da JOIN ile doldurulacak)
    private String memberName;

    // Tam constructor (Veritabanından okuma için)
    public Payment(int paymentID, int memberID, double amount, LocalDate paymentDate, String paymentMethod, String status, String memberName) {
        this.paymentID = paymentID;
        this.memberID = memberID;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.memberName = memberName;
    }

    // Yeni ödeme eklerken kullanılacak constructor (ID ve memberName olmadan)
    public Payment(int memberID, double amount, LocalDate paymentDate, String paymentMethod, String status) {
        this.memberID = memberID;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.status = status;
    }

    // Boş constructor (isteğe bağlı)
    public Payment() {
    }

    // Getter ve Setter metodları
    public int getPaymentID() {
        return paymentID;
    }

    public void setPaymentID(int paymentID) {
        this.paymentID = paymentID;
    }

    public int getMemberID() {
        return memberID;
    }

    public void setMemberID(int memberID) {
        this.memberID = memberID;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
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

    @Override
    public String toString() {
        return "PaymentID: " + paymentID + " - Amount: " + amount + " - Date: " + paymentDate;
    }
}