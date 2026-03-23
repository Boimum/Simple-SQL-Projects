package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DBUtil {
    // SQL Server Authentication kullanıyorsanız ve kullanıcı adı/şifre sağlıyorsanız,
    // integratedSecurity=false eklemek veya hiç belirtmemek genellikle çalışır.
    // Eğer Windows Authentication kullanmak istiyorsanız, URL'de integratedSecurity=true olmalı
    // ve getConnection metodunda kullanıcı adı/şifre gönderilmemelidir.
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=GymDB;encrypt=true;trustServerCertificate=true;integratedSecurity=false;";
    private static final String USER = "gymadmin"; // SQL Server kullanıcı adınız
    private static final String PASSWORD = "1234";  // SQL Server şifreniz

    static {
        try {
            // JDBC sürücüsünü yükle
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("MS SQL JDBC Driver bulunamadı! Proje kütüphanelerini kontrol edin.");
            // Uygulamanın bu noktada daha belirgin bir şekilde hata vermesi veya sonlanması
            // geliştirme aşamasında daha faydalı olabilir.
            throw new RuntimeException("JDBC Driver not found. Lütfen sürücünün projeye eklendiğinden emin olun.", e);
        }
    }

    /**
     * Veritabanına yeni bir bağlantı oluşturur ve döndürür.
     * @return Connection nesnesi
     * @throws SQLException Bağlantı sırasında bir SQL hatası oluşursa
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Verilen SQL sorgusunu (SELECT) çalıştırır ve ResultSet döndürür.
     * DİKKAT: Bu metod Statement kullanır. Güvenlik ve performans için PreparedStatement
     * kullanılması önerilir. Ayrıca, bu metodun çağrıldığı yerde Connection, Statement ve
     * ResultSet kaynaklarının düzgün kapatılması gerekir.
     * @param query Çalıştırılacak SQL SELECT sorgusu
     * @param conn Kullanılacak veritabanı bağlantısı
     * @return Sorgu sonucunu içeren ResultSet
     * @throws SQLException Sorgu çalıştırılırken bir hata olursa
     */
    public static ResultSet executeQuery(String query, Connection conn) throws SQLException {
        Statement stmt = conn.createStatement();
        return stmt.executeQuery(query);
        // conn, stmt ve rs çağıran metod tarafından kapatılmalı
    }

    /**
     * Verilen SQL komutunu (INSERT, UPDATE, DELETE) çalıştırır.
     * DİKKAT: SQL Injection riski! String birleştirme ile SQL oluşturulmamalıdır.
     * ACİLEN PreparedStatement'e geçilmelidir!
     * @param sql Çalıştırılacak SQL komutu
     * @return Etkilenen satır sayısı
     * @throws SQLException Komut çalıştırılırken bir hata olursa
     */
    public static int executeUpdate(String sql) throws SQLException {
        try (Connection conn = getConnection(); // Her işlem için yeni bağlantı ve otomatik kapanma
             Statement stmt = conn.createStatement()) {
            return stmt.executeUpdate(sql);
        }
    }

    /**
     * PreparedStatement kullanarak güvenli bir şekilde INSERT, UPDATE, DELETE komutlarını çalıştırır.
     * @param sql Parametreli SQL komutu (örn: "INSERT INTO Users (name, email) VALUES (?, ?)")
     * @param params SQL komutundaki '?' işaretlerine karşılık gelen parametreler
     * @return Etkilenen satır sayısı
     * @throws SQLException Komut çalıştırılırken bir hata olursa
     */
    public static int executeUpdatePrepared(String sql, Object... params) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            return pstmt.executeUpdate();
        }
    }

    // Basit bir bağlantı testi için main metodu (isteğe bağlı)

    public static void main(String[] args) {
        try (Connection conn = DBUtil.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Veritabanına başarıyla bağlanıldı!");
                System.out.println("Database Product Name: " + conn.getMetaData().getDatabaseProductName());
                System.out.println("Database Product Version: " + conn.getMetaData().getDatabaseProductVersion());
            } else {
                System.out.println("Veritabanı bağlantısı kurulamadı.");
            }
        } catch (SQLException e) {
            System.err.println("Veritabanı bağlantı hatası: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
