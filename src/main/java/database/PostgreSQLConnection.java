package main.java.database;

// Import Connection dari java.sql (library standar JDBC) sebagai tipe koneksi database.
import java.sql.Connection;
// Import DriverManager dari java.sql (library standar JDBC) untuk membuka koneksi ke database.
import java.sql.DriverManager;
// Import SQLException dari java.sql (library standar JDBC) untuk menangani error database.
import java.sql.SQLException;

/**
 * Class PostgreSQLConnection.
 * Satu pintu untuk membuka koneksi JDBC ke database PostgreSQL (pgAdmin) aplikasi.
 *
 * Sebaiknya dipindahkan ke file konfigurasi atau environment variable
 * agar tidak ikut ter-commit ke repository.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public final class PostgreSQLConnection {
    // URL server lokal PostgreSQL di port 5432, database "Puziza".
    private static final String URL = "jdbc:postgresql://localhost:5432/Puziza";
    // Username untuk login ke database.
    private static final String USER = "gresia";
    // Password untuk login ke database.
    private static final String PASSWORD = "Gresia12";

    /** Constructor privat; kelas ini hanya berisi method statis. */
    private PostgreSQLConnection() {
    }

    /**
     * Membuka koneksi baru ke database.
     * Pemanggil wajib menutup koneksi setelah operasi selesai (gunakan try-with-resources).
     */
    public static Connection getConnection() throws SQLException {
        // Membuka koneksi menggunakan URL, username, dan password di atas.
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
