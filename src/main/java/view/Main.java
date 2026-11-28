package main.java.view;

// Import SQLException dari java.sql (library standar JDBC) untuk menangani error database saat seed.
import java.sql.SQLException;

// Import Application dari JavaFX sebagai kelas dasar untuk aplikasi JavaFX.
import javafx.application.Application;
// Import FXMLLoader dari JavaFX untuk membaca file FXML tampilan sambutan.
import javafx.fxml.FXMLLoader;
// Import Scene dari JavaFX sebagai isi window.
import javafx.scene.Scene;
// Import Stage dari JavaFX sebagai window utama aplikasi.
import javafx.stage.Stage;
// Import PersonDAO dari package database untuk membuat akun kasir bawaan.
import main.java.database.PersonDAO;
// Import PizzaDAO dari package database untuk mengisi menu pizza awal.
import main.java.database.PizzaDAO;

/**
 * Class Main.
 * Kelas utama JavaFX. Menyiapkan data awal (menu pizza dan akun kasir bawaan)
 * dan membuka halaman sambutan sebagai tampilan pertama aplikasi.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class Main extends Application {

    /**
     * Dipanggil oleh JavaFX saat aplikasi dimulai. Memuat menu pizza dan kasir awal,
     * lalu menampilkan halaman sambutan (welcome.fxml) dengan ukuran 1000x650.
     */
    @Override
    public void start(Stage stage) throws Exception {
        // Mengisi menu pizza dari menu.txt jika belum ada.
        PizzaDAO.seedMenuIfEmpty();
        // Membuat akun kasir bawaan jika belum ada.
        main.java.database.PersonDAO.seedCashiers();
        // Membuat loader untuk file welcome.fxml.
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/resources/welcome.fxml"));
        // Memuat halaman sambutan dan membungkusnya dalam Scene berukuran 1000x650.
        Scene scene = new Scene(loader.load(), 1000, 650);
        // Menambahkan stylesheet CSS aplikasi.
        scene.getStylesheets().add(getClass().getResource("/main/resources/css/style.css").toExternalForm());
        // Mengatur judul window.
        stage.setTitle("Puziza Pizza");
        // Mengatur lebar minimum window.
        stage.setMinWidth(900);
        // Mengatur tinggi minimum window.
        stage.setMinHeight(600);
        // Memasang Scene pada window.
        stage.setScene(scene);
        // Menampilkan window ke layar.
        stage.show();
    }

    /**
     * Titik masuk program. Akun kasir bawaan dipastikan ada sebelum JavaFX dijalankan.
     * Jika gagal, error dicetak ke konsol dan aplikasi tetap dijalankan.
     */
    public static void main(String[] args) {
        // Blok try untuk menangkap error database saat membuat akun bawaan.
        try {
            // Memastikan akun kasir bawaan sudah ada.
            PersonDAO.seedCashiers();
        } catch (SQLException e) {
            // Mencetak detail error ke konsol.
            e.printStackTrace(); 
        }

        // Menjalankan aplikasi JavaFX; JavaFX lalu memanggil method start().
        launch(args);
    }
}
