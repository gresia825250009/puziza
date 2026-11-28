package main.java.controller;

// Import PenjualanDAO dari package database untuk mengambil riwayat transaksi.
import main.java.database.PenjualanDAO;
// Import SaleHistory dari model sebagai tipe data satu baris riwayat.
import main.java.model.SaleHistory;

// Import SimpleStringProperty dari JavaFX untuk memberi nilai teks pada setiap sel tabel.
import javafx.beans.property.SimpleStringProperty;
// Import FXCollections dari JavaFX untuk membuat ObservableList dari daftar biasa.
import javafx.collections.FXCollections;
// Import anotasi FXML dari JavaFX untuk menghubungkan komponen dan method dengan file FXML.
import javafx.fxml.FXML;
// Import semua kontrol JavaFX (TableView, TableColumn, Alert, dll.) sebagai library UI.
import javafx.scene.control.*;
// Import DateTimeFormatter dari java.time (library standar Java) untuk memformat tanggal dan jam.
import java.time.format.DateTimeFormatter;

/**
 * Class SalesController.
 * Controller halaman riwayat penjualan. Menampilkan transaksi dalam tabel
 * (kode, tanggal, customer, kasir, jumlah unit) dan dapat memuat ulang data dari database.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class SalesController {
    // Tabel yang berisi seluruh riwayat transaksi, diisi dari FXML.
    @FXML private TableView<SaleHistory> salesTable;
    // Kolom kode transaksi.
    @FXML private TableColumn<SaleHistory, String> codeColumn;
    // Kolom tanggal dan jam transaksi.
    @FXML private TableColumn<SaleHistory, String> dateColumn;
    // Kolom nama customer.
    @FXML private TableColumn<SaleHistory, String> customerColumn;
    // Kolom nama kasir.
    @FXML private TableColumn<SaleHistory, String> cashierColumn;
    // Kolom jumlah unit.
    @FXML private TableColumn<SaleHistory, String> quantityColumn;

    /**
     * Dipanggil otomatis oleh FXML. Menyiapkan cara setiap kolom mengambil nilainya
     * (tanggal diformat "dd-MM-yyyy HH:mm"), lalu memuat data awal.
     */
    @FXML private void initialize() {
        // Kolom kode mengambil kode transaksi dari setiap baris.
        codeColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getSaleCode()));
        // Kolom tanggal mengambil waktu transaksi lalu memformatnya menjadi "dd-MM-yyyy HH:mm".
        dateColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCreatedAt()
                        .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))));
        // Kolom customer mengambil nama customer.
        customerColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCustomerName()));
        // Kolom kasir mengambil nama kasir.
        cashierColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCashierName()));
        // Kolom jumlah mengambil jumlah unit lalu mengubahnya menjadi teks.
        quantityColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(Integer.toString(cell.getValue().getQuantity())));
        // Memuat data riwayat awal saat halaman dibuka.
        refresh();
    }

    /** Aksi tombol Refresh (juga dipanggil saat inisialisasi): mengambil ulang riwayat dari database. */
    @FXML private void refresh() {
        // Blok try untuk menangkap error saat mengambil data.
        try {
            // Mengambil riwayat dari database dan memasangnya sebagai isi tabel.
            salesTable.setItems(FXCollections.observableArrayList(new PenjualanDAO().getHistory()));
        } catch (Exception e) {
            // Menampilkan pesan error jika data gagal dimuat.
            new Alert(Alert.AlertType.ERROR, "Riwayat transaksi gagal dimuat: " + e.getMessage()).showAndWait();
        }
    }
}
