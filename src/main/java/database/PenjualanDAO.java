package main.java.database;

// Import Pizza dari model untuk tipe item di dalam transaksi.
import main.java.model.Pizza;
// Import Penjualan dari model sebagai data transaksi yang akan disimpan.
import main.java.model.Penjualan;
// Import SaleHistory dari model sebagai data satu baris riwayat penjualan.
import main.java.model.SaleHistory;

// Import semua kelas JDBC di java.sql (Connection, PreparedStatement, ResultSet, dll.) sebagai library database.
import java.sql.*;
// Import Map dari java.util untuk membaca entri item transaksi.
import java.util.Map;
// Import ArrayList dari java.util untuk membuat daftar yang bisa diubah ukurannya.
import java.util.ArrayList;
// Import List dari java.util sebagai tipe daftar hasil.
import java.util.List;

/**
 * Class PenjualanDAO.
 * Data Access Object untuk transaksi penjualan: menyimpan transaksi
 * beserta item-itemnya ke tabel sales, dan membaca riwayatnya.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class PenjualanDAO {

    /**
     * Menyimpan satu transaksi ke tabel sales dan mengembalikan ID yang dibuat database.
     *
     * Kolom sales: id, sale_code, created_at, customer_id, cashier_id, quantity, listproduk.
     * - listproduk berisi ID pizza, satu ID untuk setiap unit yang dipesan (berbentuk array).
     * - quantity berisi total unit yang dipesan.
     *
     * Proses dijalankan dalam satu transaksi database: jika gagal, semuanya di-rollback.
     */
    public int save(Penjualan penjualan) throws SQLException {
        // Memastikan transaksi tidak null dan memiliki minimal satu item.
        if (penjualan == null || penjualan.getItems().isEmpty()) {
            // Melempar error jika transaksi kosong.
            throw new IllegalArgumentException("Transaksi harus memiliki minimal satu produk.");
        }

        // Query INSERT ke tabel sales dengan 6 parameter (?) yang akan diisi nanti.
        String sql = "INSERT INTO sales(sale_code, created_at, customer_id, cashier_id, quantity, listproduk) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        // Membuka koneksi database; otomatis ditutup setelah blok selesai.
        try (Connection c = PostgreSQLConnection.getConnection()) {
            // Mematikan auto-commit agar semua perintah dijalankan dalam satu transaksi.
            c.setAutoCommit(false);
            // Mencoba menjalankan proses berikut; jika gagal, error ditangani di blok catch.
            try {
                // Menghitung total unit seluruh item untuk kolom quantity.
                int quantity = penjualan.getTotalQuantity();
                // Membuat daftar kosong untuk menampung ID pizza per unit.
                List<Integer> ids = new ArrayList<>();
                // Menelusuri setiap pizza dan jumlahnya di dalam transaksi.
                for (Map.Entry<Pizza, Integer> entry : penjualan.getItems().entrySet()) {
                    // Mengambil objek pizza dari entri.
                    Pizza pizza = entry.getKey();
                    // Memastikan pizza memiliki ID valid dari database.
                    if (pizza.getId() <= 0) {
                        // Melempar error jika ID pizza tidak valid.
                        throw new SQLException("Ada produk tanpa ID pizza yang valid.");
                    }
                    // ID pizza diulang sesuai jumlah unit, sehingga array merepresentasikan setiap item.
                    for (int i = 0; i < entry.getValue(); i++) {
                        // Menambahkan ID pizza satu kali untuk setiap unit.
                        ids.add(pizza.getId());
                    }
                }
                // Mengubah daftar ID menjadi array Integer untuk dikirim ke database.
                Integer[] productIds = ids.toArray(new Integer[0]);
                // Membuat array SQL bertipe integer dari array ID tersebut.
                Array productArray = c.createArrayOf("integer", productIds);

                // Menyiapkan INSERT dengan opsi mengembalikan ID yang dibuat database.
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    // Mengisi parameter 1 dengan kode transaksi.
                    ps.setString(1, penjualan.getSaleCode());
                    // Mengisi parameter 2 dengan waktu transaksi, diubah ke Timestamp.
                    ps.setTimestamp(2, Timestamp.valueOf(penjualan.getCreatedAt()));
                    // Customer boleh kosong (NULL), misalnya untuk walk-in.
                    if (penjualan.getCustomer() == null) ps.setNull(3, Types.INTEGER);
                    // Jika customer ada, isi dengan ID-nya.
                    else ps.setInt(3, penjualan.getCustomer().getId());
                    // Kasir boleh kosong (NULL).
                    if (penjualan.getCashier() == null) ps.setNull(4, Types.INTEGER);
                    // Jika kasir ada, isi dengan ID-nya.
                    else ps.setInt(4, penjualan.getCashier().getId());
                    // Mengisi parameter 5 dengan total jumlah unit.
                    ps.setInt(5, quantity);
                    // Mengisi parameter 6 dengan array ID pizza.
                    ps.setArray(6, productArray);
                    // Menjalankan INSERT.
                    ps.executeUpdate();

                    // Membaca ID yang dibuat database untuk baris baru.
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        // Melempar error jika ID tidak dikembalikan.
                        if (!keys.next()) throw new SQLException("Gagal mendapatkan ID transaksi.");
                        // Mengambil ID dari kolom pertama.
                        int generatedId = keys.getInt(1);
                        // Menyimpan semua perubahan ke database.
                        c.commit();
                        // Mengembalikan ID transaksi yang baru dibuat.
                        return generatedId;
                    }
                } finally {
                    // Melepas array SQL dari memori setelah selesai digunakan.
                    productArray.free();
                }
            } catch (SQLException | RuntimeException e) {
                // Membatalkan semua perubahan jika terjadi error.
                c.rollback();
                // Melempar kembali error agar pemanggil tahu transaksi gagal.
                throw e;
            }
        }
    }

    /**
     * Mengambil riwayat penjualan terbaru di urutan teratas (ORDER BY id DESC).
     * Customer yang tidak tercatat ditampilkan sebagai "Walk-in" dan kasir kosong sebagai "-".
     * Hanya data yang tersedia pada tabel sales yang ditampilkan.
     */
    public List<SaleHistory> getHistory() throws SQLException {
        // Membuat daftar kosong untuk menampung hasil riwayat.
        List<SaleHistory> rows = new ArrayList<>();
        // Query yang menggabungkan sales dengan persons untuk mengambil nama customer dan kasir.
        String sql = "SELECT s.sale_code, s.created_at, s.quantity, "
                // Nama customer; jika NULL diganti "Walk-in".
                + "COALESCE(pc.full_name, 'Walk-in') AS customer_name, "
                // Nama kasir; jika NULL diganti "-".
                + "COALESCE(pk.full_name, '-') AS cashier_name "
                + "FROM sales s "
                // LEFT JOIN agar transaksi tanpa customer tetap tampil.
                + "LEFT JOIN persons pc ON pc.id = s.customer_id "
                // LEFT JOIN agar transaksi tanpa kasir tetap tampil.
                + "LEFT JOIN persons pk ON pk.id = s.cashier_id "
                // Urutkan dari transaksi terbaru.
                + "ORDER BY s.id DESC";
        // Membuka koneksi, menyiapkan query, dan menjalankannya; semuanya ditutup otomatis.
        try (Connection c = PostgreSQLConnection.getConnection();
             // Menyiapkan query riwayat penjualan.
             PreparedStatement ps = c.prepareStatement(sql);
             // Menjalankan query riwayat penjualan.
             ResultSet rs = ps.executeQuery()) {
            // Membaca setiap baris hasil query.
            while (rs.next()) {
                // Mengambil waktu transaksi sebagai Timestamp.
                Timestamp timestamp = rs.getTimestamp("created_at");
                // Membuat objek SaleHistory dari kolom-kolom baris ini dan menambahkannya ke daftar.
                rows.add(new SaleHistory(
                        // Kode transaksi.
                        rs.getString("sale_code"),
                        // Waktu transaksi diubah ke LocalDateTime, atau null jika kosong.
                        timestamp == null ? null : timestamp.toLocalDateTime(),
                        // Jumlah unit.
                        rs.getInt("quantity"),
                        // Nama customer.
                        rs.getString("customer_name"),
                        // Nama kasir.
                        rs.getString("cashier_name")));
            }
        }
        // Mengembalikan seluruh riwayat.
        return rows;
    }
}
