    package com.example.data_proje;

    import java.sql.*;
    public class DatabaseHelper {
        private static final String URL =
                "jdbc:sqlserver://localhost:1433;databaseName=GymDB;encrypt=true;trustServerCertificate=true;integratedSecurity=false;";
        private static final String USER = "gymadmin"; // replace with your username
        private static final String PASSWORD = "1234"; // replace with your password

        /**
         * Establishes and returns a database connection.
         */
        public static Connection getConnection() throws SQLException {
            // Load the SQL Server JDBC driver
            try {
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            } catch (ClassNotFoundException e) {

                System.err.println("JDBC Driver not found.");
                e.printStackTrace();
            }
            // Use DriverManager to get a connection (see Microsoft docs )
            return DriverManager.getConnection(URL, USER, PASSWORD);

        }
        /**
         * Executes a SQL SELECT query and returns a ResultSet.
         */
        public static ResultSet executeQuery(String query) throws SQLException {
            Connection conn = getConnection();
            Statement stmt = conn.createStatement();
            return stmt.executeQuery(query);
        }
        /**
         * Executes a SQL INSERT/UPDATE/DELETE command.
         */
        public static int executeUpdate(String sql) throws SQLException {
            try (Connection conn = getConnection();
                 Statement stmt = conn.createStatement()) {
                return stmt.executeUpdate(sql);
            }
        }
    }