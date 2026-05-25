package data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String BASE_URL = "jdbc:mysql://localhost:3306/?connectTimeout=1000&socketTimeout=2000";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/cybermouse_db?connectTimeout=1000&socketTimeout=2000";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    public DatabaseConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC driver belum ditemukan. Pastikan mysql-connector-j ada di folder lib.");
        }
    }

    public void createDatabaseIfNotExists() {
        try (Connection conn = DriverManager.getConnection(BASE_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS cybermouse_db");
            System.out.println("[DB] Database 'cybermouse_db' berhasil dipastikan/dibuat!");
        } catch (SQLException e) {
            System.err.println("[DB] Gagal membuat database secara otomatis: " + e.getMessage());
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }
}
