package main.java.controller;

// Import FXMLLoader dari JavaFX (library UI JavaFX) untuk memuat file FXML tampilan.
import javafx.fxml.FXMLLoader;
// Import Scene dari JavaFX sebagai isi visual yang dipasang di dalam Stage.
import javafx.scene.Scene;
// Import Stage dari JavaFX sebagai window aplikasi.
import javafx.stage.Stage;

/**
 * Class Nav.
 * Helper untuk berpindah antarhalaman dengan satu Stage (window) yang sama.
 * Ukuran dan judul window disesuaikan untuk tiap halaman.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
final class Nav {

    /** Constructor privat; mencegah pembuatan objek helper navigasi. */
    private Nav() {
    }

    /**
     * Memuat file FXML tujuan beserta stylesheet aplikasi, lalu memasangnya
     * pada Stage dengan ukuran, judul, dan ukuran minimum yang diberikan.
     */
    static void go(
            Stage stage,
            String resource,
            String title,
            double w,
            double h,
            double minW,
            double minH) throws Exception {
        // Membuat loader untuk file FXML yang lokasinya ditentukan oleh resource.
        FXMLLoader loader = new FXMLLoader(Nav.class.getResource(resource));
        // Memuat FXML dan membungkusnya dalam Scene dengan ukuran w x h.
        Scene scene = new Scene(loader.load(), w, h);
        // Menambahkan stylesheet CSS aplikasi ke Scene.
        scene.getStylesheets().add(Nav.class.getResource("/main/resources/css/style.css").toExternalForm());
        // Mengatur lebar minimum window.
        stage.setMinWidth(minW);
        // Mengatur tinggi minimum window.
        stage.setMinHeight(minH);
        // Memasang Scene baru pada window.
        stage.setScene(scene);
        // Mengatur judul window.
        stage.setTitle(title);
        // Paksa lebar window mengikuti halaman baru.
        stage.setWidth(w);
        // Paksa tinggi window mengikuti halaman baru.
        stage.setHeight(h);
        // Memposisikan window di tengah layar.
        stage.centerOnScreen();
    }

    /** Pindah ke halaman sambutan (welcome). */
    static void home(Stage stage) throws Exception {
        // Memanggil go dengan file welcome.fxml, judul "Puziza Pizza", ukuran 1000x650, dan minimum 900x600.
        go(stage, "/main/resources/welcome.fxml", "Puziza Pizza", 1000, 650, 900, 600);
    }

    /** Pindah ke halaman pemesanan (order). */
    static void order(Stage stage) throws Exception {
        // Memanggil go dengan file order.fxml, judul "Puziza - Pemesanan", ukuran 700x540, dan minimum 640x480.
        go(stage, "/main/resources/order.fxml", "Puziza - Pemesanan", 700, 540, 640, 480);
    }
}
