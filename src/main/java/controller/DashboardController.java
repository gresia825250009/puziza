package main.java.controller;

// Import anotasi FXML dari JavaFX untuk menghubungkan komponen dan method dengan file FXML.
import javafx.fxml.FXML;
// Import FXMLLoader dari JavaFX untuk memuat halaman FXML saat tab dibuka.
import javafx.fxml.FXMLLoader;
// Import Node dari JavaFX sebagai tipe dasar konten yang bisa ditaruh di dalam tab.
import javafx.scene.Node;
// Import Alert dari JavaFX untuk menampilkan pesan error.
import javafx.scene.control.Alert;
// Import Label dari JavaFX untuk menampilkan sapaan pengguna.
import javafx.scene.control.Label;
// Import Tab dari JavaFX, satu tab halaman manajemen.
import javafx.scene.control.Tab;
// Import TabPane dari JavaFX, wadah yang berisi banyak tab.
import javafx.scene.control.TabPane;
// Import Stage dari JavaFX sebagai window utama.
import javafx.stage.Stage;

/**
 * Class DashboardController.
 * Controller dashboard admin. Mengelola halaman manajemen (pizza, customer,
 * kasir, penjualan) yang dibuka sebagai tab, serta menampilkan nama pengguna yang login.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class DashboardController {
    // Wadah tab tempat halaman manajemen ditampilkan, diisi dari FXML.
    @FXML private TabPane mainTabPane;
    // Label sapaan "Hi, nama", diisi dari FXML.
    @FXML private Label adminUserLabel;

    /** Membuka atau memilih tab "Manage Pizza". */
    @FXML private void showPizzaView() {
        // Membuka tab dengan judul "Manage Pizza" dan file pizza.fxml.
        openTab("Manage Pizza", "/main/resources/pizza.fxml");
    }

    /** Membuka atau memilih tab "Manage Customer". */
    @FXML private void showCustomerView() {
        // Membuka tab dengan judul "Manage Customer" dan file customer.fxml.
        openTab("Manage Customer", "/main/resources/customer.fxml");
    }

    /** Membuka atau memilih tab "Manage Cashier". */
    @FXML private void showCashierView() {
        // Membuka tab dengan judul "Manage Cashier" dan file cashier.fxml.
        openTab("Manage Cashier", "/main/resources/cashier.fxml");
    }

    /** Membuka atau memilih tab "Manage Sales". */
    @FXML private void showSalesView() {
        // Membuka tab dengan judul "Manage Sales" dan file sales.fxml.
        openTab("Manage Sales", "/main/resources/sales.fxml");
    }

    /**
     * Jika tab dengan judul yang sama sudah terbuka, tab itu langsung dipilih.
     * Jika belum, halaman FXML dimuat dan ditambahkan sebagai tab baru.
     */
    private void openTab(String title, String resource) {
        // Memeriksa setiap tab yang sudah terbuka.
        for (Tab tab : mainTabPane.getTabs()) {
            // Jika judul tab sama dengan judul yang diminta, pilih tab tersebut.
            if (title.equals(tab.getText())) {
                // Membuat tab ini menjadi tab yang aktif.
                mainTabPane.getSelectionModel().select(tab);
                // Menghentikan method karena tidak perlu membuat tab baru.
                return;
            }
        }
        // Blok try untuk menangkap error saat memuat halaman FXML.
        try {
            // Memuat halaman FXML sebagai Node yang bisa ditaruh di dalam tab.
            Node page = FXMLLoader.load(getClass().getResource(resource));
            // Membuat tab baru dengan judul dan isi halaman tersebut.
            Tab tab = new Tab(title, page);
            // Menambahkan tab baru ke TabPane.
            mainTabPane.getTabs().add(tab);
            // Membuat tab baru menjadi tab yang aktif.
            mainTabPane.getSelectionModel().select(tab);
        } catch (Exception e) {
            // Menampilkan pesan error jika halaman gagal dibuka.
            new Alert(Alert.AlertType.ERROR, "Tidak dapat membuka halaman: " + e.getMessage()).showAndWait();
        }
    }

    /** Aksi tombol Logout: kembali ke halaman sambutan pada window yang sama. */
    @FXML private void logout() {
        // Blok try untuk menangkap error saat kembali ke halaman utama.
        try {
            // Memindahkan window ke halaman sambutan.
            Nav.home((Stage) mainTabPane.getScene().getWindow());
        } catch (Exception e) {
            // Menampilkan pesan error jika gagal kembali ke halaman utama.
            new Alert(Alert.AlertType.ERROR, "Gagal kembali ke halaman utama: " + e.getMessage()).showAndWait();
        }
    }

    /**
     * Dipanggil otomatis oleh FXML. Menampilkan sapaan dengan nama kasir yang login
     * (atau "Administrator" jika tidak ada sesi), lalu membuka tab Manage Pizza.
     */
    @FXML private void initialize() {
        // Mengambil nama kasir dari sesi; jika tidak ada sesi, gunakan "Administrator".
        String cashierName = Session.currentCashier == null
                ? "Administrator"
                : Session.currentCashier.getName();
        // Menampilkan sapaan dengan nama tersebut.
        adminUserLabel.setText("Hi, " + cashierName);
        // Membuka tab Manage Pizza sebagai tab awal.
        showPizzaView();
    }
}
