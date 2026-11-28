// Import Main dari package view, kelas JavaFX yang berisi tampilan awal aplikasi.
import main.java.view.Main;

/**
 * Class App.
 * Titik awal (entry point) aplikasi Puziza Pizza. Kelas ini hanya meneruskan
 * proses startup ke kelas main.java.view.Main.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class App {

    /** Dipanggil pertama kali oleh JVM; argumen diteruskan ke JavaFX. */
    public static void main(String[] args) {
        // Meneruskan proses startup ke Main.
        Main.main(args);
    }
}
