package main.java.controller;

// Import anotasi FXML dari JavaFX untuk menghubungkan field dan method dengan file FXML.
import javafx.fxml.FXML;
// Import FXMLLoader dari JavaFX untuk memuat file FXML dashboard.
import javafx.fxml.FXMLLoader;
// Import Scene dari JavaFX sebagai isi window.
import javafx.scene.Scene;
// Import Label dari JavaFX untuk menampilkan pesan error.
import javafx.scene.control.Label;
// Import PasswordField dari JavaFX, kolom password yang karakternya disamarkan.
import javafx.scene.control.PasswordField;
// Import TextField dari JavaFX, kolom teks untuk username.
import javafx.scene.control.TextField;
// Import Stage dari JavaFX sebagai window yang halamannya diganti.
import javafx.stage.Stage;

/**
 * Class LoginController.
 * Controller untuk halaman login admin/kasir. Memeriksa kredensial,
 * menyimpan sesi kasir jika berhasil, lalu membuka dashboard.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class LoginController {
    // Field input username, diisi dari file FXML.
    @FXML private TextField usernameField;
    // Field input password, diisi dari file FXML.
    @FXML private PasswordField passwordField;
    // Label untuk menampilkan pesan error, diisi dari file FXML.
    @FXML private Label errorLabel;

    /**
     * Aksi tombol Login: autentikasi lewat PersonDAO. Jika berhasil, sesi disimpan
     * dan dashboard dimuat pada window yang sama. Jika gagal, pesan error ditampilkan.
     */
    @FXML private void handleLogin() {
        // Blok try untuk menangkap error saat login atau memuat halaman.
        try {
            // Mencocokkan username (tanpa spasi di awal/akhir) dan password lewat DAO; hasilnya kasir atau null.
            main.java.model.Cashier kasir = new main.java.database.PersonDAO()
                    .authenticate(usernameField.getText().trim(), passwordField.getText());
            // Jika tidak ada kasir yang cocok, tampilkan pesan error.
            if (kasir == null) {
                // Menampilkan pesan bahwa username atau password salah.
                errorLabel.setText("Username atau password salah.");
                // Menghentikan method agar tidak lanjut ke dashboard.
                return;
            }
            // Menyimpan kasir yang login ke sesi aplikasi.
            Session.currentCashier = kasir;
            // Blok kecil untuk membatasi cakupan variabel stage, loader, dan scene.
            {
                // Mengambil window tempat tombol login berada.
                Stage stage = (Stage) usernameField.getScene().getWindow();
                // Membuat loader untuk dashboard.fxml.
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/resources/dashboard.fxml"));
                // Memuat dashboard dan membungkusnya dalam Scene berukuran 1100x700.
                Scene scene = new Scene(loader.load(), 1100, 700);
                // Menambahkan stylesheet CSS aplikasi ke Scene dashboard.
                scene.getStylesheets().add(getClass().getResource("/main/resources/css/style.css").toExternalForm());
                // Memasang Scene dashboard pada window.
                stage.setScene(scene);
                // Mengatur judul window menjadi versi admin.
                stage.setTitle("Puziza Pizza - Admin");
            }
        } catch (Exception e) {
            // Menampilkan pesan error jika terjadi kegagalan saat login atau memuat halaman.
            errorLabel.setText("Gagal login: " + e.getMessage());
        }
    }

    /** Aksi tombol Kembali: memuat ulang halaman sambutan. */
    @FXML private void backToWelcome() {
        // Blok try untuk menangkap error saat memuat halaman.
        try {
            // Mengambil window tempat tombol berada.
            Stage stage = (Stage) usernameField.getScene().getWindow();
            // Membuat loader untuk welcome.fxml.
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/resources/welcome.fxml"));
            // Memuat halaman sambutan dan membungkusnya dalam Scene berukuran 1000x650.
            Scene scene = new Scene(loader.load(), 1000, 650);
            // Menambahkan stylesheet CSS aplikasi.
            scene.getStylesheets().add(getClass().getResource("/main/resources/css/style.css").toExternalForm());
            // Memasang Scene sambutan pada window.
            stage.setScene(scene);
            // Mengatur judul window.
            stage.setTitle("Puziza Pizza");
        } catch (Exception e) {
            // Menampilkan pesan error di label jika halaman gagal dimuat.
            errorLabel.setText(e.getMessage());
        }
    }
}
