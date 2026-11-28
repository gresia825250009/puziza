package main.java.controller;

// Import anotasi FXML dari JavaFX untuk menghubungkan tombol dan root dengan file FXML.
import javafx.fxml.FXML;
// Import FXMLLoader dari JavaFX untuk membaca file FXML tujuan.
import javafx.fxml.FXMLLoader;
// Import Scene dari JavaFX sebagai halaman visual di dalam window.
import javafx.scene.Scene;
// Import Stage dari JavaFX sebagai window yang dipakai ulang saat navigasi.
import javafx.stage.Stage;

/**
 * Class WelcomeController.
 * Controller halaman sambutan. Mengarahkan pengguna ke menu pelanggan
 * atau ke halaman login admin.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class WelcomeController {

    /** Aksi tombol pengguna: membuka daftar menu pizza. */
    @FXML
    private void handleUser() {
        // Memanggil changeScene untuk membuka user_menu.fxml dengan judul menu.
        changeScene("/main/resources/user_menu.fxml", "Puziza Pizza - Menu");
    }

    /** Aksi tombol admin: membuka halaman login. */
    @FXML
    private void handleAdmin() {
        // Memanggil changeScene untuk membuka login.fxml dengan judul login admin.
        changeScene("/main/resources/login.fxml", "Puziza Pizza - Admin Login");
    }

    /**
     * Memuat FXML tujuan, menambahkan stylesheet, lalu memasang Scene pada window saat ini.
     * Error hanya dicetak ke konsol.
     */
    private void changeScene(String resource, String title) {
        // Blok try untuk menangkap error saat memuat halaman.
        try {
            // Mengambil window tempat root berada.
            Stage stage = (Stage) root.getScene().getWindow();
            // Membuat loader untuk file FXML tujuan.
            FXMLLoader loader = new FXMLLoader(getClass().getResource(resource));
            // Memuat FXML dan membungkusnya dalam Scene berukuran 1000x650.
            Scene scene = new Scene(loader.load(), 1000, 650);
            // Menambahkan stylesheet CSS aplikasi.
            scene.getStylesheets().add(getClass().getResource("/main/resources/css/style.css").toExternalForm());
            // Memasang Scene pada window.
            stage.setScene(scene);
            // Mengatur judul window.
            stage.setTitle(title);
        } catch (Exception e) {
            // Mencetak detail error ke konsol untuk keperluan debugging.
            e.printStackTrace();
        }
    }

    // Root container dari welcome.fxml; dipakai untuk mengambil Stage yang sedang aktif.
    @FXML private javafx.scene.layout.StackPane root;
}
