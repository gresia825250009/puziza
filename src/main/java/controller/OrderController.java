package main.java.controller;

// Import PenjualanDAO dari package database untuk menyimpan transaksi.
import main.java.database.PenjualanDAO;
// Import PizzaDAO dari package database untuk mengambil daftar menu pizza.
import main.java.database.PizzaDAO;
// Import PersonDAO dari package database untuk mengambil data customer dan kasir.
import main.java.database.PersonDAO;
// Import Cashier dari model sebagai tipe data kasir.
import main.java.model.Cashier;
// Import Customer dari model sebagai tipe data customer.
import main.java.model.Customer;
// Import Penjualan dari model sebagai keranjang/transaksi.
import main.java.model.Penjualan;
// Import Pizza dari model sebagai tipe data menu pizza.
import main.java.model.Pizza;

// Import SimpleStringProperty dari JavaFX untuk memberi nilai teks pada setiap sel tabel.
import javafx.beans.property.SimpleStringProperty;
// Import semua kelas koleksi JavaFX (FXCollections, ObservableList, dll.) sebagai library UI.
import javafx.collections.*;
// Import anotasi FXML dari JavaFX untuk menghubungkan komponen dan method dengan file FXML.
import javafx.fxml.FXML;
// Import FXMLLoader dari JavaFX untuk memuat halaman struk (invoice.fxml).
import javafx.fxml.FXMLLoader;
// Import semua kontrol JavaFX (ComboBox, TableView, Dialog, Alert, dll.) sebagai library UI.
import javafx.scene.control.*;
// Import LocalDateTime dari java.time (library standar Java) untuk waktu transaksi.
import java.time.LocalDateTime;
// Import List dari java.util sebagai tipe daftar kasir.
import java.util.List;
// Import Map dari java.util untuk tipe entri item keranjang.
import java.util.Map;
// Import UUID dari java.util (library standar Java) untuk membuat kode transaksi yang unik.
import java.util.UUID;

/**
 * Class OrderController.
 * Controller halaman pemesanan (kasir). Alur kerjanya:
 * 1. Memilih pizza dan jumlahnya, lalu menambahkannya ke keranjang.
 * 2. Mengisi nama customer (opsional) dan memilih kasir yang melayani.
 * 3. Checkout: transaksi disimpan ke database, invoice ditampilkan, dan keranjang dikosongkan.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class OrderController {

    // ComboBox pilihan menu pizza.
    @FXML private ComboBox<Pizza> pizzaCombo;
    // Spinner jumlah pesanan.
    @FXML private Spinner<Integer> quantitySpinner;
    // ComboBox nama customer (bisa diketik manual).
    @FXML private ComboBox<String> customerCombo;
    // ComboBox pilihan kasir yang melayani.
    @FXML private ComboBox<Cashier> cashierCombo;

    // Tabel keranjang; setiap baris adalah pasangan (pizza, jumlah).
    @FXML private TableView<Map.Entry<Pizza, Integer>> cartTable;
    // Kolom customer di keranjang.
    @FXML private TableColumn<Map.Entry<Pizza, Integer>, String> customerColumn;
    // Kolom nama pizza di keranjang.
    @FXML private TableColumn<Map.Entry<Pizza, Integer>, String> nameColumn;
    // Kolom ukuran pizza di keranjang.
    @FXML private TableColumn<Map.Entry<Pizza, Integer>, String> sizeColumn;
    // Kolom jumlah di keranjang.
    @FXML private TableColumn<Map.Entry<Pizza, Integer>, String> qtyColumn;
    // Kolom subtotal per baris di keranjang.
    @FXML private TableColumn<Map.Entry<Pizza, Integer>, String> subtotalColumn;

    // Label ringkasan subtotal, pajak, dan total.
    @FXML private Label totalLabel;

    // Keranjang belanja yang sedang diisi; berisi item pesanan dan dihitung totalnya (belum ada ID, kode, atau customer).
    private final Penjualan cart = new Penjualan(0, null, null, null, null);

    // DAO untuk mengambil daftar menu pizza.
    private final PizzaDAO pizzaDAO = new PizzaDAO();

    /**
     * Dipanggil otomatis oleh FXML. Mengisi pilihan pizza, customer, dan kasir,
     * memilih kasir yang sedang login sebagai default, dan menyiapkan kolom keranjang.
     */
    @FXML
    private void initialize() {
        // Jumlah pesanan per item: minimum 1, maksimum 20, nilai awal 1.
        quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1,20,1));
        // Blok try untuk mengambil daftar pizza.
        try {
            // Memasukkan seluruh pizza dari database ke ComboBox pizza.
            pizzaCombo.setItems(FXCollections.observableArrayList(pizzaDAO.getAll()));
        } catch (Exception e) {
            // Menampilkan pesan error jika gagal.
            showError(e);
        }

        // Blok try untuk mengambil data customer dan kasir.
        try {
            // Membuat daftar kosong berisi nama customer untuk ComboBox customer.
            ObservableList<String> names = FXCollections.observableArrayList();
            // Mengambil semua customer dan menambahkan namanya ke daftar.
            for (Customer customer : new PersonDAO().getCustomers()) {
                // Menambahkan nama customer.
                names.add(customer.getName());
            }
            // Memasang daftar nama customer ke ComboBox.
            customerCombo.setItems(names);
            // Mengambil seluruh kasir dari database.
            List<Cashier> cashiers = new PersonDAO().getCashiers();
            // Memasang daftar kasir ke ComboBox kasir.
            cashierCombo.setItems(FXCollections.observableArrayList(cashiers));
            // Kasir yang sedang login otomatis dipilih sebagai kasir yang melayani.
            if (Session.currentCashier != null) {
                // Mencari kasir di daftar yang ID-nya sama dengan kasir yang login.
                for (Cashier cashier : cashiers) {
                    // Jika ID cocok, pilih kasir tersebut di ComboBox.
                    if (cashier.getId() == Session.currentCashier.getId()) {
                        // Menetapkan kasir yang cocok sebagai nilai terpilih.
                        cashierCombo.setValue(cashier);
                    }
                }
            }
        } catch (Exception e) {
            // Menampilkan pesan error jika gagal.
            showError(e);
        }

        // Kolom customer mengikuti isi editor ComboBox; setiap perubahan nama memperbarui tabel.
        customerColumn.setCellValueFactory(d -> new SimpleStringProperty(currentCustomerName()));
        // Saat teks di editor customer berubah, segarkan tabel keranjang.
        customerCombo.getEditor().textProperty().addListener((observable, oldName, newName) -> cartTable.refresh());
        // Saat pilihan customer berubah, segarkan tabel keranjang.
        customerCombo.valueProperty().addListener((observable, oldName, newName) -> cartTable.refresh());
        // Kolom nama mengambil nama pizza dari kunci entri.
        nameColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKey().getName()));
        // Kolom ukuran mengambil ukuran pizza dari kunci entri.
        sizeColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKey().getSize()));
        // Kolom jumlah mengambil nilai entri (jumlah unit) dan mengubahnya menjadi teks.
        qtyColumn.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getValue())));
        // Kolom subtotal menghitung subtotal baris dan menampilkannya dalam format Rupiah.
        subtotalColumn.setCellValueFactory(d -> new SimpleStringProperty(
                String.format("Rp%,.0f", cart.getLineSubtotal(d.getValue().getKey()))));
        // Menampilkan isi keranjang dan total awal.
        refreshCart();
    }

    /** Aksi tombol Tambah Item: masukkan pizza yang dipilih beserta jumlahnya ke keranjang. */
    @FXML
    private void addItem() {
        // Mengambil pizza yang dipilih di ComboBox.
        Pizza p = pizzaCombo.getValue();
        // Jika belum ada pizza yang dipilih, tampilkan peringatan dan hentikan method.
        if (p == null) {
            // Menampilkan peringatan.
            warn("Pilih pizza terlebih dahulu.");
            // Keluar dari method.
            return;
        }
        // Menambahkan pizza ke keranjang sesuai jumlah dari spinner.
        cart.addPizza(p, quantitySpinner.getValue());
        // Memperbarui tabel dan total.
        refreshCart();
    }

    /** Aksi tombol Bersihkan Keranjang: hapus semua item dan hitung ulang total. */
    @FXML
    private void clearCart() {
        // Menghapus semua item dari keranjang.
        cart.clearItems();
        // Memperbarui tabel dan total.
        refreshCart();
    }

    /**
     * Aksi tombol Checkout.
     * 1. Validasi: keranjang tidak boleh kosong dan kasir harus dipilih.
     * 2. Nama customer dicari di database; jika belum ada, dibuat sebagai customer baru.
     *    Jika kolom nama kosong, transaksi dicatat sebagai walk-in (customer null).
     * 3. Transaksi disimpan dengan kode unik "PZ-XXXXXXXX" dan waktu saat ini.
     * 4. Invoice ditampilkan dalam dialog. Setelah ditutup, keranjang dikosongkan.
     *    Jika pengguna memilih "Kembali ke Halaman Utama", aplikasi kembali ke halaman sambutan.
     */
    @FXML
    private void checkout() {
        // Jika keranjang kosong, tampilkan peringatan dan hentikan method.
        if (cart.isEmpty()) {
            // Menampilkan peringatan.
            warn("Keranjang masih kosong.");
            // Keluar dari method.
            return;
        }
        // Jika kasir belum dipilih, tampilkan peringatan dan hentikan method.
        if (cashierCombo.getValue() == null) {
            // Menampilkan peringatan.
            warn("Pilih kasir yang melayani terlebih dahulu.");
            // Keluar dari method.
            return;
        }

        // Blok try untuk menangkap error saat menyimpan dan menampilkan struk.
        try {
            // Mengambil teks nama customer dari editor ComboBox.
            String nama = customerCombo.getEditor().getText();
            // Jika nama kosong, customer dibiarkan null (walk-in); jika tidak, cari atau buat customer dengan nama tersebut.
            Customer customer = (nama == null || nama.isBlank())
                    ? null
                    : new PersonDAO().findOrCreateCustomer(nama.trim());
            // Membuat kode transaksi unik dengan awalan "PZ-" dan 8 karakter pertama UUID dalam huruf besar.
            cart.setSaleCode("PZ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            // Mengisi waktu transaksi dengan waktu saat ini.
            cart.setCreatedAt(LocalDateTime.now());
            // Mengisi customer transaksi (bisa null untuk walk-in).
            cart.setCustomer(customer);
            // Mengisi kasir yang melayani.
            cart.setCashier(cashierCombo.getValue());
            // Menyimpan transaksi ke database.
            new PenjualanDAO().save(cart);

            // Membuat loader untuk halaman struk invoice.fxml.
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/resources/invoice.fxml"));
            // Memuat tampilan struk.
            javafx.scene.Parent view = loader.load();
            // Mengambil controller dari halaman struk.
            InvoiceController controller = loader.getController();
            // Mengirim teks invoice hasil transaksi ke halaman struk.
            controller.setInvoice(cart.generateInvoice());

            // Tombol "Pesan Lagi" untuk menutup dialog dan lanjut memesan.
            ButtonType lagi = new ButtonType("Pesan Lagi", ButtonBar.ButtonData.CANCEL_CLOSE);
            // Tombol "Kembali ke Halaman Utama" untuk menutup dialog lalu kembali ke sambutan.
            ButtonType utama = new ButtonType("Kembali ke Halaman Utama", ButtonBar.ButtonData.OK_DONE);
            // Membuat dialog untuk menampilkan struk; tipe hasil berupa ButtonType.
            Dialog<ButtonType> dialog = new Dialog<>();
            // Mengatur judul dialog struk.
            dialog.setTitle("Struk Puziza");
            // Memasang tampilan struk sebagai isi dialog.
            dialog.getDialogPane().setContent(view);
            // Menambahkan kedua tombol ke dialog.
            dialog.getDialogPane().getButtonTypes().addAll(lagi, utama);
            // Menampilkan dialog dan menunggu pilihan; jika ditutup tanpa memilih, dianggap "Pesan Lagi".
            ButtonType pilih = dialog.showAndWait().orElse(lagi);

            // Mengosongkan keranjang setelah transaksi selesai.
            cart.clearItems();
            // Memperbarui tabel dan total.
            refreshCart();
            // Jika pengguna memilih kembali ke halaman utama, pindah ke sambutan.
            if (pilih == utama) {
                // Memanggil method kembali ke halaman utama.
                backToHome();
            }
        } catch (Exception e) {
            // Menampilkan pesan error.
            showError(e);
        }
    }

    /** Aksi tombol Kembali: pindah ke halaman sambutan. */
    @FXML
    private void backToHome() {
        // Blok try untuk menangkap error saat pindah halaman.
        try {
            // Memindahkan window ke halaman sambutan dengan mengambil window dari tabel keranjang.
            Nav.home((javafx.stage.Stage) cartTable.getScene().getWindow());
        } catch (Exception e) {
            // Menampilkan pesan error.
            showError(e);
        }
    }

    /** Memperbarui isi tabel keranjang dari data transaksi, lalu menghitung ulang total. */
    private void refreshCart() {
        // Memasang isi keranjang (setiap entri pizza dan jumlahnya) sebagai isi tabel.
        cartTable.setItems(FXCollections.observableArrayList(cart.getItems().entrySet()));
        // Menghitung ulang dan menampilkan total.
        refreshTotal();
    }

    /** Menampilkan subtotal, pajak 10%, dan total pada label ringkasan. */
    private void refreshTotal() {
        // Menampilkan subtotal, pajak, dan total dalam satu teks dengan format Rupiah.
        totalLabel.setText(String.format(
                "Total sebelum pajak: Rp%,.0f | Pajak 10%%: Rp%,.0f | Total: Rp%,.0f",
                cart.getSubtotal(),
                cart.getTax(),
                cart.getTotal()));
    }

    /** Nama customer yang tampil di tabel keranjang; "Walk-in" jika kolom nama kosong. */
    private String currentCustomerName() {
        // Mengambil teks nama dari editor ComboBox customer.
        String name = customerCombo.getEditor().getText();
        // Jika kosong, kembalikan "Walk-in"; jika tidak, kembalikan nama tanpa spasi di awal/akhir.
        return name == null || name.isBlank() ? "Walk-in" : name.trim();
    }

    /** Menampilkan peringatan untuk input yang belum lengkap atau belum sesuai. */
    private void warn(String s) {
        // Membuat dialog peringatan dengan pesan tersebut dan menunggu pengguna menutupnya.
        new Alert(Alert.AlertType.WARNING, s).showAndWait();
    }

    /** Menampilkan detail kesalahan dari proses data atau database. */
    private void showError(Exception e) {
        // Membuat dialog error dengan pesan dari exception dan menunggu pengguna menutupnya.
        new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
    }
}
