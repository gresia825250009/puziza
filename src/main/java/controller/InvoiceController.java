package main.java.controller;

// Import anotasi FXML dari JavaFX untuk menghubungkan field dengan file FXML.
import javafx.fxml.FXML;
// Import TextArea dari JavaFX, kolom teks multi-baris untuk menampilkan invoice.
import javafx.scene.control.TextArea;

/**
 * Class InvoiceController.
 * Controller untuk tampilan invoice (struk). Menampilkan teks invoice
 * yang dikirim oleh OrderController.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class InvoiceController {

    // Area teks tempat isi invoice ditampilkan, diisi dari file FXML.
    @FXML private TextArea invoiceArea;

    /**
     * Mengisi area invoice dengan teks struk. Dipanggil setelah FXML berhasil dimuat.
     */
    public void setInvoice(String text) {
        // Memasukkan teks struk ke dalam area teks.
        invoiceArea.setText(text);
    }
}
