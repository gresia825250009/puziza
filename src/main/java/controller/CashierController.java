package main.java.controller;

// Import FXCollections dari JavaFX untuk membuat ObservableList dari daftar biasa.
import javafx.collections.FXCollections;
// Import SimpleStringProperty dari JavaFX untuk memberi nilai teks pada setiap sel tabel.
import javafx.beans.property.SimpleStringProperty;
// Import anotasi FXML dari JavaFX untuk menghubungkan komponen dan method dengan file FXML.
import javafx.fxml.FXML;
// Import Alert dari JavaFX untuk menampilkan pesan kepada pengguna.
import javafx.scene.control.Alert;
// Import ComboBox dari JavaFX untuk pilihan role.
import javafx.scene.control.ComboBox;
// Import DatePicker dari JavaFX untuk memilih tanggal lahir.
import javafx.scene.control.DatePicker;
// Import PasswordField dari JavaFX, kolom password yang karakternya disamarkan.
import javafx.scene.control.PasswordField;
// Import RadioButton dari JavaFX untuk pilihan gender.
import javafx.scene.control.RadioButton;
// Import TableColumn dari JavaFX, satu kolom tabel.
import javafx.scene.control.TableColumn;
// Import TableView dari JavaFX, tabel daftar kasir.
import javafx.scene.control.TableView;
// Import TextField dari JavaFX, kolom teks untuk nama dan username.
import javafx.scene.control.TextField;
// Import PersonDAO dari package database untuk operasi data kasir.
import main.java.database.PersonDAO;
// Import Cashier dari model sebagai tipe data kasir.
import main.java.model.Cashier;
// Import LocalDate dari java.time (library standar Java) untuk tanggal lahir.
import java.time.LocalDate;

/**
 * Class CashierController.
 * Controller halaman Manage Cashier. Mengelola form dan tabel kasir: tambah, ubah, dan hapus.
 * Saat baris dipilih, datanya disalin ke form (kecuali password).
 * Jika kasir yang sedang login diubah atau dihapus, sesi aplikasi ikut diperbarui.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class CashierController {

    // Field input nama kasir.
    @FXML private TextField nameField;
    // Pilihan role kasir (hanya "Kasir").
    @FXML private ComboBox<String> roleComboBox;
    // Field input username login.
    @FXML private TextField usernameField;
    // Field input password (password baru atau password saat membuat akun).
    @FXML private PasswordField passwordField;
    // Pemilih tanggal lahir kasir.
    @FXML private DatePicker birthDatePicker;
    // Radio button untuk gender laki-laki.
    @FXML private RadioButton maleRadio;
    // Radio button untuk gender perempuan.
    @FXML private RadioButton femaleRadio;

    // Tabel daftar kasir; setiap barisnya berisi objek Cashier.
    @FXML private TableView<Cashier> cashierTable;
    // Kolom nama kasir.
    @FXML private TableColumn<Cashier, String> nameColumn;
    // Kolom role kasir.
    @FXML private TableColumn<Cashier, String> roleColumn;
    // Kolom gender kasir.
    @FXML private TableColumn<Cashier, String> genderColumn;
    // Kolom tanggal lahir kasir.
    @FXML private TableColumn<Cashier, String> birthDateColumn;
    // Kolom username kasir.
    @FXML private TableColumn<Cashier, String> usernameColumn;

    // DAO untuk operasi data kasir di database.
    private final PersonDAO dao = new PersonDAO();

    /**
     * Dipanggil otomatis oleh FXML. Mengisi pilihan role, menyiapkan isi setiap kolom tabel,
     * menyalin baris yang dipilih ke form, lalu memuat daftar kasir.
     */
    @FXML private void initialize(){
        // Mengisi pilihan role hanya dengan "Kasir".
        roleComboBox.setItems(FXCollections.observableArrayList("Kasir"));
        // Menetapkan "Kasir" sebagai nilai awal role.
        roleComboBox.setValue("Kasir");
        // Kolom nama mengambil nama kasir.
        nameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));
        // Kolom role mengambil label role kasir.
        roleColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getrole()));
        // Kolom gender mengambil gender yang sudah dinormalkan untuk tampilan.
        genderColumn.setCellValueFactory(cell -> new SimpleStringProperty(displayGenderValue(cell.getValue().getGender())));
        // Kolom tanggal lahir menampilkan tanggal, atau "-" jika belum diisi.
        birthDateColumn.setCellValueFactory(cell -> {
            // Mengambil objek kasir dari baris ini.
            Cashier cashier = cell.getValue();
            // Mengembalikan tanggal lahir sebagai teks, atau "-" jika null.
            return new SimpleStringProperty(cashier.getBirthDate() != null ? cashier.getBirthDate().toString() : "-");
        });
        // Kolom username mengambil username kasir.
        usernameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getUsername()));

        // Saat baris dipilih, salin datanya ke form. Password sengaja dikosongkan.
        cashierTable.getSelectionModel().selectedItemProperty().addListener((observable, oldCashier, cashier) -> {
            // Hanya diproses jika ada baris yang dipilih.
            if (cashier != null) {
                // Menyalin nama ke form.
                nameField.setText(cashier.getName());
                // Menyalin username ke form.
                usernameField.setText(cashier.getUsername());
                // Memilih radio laki-laki jika gendernya "Male".
                maleRadio.setSelected("Male".equals(cashier.getGender()));
                // Memilih radio perempuan jika gendernya "Female".
                femaleRadio.setSelected("Female".equals(cashier.getGender()));
                // Menyalin tanggal lahir ke date picker.
                birthDatePicker.setValue(cashier.getBirthDate());
                // Mengosongkan password agar tidak menampilkan atau menyalin password lama.
                passwordField.clear();
            }
        });
        // Memuat daftar kasir dari database ke tabel.
        refreshList();
    }

    /** Aksi tombol Tambah: baca form, simpan kasir baru lewat DAO, lalu segarkan tabel. */
    @FXML private void add() {
        // Blok try untuk menangkap error saat menyimpan.
        try {
            // Menyimpan kasir baru dengan data dari form (nama, username, password, gender, tanggal lahir).
            dao.addCashier(nameField.getText(), usernameField.getText(), passwordField.getText(),
                    selectedGender(), birthDatePicker.getValue());
            // Mengosongkan form.
            clear();
            // Memuat ulang tabel.
            refreshList();
            // Menampilkan pesan sukses.
            new Alert(Alert.AlertType.INFORMATION, "Kasir berhasil ditambahkan.").showAndWait();
        } catch (Exception e) {
            // Menampilkan pesan error beserta alasan kegagalannya.
            new Alert(Alert.AlertType.ERROR, "Kasir gagal ditambahkan: " + e.getMessage()).showAndWait();
        }
    }

    /**
     * Aksi tombol Ubah: memperbarui kasir yang dipilih di tabel dengan data dari form.
     * Jika yang diubah adalah kasir yang sedang login, data sesi juga diperbarui.
     */
    @FXML private void update() {
        // Mengambil baris kasir yang sedang dipilih; ini menjadi identitas data yang diperbarui.
        Cashier selected = cashierTable.getSelectionModel().getSelectedItem();
        // Jika belum ada yang dipilih, tampilkan peringatan dan hentikan method.
        if (selected == null) {
            // Menampilkan peringatan.
            new Alert(Alert.AlertType.WARNING, "Pilih kasir yang ingin diubah.").showAndWait();
            // Keluar dari method.
            return;
        }
        // Blok try untuk menangkap error saat memperbarui.
        try {
            // Mengambil nama dari form dan menghapus spasi di awal/akhir.
            String name = nameField.getText().trim();
            // Mengambil username dari form dan menghapus spasi di awal/akhir.
            String username = usernameField.getText().trim();
            // Mengambil password dari form (boleh kosong, berarti tidak diganti).
            String password = passwordField.getText();
            // Mengambil gender yang dipilih.
            String gender = selectedGender();
            // Mengambil tanggal lahir dari date picker.
            LocalDate birthDate = birthDatePicker.getValue();

            // Memperbarui data kasir di database sesuai ID yang dipilih.
            dao.updateCashier(selected.getId(), name, username, password, gender, birthDate);
            // Jika kasir yang diubah adalah kasir yang sedang login, perbarui juga data di sesi.
            if (Session.currentCashier != null && Session.currentCashier.getId() == selected.getId()) {
                // Memperbarui nama di sesi.
                Session.currentCashier.setName(name);
                // Memperbarui username di sesi.
                Session.currentCashier.setUsername(username);
                // Memperbarui gender di sesi.
                Session.currentCashier.setGender(gender);
                // Memperbarui tanggal lahir di sesi.
                Session.currentCashier.setBirthDate(birthDate);
            }
            // Mengosongkan form.
            clear();
            // Memuat ulang tabel.
            refreshList();
            // Menampilkan pesan sukses.
            new Alert(Alert.AlertType.INFORMATION, "Data kasir berhasil diubah.").showAndWait();
        } catch (Exception e) {
            // Menampilkan pesan error beserta alasan kegagalannya.
            new Alert(Alert.AlertType.ERROR, "Data kasir gagal diubah: " + e.getMessage()).showAndWait();
        }
    }

    /**
     * Aksi tombol Hapus: minta konfirmasi, lalu hapus kasir yang dipilih.
     * Jika kasir yang dihapus adalah kasir yang sedang login, sesi dikosongkan.
     */
    @FXML private void delete() {
        // Mengambil baris kasir yang sedang dipilih.
        Cashier selected = cashierTable.getSelectionModel().getSelectedItem();
        // Jika belum ada yang dipilih, tampilkan peringatan dan hentikan method.
        if (selected == null) {
            // Menampilkan peringatan.
            new Alert(Alert.AlertType.WARNING, "Pilih kasir yang ingin dihapus.").showAndWait();
            // Keluar dari method.
            return;
        }
        // Membuat dialog konfirmasi dengan tombol Batal dan OK.
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Hapus kasir " + selected.getName() + "?",
                javafx.scene.control.ButtonType.CANCEL,
                javafx.scene.control.ButtonType.OK);
        // Mengatur judul dialog.
        confirmation.setTitle("Konfirmasi Hapus");
        // Menampilkan dialog dan berhenti jika pengguna tidak menekan OK.
        if (confirmation.showAndWait().orElse(javafx.scene.control.ButtonType.CANCEL)
                != javafx.scene.control.ButtonType.OK) {
            // Keluar dari method karena penghapusan dibatalkan.
            return;
        }
        // Blok try untuk menangkap error saat menghapus.
        try {
            // Menghapus person (kasir) dari database berdasarkan ID.
            dao.deletePerson(selected.getId());
            // Jika kasir yang dihapus adalah kasir yang sedang login, kosongkan sesi.
            if (Session.currentCashier != null && Session.currentCashier.getId() == selected.getId()) {
                // Menghapus sesi kasir.
                Session.currentCashier = null;
            }
            // Mengosongkan form.
            clear();
            // Memuat ulang tabel.
            refreshList();
        } catch (Exception e) {
            // Menampilkan pesan error beserta alasan kegagalannya.
            new Alert(Alert.AlertType.ERROR, "Kasir gagal dihapus: " + e.getMessage()).showAndWait();
        }
    }

    /** Aksi tombol Bersihkan: kosongkan semua input dan lepas pilihan baris. */
    @FXML private void clear() {
        // Mengosongkan field nama.
        nameField.clear();
        // Mengosongkan field username.
        usernameField.clear();
        // Mengosongkan field password.
        passwordField.clear();
        // Mengosongkan tanggal lahir.
        birthDatePicker.setValue(null);
        // Memilih radio laki-laki sebagai default.
        maleRadio.setSelected(true);
        // Melepas pilihan baris di tabel.
        cashierTable.getSelectionModel().clearSelection();
    }

    /** Mengubah pilihan radio button gender menjadi teks "Male" atau "Female" untuk disimpan. Mengembalikan null jika belum dipilih. */
    private String selectedGender() {
        // Jika radio laki-laki dipilih, kembalikan "Male".
        if (maleRadio.isSelected()) return "Male";
        // Jika radio perempuan dipilih, kembalikan "Female".
        if (femaleRadio.isSelected()) return "Female";
        // Jika belum ada yang dipilih, kembalikan null.
        return null;
    }

    /** Menormalkan nilai gender (tidak membedakan huruf besar/kecil) sebelum ditampilkan di kolom tabel. */
    private String displayGenderValue(String value) {
        // Jika nilai null, kembalikan string kosong.
        if (value == null) return "";
        // Jika "Male" (tanpa memperhatikan huruf besar/kecil), kembalikan "Male"; jika "Female", kembalikan "Female"; selain itu kembalikan nilai aslinya.
        return "Male".equalsIgnoreCase(value) ? "Male" : "Female".equalsIgnoreCase(value) ? "Female" : value;
    }

    /** Memuat ulang daftar kasir dari database ke tabel. */
    private void refreshList() {
        // Blok try untuk menangkap error saat mengambil data.
        try {
            // Mengambil daftar kasir dan memasangnya sebagai isi tabel.
            cashierTable.setItems(FXCollections.observableArrayList(dao.getCashiers()));
        } catch (Exception e) {
            // Menampilkan pesan error jika data gagal dimuat.
            new Alert(Alert.AlertType.ERROR, "Data kasir gagal dimuat: " + e.getMessage()).showAndWait();
        }
    }
}
