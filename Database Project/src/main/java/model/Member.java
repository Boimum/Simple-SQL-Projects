package model;

import java.time.LocalDate; // Tarih alanları için LocalDate kullanmak daha modern.

public class Member {
    private int memberID;
    private String name; // Veritabanındaki 'Name' sütununa karşılık gelir
    private String email;
    private String phone; // Eklendi, tabloda var
    private LocalDate dob; // Date of Birth - Eklendi, tabloda var
    private String address; // Eklendi, tabloda var
    private String membershipType; // Veritabanındaki 'MembershipType' sütununa karşılık gelir
    private LocalDate joinDate; // Veritabanındaki 'JoinDate' sütununa karşılık gelir
    private LocalDate expiryDate; // Veritabanındaki 'ExpiryDate' sütununa karşılık gelir
    private String username; // Eklendi, tabloda var (login için)
    private String passwordHash; // Eklendi, tabloda var (login için hashlenmiş parola)


    // Tam constructor (Veritabanından okuma ve tam detaylar için) - 11 PARAMETRELİ
    public Member(int memberID, String name, String email, String phone, LocalDate dob, String address,
                  String membershipType, LocalDate joinDate, LocalDate expiryDate, String username, String passwordHash) {
        this.memberID = memberID;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.dob = dob;
        this.address = address;
        this.membershipType = membershipType;
        this.joinDate = joinDate;
        this.expiryDate = expiryDate;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    // Admin panelinden ekleme/güncelleme için (ID DAO tarafından atanabilir, passwordHash DAO veya Controller'da hashlenir)
    // veya DAO metodu passwordHash'i ayrı alabilir. Bu constructor passwordHash almayan versiyon. - 10 PARAMETRELİ
    public Member(int memberID, String name, String email, String phone, LocalDate dob, String address,
                  String membershipType, LocalDate joinDate, LocalDate expiryDate, String username) {
        this.memberID = memberID;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.dob = dob;
        this.address = address;
        this.membershipType = membershipType;
        this.joinDate = joinDate;
        this.expiryDate = expiryDate;
        this.username = username;
        this.passwordHash = null; // Bu constructor kullanıldığında parola hash boş/null kalır
    }


    // TableView'da gösterilecek temel alanlar için constructor (PasswordHash hariç) - 4 PARAMETRELİ
    public Member(int memberID, String name, String email, String membershipType) {
        this.memberID = memberID;
        this.name = name;
        this.email = email;
        this.membershipType = membershipType;
        // Diğer alanlar varsayılan değerde kalır veya null
        this.phone = null;
        this.dob = null;
        this.address = null;
        this.joinDate = null;
        this.expiryDate = null;
        this.username = null;
        this.passwordHash = null;
    }

    // Boş constructor (isteğe bağlı)
    public Member() {
        // Boş constructor
    }


    // Getter ve Setter metodları
    public int getMemberID() {
        return memberID;
    }

    public void setMemberID(int memberID) {
        this.memberID = memberID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getMembershipType() {
        return membershipType;
    }

    public void setMembershipType(String membershipType) {
        this.membershipType = membershipType;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(LocalDate joinDate) {
        this.joinDate = joinDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    // PasswordHash'i set etmek için metot - AdminDashboardController'da kullanılıyor
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }


    // toString() metodu (debugging için faydalı olabilir)
    @Override
    public String toString() {
        return "Member{" +
                "memberID=" + memberID +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", username='" + username + '\'' + // Username eklendi
                ", membershipType='" + membershipType + '\'' +
                '}';
    }
}