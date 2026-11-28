package main.java.controller;

// Import SimpleStringProperty dari JavaFX untuk memberi nilai teks pada setiap sel tabel.
import javafx.beans.property.SimpleStringProperty;
// Import FXCollections dari JavaFX untuk membuat ObservableList dari daftar biasa.
import javafx.collections.FXCollections;
// Import anotasi FXML dari JavaFX untuk menghubungkan komponen dan method dengan file FXML.
import javafx.fxml.FXML;
// Import semua kontrol JavaFX (TextField, TableView, Alert, dll.) sebagai library UI.
import javafx.scene.control.*;
// Import PersonDAO dari package database untuk operasi data customer.
import main.java.database.PersonDAO;
// Import Customer dari model sebagai tipe data customer.
import main.java.model.Customer;
// Import LocalDate dari java.time (library standar Java) untuk tanggal hari ini dan tanggal lahir.
import java.time.LocalDate;

/**
 * Class CustomerController.
 * Controller halaman Manage Customer. Mengelola form input dan tabel customer:
 * tambah, ubah, dan hapus. Baris yang dipilih di tabel akan disalin ke form.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class CustomerController {

    // Field input nama customer.
    @FXML private TextField nameField;
    // Field input nomor HP customer.
    @FXML private TextField phoneField;
    // Pilihan role customer (hanya "Buyer").
    @FXML private ComboBox<String> roleComboBox;
    // Radio button untuk gender laki-laki.
    @FXML private RadioButton maleRadio;
    // Radio button untuk gender perempuan.
    @FXML private RadioButton femaleRadio;
    // Pemilih tanggal lahir customer.
    @FXML private DatePicker birthDatePicker;
    // Checkbox status berlangganan.
    @FXML private CheckBox subscribedCheckBox;

    // Tabel yang menampilkan daftar customer.
    @FXML private TableView<Customer> customerTable;
    // Kolom nama.
    @FXML private TableColumn<Customer, String> nameColumn;
    // Kolom role.
    @FXML private TableColumn<Customer, String> roleColumn;
    // Kolom gender.
    @FXML private TableColumn<Customer, String> genderColumn;
    // Kolom tanggal lahir.
    @FXML private TableColumn<Customer, String> birthDateColumn;
    // Kolom status langganan.
    @FXML private TableColumn<Customer, String> subscribedColumn;
    // Kolom tambahan berisi nomor HP dan email.
    @FXML private TableColumn<Customer, String> otherColumn;

    // DAO untuk operasi customer ke database.
    private final PersonDAO dao = new PersonDAO();

    /**
     * Dipanggil otomatis oleh FXML. Mengisi pilihan role, menyiapkan isi setiap kolom tabel,
     * menyalin baris yang dipilih ke form, lalu memuat daftar customer.
     */
    @FXML
    private void initialize() {
        // Mengisi pilihan role hanya dengan "Buyer".
        roleComboBox.setItems(FXCollections.observableArrayList("Buyer"));
        // Menetapkan "Buyer" sebagai nilai awal role.
        roleComboBox.setValue("Buyer");

        // Kolom nama mengambil nama customer.
        nameColumn.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getName()));
        // Kolom role mengambil label role customer.
        roleColumn.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().getrole()));
        // Kolom gender mengambil gender, dinormalkan agar null menjadi teks kosong.
        genderColumn.setCellValueFactory(v -> new SimpleStringProperty(displayGender(v.getValue().getGender())));
        // Kolom tanggal lahir mengambil tanggal lahir sebagai teks; kosong jika belum diisi.
        birthDateColumn.setCellValueFactory(v -> new SimpleStringProperty(
                v.getValue().getBirthDate() == null ? "" : v.getValue().getBirthDate().toString()));
        // Kolom langganan mengubah nilai boolean menjadi teks "true" atau "false".
        subscribedColumn.setCellValueFactory(v -> new SimpleStringProperty(
                Boolean.toString(v.getValue().isSubscribed())));
        // Kolom tambahan: nomor HP, dan email jika diisi.
        otherColumn.setCellValueFactory(v -> {
            // Mengambil objek customer dari baris ini.
            Customer c = v.getValue();
            // Memulai teks dengan nomor HP (null diganti string kosong).
            String details = "No HP: " + safe(c.getPhone());
            // Jika email diisi (tidak kosong), tambahkan ke teks.
            if (c.getEmail() != null && !c.getEmail().isBlank()) {
                // Menambahkan bagian email ke teks.
                details += " | Email: " + c.getEmail();
            }
            // Mengembalikan teks gabungan untuk sel kolom ini.
            return new SimpleStringProperty(details);
        });

        // Saat baris dipilih, salin datanya ke form agar bisa diubah.
        customerTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, customer) -> {
            // Hanya diproses jika ada baris yang dipilih (bukan null).
            if (customer != null) {
                // Menyalin nama ke form.
                nameField.setText(customer.getName());
                // Menyalin nomor HP ke form.
                phoneField.setText(customer.getPhone());
                // Mengembalikan role ke "Buyer".
                roleComboBox.setValue("Buyer");
                // Memilih radio laki-laki jika gendernya "Male" (tanpa membedakan huruf besar/kecil).
                maleRadio.setSelected("Male".equalsIgnoreCase(customer.getGender()));
                // Memilih radio perempuan jika gendernya "Female".
                femaleRadio.setSelected("Female".equalsIgnoreCase(customer.getGender()));
                // Menyalin tanggal lahir ke date picker.
                birthDatePicker.setValue(customer.getBirthDate());
                // Menyalin status langganan ke checkbox.
                subscribedCheckBox.setSelected(customer.isSubscribed());
            }
        });
        // Memuat daftar customer dari database ke tabel.
        refreshList();
    }

    /** Aksi tombol Tambah: simpan customer baru dari form, lalu kosongkan form dan muat ulang tabel. */
    @FXML private void add() {
        // Blok try untuk menangkap error saat menyimpan.
        try {
            // Membuat customer baru dari isi form (ID 0 karena belum ada) dan menyimpannya; tanggal registrasi hari ini.
            dao.addCustomer(buildCustomer(0, LocalDate.now()));
            // Mengosongkan form.
            clear();
            // Memuat ulang tabel.
            refreshList();
            // Menampilkan pesan sukses.
            info("Customer berhasil ditambahkan.");
        } catch (Exception e) { error("Customer gagal ditambahkan: " + e.getMessage()); }
    }

    /** Aksi tombol Ubah: perbarui customer yang dipilih di tabel dengan data dari form. */
    @FXML private void update() {
        // Mengambil baris customer yang sedang dipilih di tabel.
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        // Jika belum ada yang dipilih, tampilkan peringatan dan hentikan method.
        if (selected == null) { warning("Pilih customer yang ingin diubah."); return; }
        // Blok try untuk menangkap error saat memperbarui.
        try {
            // Memperbarui customer memakai ID dan tanggal registrasi yang lama, dengan data baru dari form.
            dao.updateCustomer(buildCustomer(selected.getId(), selected.getRegisteredAt()));
            // Mengosongkan form.
            clear();
            // Memuat ulang tabel.
            refreshList();
            // Menampilkan pesan sukses.
            info("Data customer berhasil diubah.");
        } catch (Exception e) { error("Data customer gagal diubah: " + e.getMessage()); }
    }

    /** Aksi tombol Hapus: minta konfirmasi, lalu hapus customer yang dipilih. */
    @FXML private void delete() {
        // Mengambil baris customer yang sedang dipilih.
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        // Jika belum ada yang dipilih, tampilkan peringatan dan hentikan method.
        if (selected == null) { warning("Pilih customer yang ingin dihapus."); return; }
        // Membuat dialog konfirmasi dengan tombol Batal dan OK.
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Hapus customer " + selected.getName() + "?",
                ButtonType.CANCEL, ButtonType.OK);
        // Mengatur judul dialog konfirmasi.
        confirm.setTitle("Konfirmasi Hapus");
        // Menampilkan dialog dan berhenti jika pengguna tidak menekan OK.
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        // Blok try untuk menangkap error saat menghapus.
        try {
            // Menghapus person (customer) berdasarkan ID.
            dao.deletePerson(selected.getId());
            // Mengosongkan form.
            clear();
            // Memuat ulang tabel.
            refreshList();
        } catch (Exception e) { error("Customer gagal dihapus: " + e.getMessage()); }
    }

    /** Membentuk objek Customer dari isi form. Gender diambil dari radio button yang dipilih. */
    private Customer buildCustomer(int id, LocalDate registeredAt) {
        // Menentukan gender: "Male" jika radio laki-laki dipilih, "Female" jika perempuan, selain itu null.
        String gender = maleRadio.isSelected() ? "Male" : femaleRadio.isSelected() ? "Female" : null;
        // Membuat objek Customer dengan data dari form; email dikosongkan (null).
        return new Customer(id, nameField.getText(), phoneField.getText(), registeredAt,
                null, gender, birthDatePicker.getValue(), subscribedCheckBox.isSelected());
    }

    /** Aksi tombol Bersihkan: kosongkan form dan lepas pilihan baris di tabel. */
    @FXML private void clear() {
        // Mengosongkan field nama.
        nameField.clear();
        // Mengosongkan field nomor HP.
        phoneField.clear();
        // Mengembalikan role ke "Buyer".
        roleComboBox.setValue("Buyer");
        // Memilih radio laki-laki sebagai default.
        maleRadio.setSelected(true);
        // Mengosongkan tanggal lahir.
        birthDatePicker.setValue(null);
        // Menghapus centang langganan.
        subscribedCheckBox.setSelected(false);
        // Melepas pilihan baris di tabel.
        customerTable.getSelectionModel().clearSelection();
    }

    /** Memuat ulang daftar customer dari database ke tabel. */
    private void refreshList() {
        // Blok try untuk menangkap error saat mengambil data.
        try {
            // Mengambil daftar customer dan memasangnya sebagai isi tabel.
            customerTable.setItems(FXCollections.observableArrayList(dao.getCustomers()));
        } catch (Exception e) { error("Data customer gagal dimuat: " + e.getMessage()); }
    }

    /** Mengubah nilai gender menjadi teks tampilan (null menjadi string kosong). */
    private String displayGender(String value) { return value == null ? "" : value; }

    /** Mengembalikan nilai aman untuk ditampilkan (null menjadi string kosong). */
    private String safe(String value) { return value == null ? "" : value; }

    /** Menampilkan pesan informasi. */
    private void info(String message) { new Alert(Alert.AlertType.INFORMATION, message).showAndWait(); }

    /** Menampilkan pesan peringatan. */
    private void warning(String message) { new Alert(Alert.AlertType.WARNING, message).showAndWait(); }

    /** Menampilkan pesan kesalahan. */
    private void error(String message) { new Alert(Alert.AlertType.ERROR, message).showAndWait(); }
}
