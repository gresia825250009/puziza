package main.java.controller;

// Import PizzaDAO dari package database untuk operasi data pizza.
import main.java.database.PizzaDAO;
// Import Pizza dari model sebagai tipe data isi baris tabel.
import main.java.model.Pizza;

// Import FXCollections dari JavaFX untuk membuat ObservableList dari daftar biasa.
import javafx.collections.FXCollections;
// Import anotasi FXML dari JavaFX untuk menghubungkan komponen dan method dengan file FXML.
import javafx.fxml.FXML;
// Import semua kontrol JavaFX (TextField, TableView, Alert, dll.) sebagai library UI.
import javafx.scene.control.*;

/**
 * Class PizzaController.
 * Controller halaman Manage Pizza. Mengelola tabel menu pizza dan form input:
 * tambah, ubah, dan hapus. Baris yang dipilih di tabel disalin ke form.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class PizzaController {

    // Tabel menu pizza; baris yang dipilih menjadi target ubah/hapus.
    @FXML private TableView<Pizza> pizzaTable;
    // Kolom ID pizza.
    @FXML private TableColumn<Pizza, Integer> idColumn;
    // Kolom nama dan ukuran pizza.
    @FXML private TableColumn<Pizza, String> nameColumn, sizeColumn;
    // Kolom harga dasar pizza.
    @FXML private TableColumn<Pizza, Number> priceColumn;
    // Field input untuk nama, ukuran, dan harga pizza.
    @FXML private TextField nameField, sizeField, priceField;

    // DAO untuk membaca dan mengubah data pizza di database.
    private final PizzaDAO dao = new PizzaDAO();

    /**
     * Dipanggil otomatis oleh FXML. Mengatur isi setiap kolom tabel, menyalin baris
     * yang dipilih ke form, lalu memuat data pizza.
     */
    @FXML
    private void initialize() {
        // Kolom ID mengambil ID pizza dan membungkusnya sebagai Integer.
        idColumn.setCellValueFactory(v ->
                new javafx.beans.property.SimpleIntegerProperty(v.getValue().getId()).asObject());
        // Kolom nama mengambil nama pizza.
        nameColumn.setCellValueFactory(v ->
                new javafx.beans.property.SimpleStringProperty(v.getValue().getName()));
        // Kolom ukuran mengambil ukuran pizza.
        sizeColumn.setCellValueFactory(v ->
                new javafx.beans.property.SimpleStringProperty(v.getValue().getSize()));
        // Kolom harga mengambil harga dasar pizza.
        priceColumn.setCellValueFactory(v ->
                new javafx.beans.property.SimpleDoubleProperty(v.getValue().getBasePrice()));

        // Saat baris dipilih, salin nama, ukuran, dan harga ke form.
        pizzaTable.getSelectionModel().selectedItemProperty().addListener((observable, oldPizza, pizza) -> {
            // Hanya diproses jika ada baris yang dipilih.
            if (pizza != null) {
                // Menyalin nama pizza ke field nama.
                nameField.setText(pizza.getName());
                // Menyalin ukuran pizza ke field ukuran.
                sizeField.setText(pizza.getSize());
                // Menyalin harga dasar ke field harga, diubah menjadi teks.
                priceField.setText(String.valueOf(pizza.getBasePrice()));
            }
        });
        // Memuat data pizza ke tabel.
        refresh();
    }

    /** Aksi tombol Tambah: ubah harga menjadi angka, simpan pizza baru, lalu muat ulang dan kosongkan form. */
    @FXML
    private void add() {
        // Blok try untuk menangkap error saat menyimpan, termasuk jika harga bukan angka.
        try {
            // Menyimpan pizza baru dengan nama, ukuran, dan harga (teks harga diubah menjadi angka).
            dao.insert(nameField.getText(), sizeField.getText(), Double.parseDouble(priceField.getText()));
            // Memuat ulang tabel.
            refresh();
            // Mengosongkan form.
            clear();
        } catch (Exception e) {
            // Menampilkan pesan error.
            error(e);
        }
    }

    /** Aksi tombol Ubah: perbarui pizza yang dipilih di tabel dengan nilai dari form. */
    @FXML
    private void update() {
        // Blok try untuk menangkap error saat memperbarui.
        try {
            // Mengambil baris pizza yang sedang dipilih.
            Pizza pizza = pizzaTable.getSelectionModel().getSelectedItem();
            // Jika tidak ada yang dipilih, hentikan method tanpa pesan.
            if (pizza == null) {
                // Keluar dari method.
                return;
            }
            // Memperbarui pizza berdasarkan ID-nya dengan nilai dari form.
            dao.update(
                    pizza.getId(),
                    nameField.getText(),
                    sizeField.getText(),
                    Double.parseDouble(priceField.getText()));
            // Memuat ulang tabel.
            refresh();
        } catch (Exception e) {
            // Menampilkan pesan error.
            error(e);
        }
    }

    /** Aksi tombol Hapus: hapus pizza yang dipilih, lalu muat ulang tabel dan kosongkan form. */
    @FXML
    private void delete() {
        // Blok try untuk menangkap error saat menghapus.
        try {
            // Mengambil baris pizza yang sedang dipilih.
            Pizza pizza = pizzaTable.getSelectionModel().getSelectedItem();
            // Jika ada yang dipilih, hapus berdasarkan ID-nya.
            if (pizza != null) {
                // Menghapus pizza dari database.
                dao.delete(pizza.getId());
            }
            // Memuat ulang tabel.
            refresh();
            // Mengosongkan form.
            clear();
        } catch (Exception e) {
            // Menampilkan pesan error.
            error(e);
        }
    }

    /** Aksi tombol Bersihkan: kosongkan semua field input. */
    @FXML
    private void clear() {
        // Mengosongkan field nama.
        nameField.clear();
        // Mengosongkan field ukuran.
        sizeField.clear();
        // Mengosongkan field harga.
        priceField.clear();
    }

    /** Memuat ulang data pizza dari database ke TableView. */
    private void refresh() {
        // Blok try untuk menangkap error saat mengambil data.
        try {
            // Mengambil seluruh pizza dan memasangnya sebagai isi tabel.
            pizzaTable.setItems(FXCollections.observableArrayList(dao.getAll()));
        } catch (Exception e) {
            // Menampilkan pesan error.
            error(e);
        }
    }

    /** Menampilkan pesan kesalahan dari proses data kepada pengguna. */
    private void error(Exception e) {
        // Membuat dialog error berisi pesan dari exception dan menunggu pengguna menutupnya.
        new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
    }
}
