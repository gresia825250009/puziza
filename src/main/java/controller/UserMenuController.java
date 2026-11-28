package main.java.controller;

// Import FXCollections dari JavaFX untuk membuat ObservableList dari data biasa.
import javafx.collections.FXCollections;
// Import ObservableList dari JavaFX, daftar yang dipantau oleh ListView.
import javafx.collections.ObservableList;
// Import anotasi FXML dari JavaFX untuk menghubungkan komponen dan method dengan file FXML.
import javafx.fxml.FXML;
// Import FXMLLoader dari JavaFX untuk memuat halaman lain.
import javafx.fxml.FXMLLoader;
// Import Scene dari JavaFX sebagai isi window.
import javafx.scene.Scene;
// Import Alert dari JavaFX untuk menampilkan pesan kepada pengguna.
import javafx.scene.control.Alert;
// Import ListView dari JavaFX untuk menampilkan daftar menu.
import javafx.scene.control.ListView;
// Import Stage dari JavaFX sebagai window utama.
import javafx.stage.Stage;
// Import PizzaDAO dari package database untuk mengambil menu pizza.
import main.java.database.PizzaDAO;
// Import Pizza dari model sebagai tipe data pizza.
import main.java.model.Pizza;

/**
 * Class UserMenuController.
 * Controller halaman menu untuk pelanggan. Menampilkan daftar pizza
 * (nama, ukuran, harga, dan diskon) dan mengarahkan ke halaman pemesanan.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class UserMenuController {

    // Daftar menu yang ditampilkan dalam bentuk teks, diisi dari file FXML.
    @FXML private ListView<String> menuList;

    /**
     * Dipanggil otomatis oleh FXML. Mengambil seluruh pizza dari database,
     * lalu menyusun setiap baris menjadi teks: nama | ukuran | harga | diskon (jika ada).
     */
    @FXML
    private void initialize() {
        // Blok try untuk menangkap error saat mengambil data menu.
        try {
            // Membuat daftar observasi kosong untuk isi ListView.
            ObservableList<String> rows = FXCollections.observableArrayList();
            // Mengambil semua pizza dari database dan memprosesnya satu per satu.
            for (Pizza pizza : new PizzaDAO().getAll()) {
                // Menyusun teks baris: nama | ukuran | harga dengan pemisah ribuan | diskon jika ada.
                rows.add(pizza.getName() + " | " + pizza.getSize() + " | Rp"
                        + String.format("%,.0f", pizza.getBasePrice())
                        // Menambahkan keterangan diskon 45% hanya jika tingkat diskon lebih dari 0.
                        + (pizza.getDiscountRate() > 0 ? " | Diskon 45%" : ""));
            }
            // Memasang daftar teks ke ListView.
            menuList.setItems(rows);
        } catch (Exception e) {
            // Menampilkan pesan error jika menu gagal dimuat.
            new Alert(Alert.AlertType.ERROR, "Menu gagal dimuat: " + e.getMessage())
                    .showAndWait();
        }
    }

    /** Aksi tombol Pesan: membuka halaman order pada window yang sama. */
    @FXML
    private void startOrder() {
        // Blok try untuk menangkap error saat membuka halaman order.
        try {
            // Membuka halaman order dengan mengambil window dari ListView.
            Nav.order((Stage) menuList.getScene().getWindow());
        } catch (Exception e) {
            // Menampilkan pesan error jika halaman gagal dibuka.
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    /** Aksi tombol Kembali: menuju halaman sambutan. */
    @FXML
    private void backToWelcome() {
        // Memanggil changePage untuk membuka welcome.fxml.
        changePage("/main/resources/welcome.fxml", "Puziza Pizza");
    }

    /**
     * Mengganti isi window dengan halaman tujuan beserta stylesheet aplikasi.
     * Jika gagal, pesan error ditampilkan dalam Alert.
     */
    private void changePage(String resource, String title) {
        // Blok try untuk menangkap error saat memuat halaman.
        try {
            // Mengambil window tempat ListView berada.
            Stage stage = (Stage) menuList.getScene().getWindow();
            // Membuat loader untuk file FXML tujuan.
            FXMLLoader loader = new FXMLLoader(getClass().getResource(resource));
            // Memuat halaman dan membungkusnya dalam Scene berukuran 1000x650.
            Scene scene = new Scene(loader.load(), 1000, 650);
            // Menambahkan stylesheet CSS aplikasi.
            scene.getStylesheets().add(
                    getClass().getResource("/main/resources/css/style.css").toExternalForm());
            // Memasang Scene pada window.
            stage.setScene(scene);
            // Mengatur judul window.
            stage.setTitle(title);
        } catch (Exception e) {
            // Menampilkan pesan error jika halaman gagal dimuat.
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }
}
