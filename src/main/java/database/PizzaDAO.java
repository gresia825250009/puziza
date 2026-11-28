package main.java.database;

// Import Pizza (kelas abstrak) dari model sebagai tipe data menu pizza.
import main.java.model.Pizza;
// Import CheeseMania dari model sebagai subtype pizza CheeseMania.
import main.java.model.CheeseMania;
// Import VolcanoMeat dari model sebagai subtype pizza VolcanoMeat.
import main.java.model.VolcanoMeat;

// Import BufferedReader dari java.io (library standar Java) untuk membaca file baris per baris.
import java.io.BufferedReader;
// Import IOException dari java.io untuk error saat membaca file.
import java.io.IOException;
// Import InputStream dari java.io untuk membaca data dari resource.
import java.io.InputStream;
// Import InputStreamReader dari java.io untuk mengubah byte menjadi karakter.
import java.io.InputStreamReader;
// Import StandardCharsets dari java.nio untuk menentukan encoding UTF-8.
import java.nio.charset.StandardCharsets;
// Import semua kelas JDBC di java.sql (Connection, PreparedStatement, ResultSet, dll.) sebagai library database.
import java.sql.*;
// Import ArrayList dari java.util untuk membuat daftar yang bisa diubah ukurannya.
import java.util.ArrayList;
// Import List dari java.util sebagai tipe daftar.
import java.util.List;

/**
 * Class PizzaDAO.
 * Data Access Object untuk menu pizza. Mengelola tabel pizzas dan tabel subtype
 * (cheese_mania dan volcano_meat) yang menyimpan topping setiap varian.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class PizzaDAO {

    /**
     * Mengambil seluruh pizza, diurutkan berdasarkan ID.
     * Setiap baris diubah menjadi objek subtype (CheeseMania atau VolcanoMeat)
     * sesuai namanya.
     */
    public List<Pizza> getAll() throws SQLException {
        // Membuat daftar kosong untuk menampung pizza.
        List<Pizza> list = new ArrayList<>();
        // Query mengambil ID, nama, ukuran, dan harga dasar seluruh pizza, diurutkan
        // berdasarkan ID.
        String sql = "SELECT p.id, p.pizza_name, p.size, p.base_price FROM pizzas p ORDER BY p.id";
        // Membuka koneksi, menyiapkan query, dan menjalankannya; semuanya ditutup
        // otomatis.
        try (Connection c = PostgreSQLConnection.getConnection();
                // Menyiapkan query pengambilan seluruh pizza.
                PreparedStatement ps = c.prepareStatement(sql);
                // Menjalankan query pengambilan seluruh pizza.
                ResultSet rs = ps.executeQuery()) {
            // Membaca setiap baris hasil query.
            while (rs.next()) {
                // Membuat objek subtype pizza dari kolom-kolom baris ini dan menambahkannya ke
                // daftar.
                list.add(create(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getDouble(4)));
            }
        }
        // Mengembalikan daftar pizza.
        return list;
    }

    /**
     * Menambahkan menu pizza baru, lalu membuat relasi ke tabel subtype yang
     * sesuai.
     */
    public void insert(String name, String size, double price) throws SQLException {
        try (Connection c = PostgreSQLConnection.getConnection()) {
            c.setAutoCommit(false);

            try {
                // Mencegah dua proses insert memilih ID kosong yang sama secara bersamaan.
                try (Statement lock = c.createStatement()) {
                    lock.execute("LOCK TABLE pizzas IN EXCLUSIVE MODE");
                }

                // Mencari nomor ID terkecil yang belum digunakan.
                int newId;

                String findId = """
                        SELECT g.candidate
                        FROM generate_series(
                            1,
                            (SELECT COALESCE(MAX(id), 0) + 1 FROM pizzas)
                        ) AS g(candidate)
                        WHERE NOT EXISTS (
                            SELECT 1 FROM pizzas p WHERE p.id = g.candidate
                        )
                        ORDER BY g.candidate
                        LIMIT 1
                        """;

                try (PreparedStatement ps = c.prepareStatement(findId);
                        ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("ID pizza kosong tidak ditemukan.");
                    }

                    newId = rs.getInt(1);
                }

                // Memasukkan pizza menggunakan ID yang tersedia.
                String insertSql = "INSERT INTO pizzas(id, pizza_name, size, base_price) VALUES(?,?,?,?)";

                try (PreparedStatement ps = c.prepareStatement(insertSql)) {
                    ps.setInt(1, newId);
                    ps.setString(2, name);
                    ps.setString(3, size);
                    ps.setDouble(4, price);
                    ps.executeUpdate();
                }

                c.commit();

                // Sinkronkan subtype setelah insert berhasil.
                syncSubtype(newId, name, size);

            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /**
     * Mengubah nama, ukuran, atau harga pizza dengan ID tertentu, lalu
     * menyinkronkan subtype-nya.
     */
    public void update(int id, String name, String size, double price) throws SQLException {
        // Query UPDATE untuk nama, ukuran, dan harga pada ID tertentu.
        String sql = "UPDATE pizzas SET pizza_name=?,size=?,base_price=? WHERE id=?";
        // Membuka koneksi dan menyiapkan UPDATE; keduanya ditutup otomatis.
        try (Connection c = PostgreSQLConnection.getConnection();
                // Menyiapkan query INSERT/UPDATE pizza.
                PreparedStatement ps = c.prepareStatement(sql)) {
            // Mengisi nama baru.
            ps.setString(1, name);
            // Mengisi ukuran baru.
            ps.setString(2, size);
            // Mengisi harga baru.
            ps.setDouble(3, price);
            // Menentukan pizza yang diubah berdasarkan ID.
            ps.setInt(4, id);
            // Menjalankan UPDATE.
            ps.executeUpdate();
        }
        // Memperbarui relasi subtype karena nama mungkin berubah.
        syncSubtype(id, name, size);
    }

    /** Menghapus pizza dengan ID tertentu. */
    public void delete(int id) throws SQLException {
        // Membuka koneksi dan menyiapkan DELETE; keduanya ditutup otomatis.
        try (Connection c = PostgreSQLConnection.getConnection();
                // Menyiapkan DELETE pizza berdasarkan ID.
                PreparedStatement ps = c.prepareStatement("DELETE FROM pizzas WHERE id=?")) {
            // Mengisi ID pizza yang akan dihapus.
            ps.setInt(1, id);
            // Menjalankan DELETE.
            ps.executeUpdate();
        }
    }

    /**
     * Mengisi menu awal dari resource menu.txt (format per baris:
     * nama,ukuran,harga).
     *
     * Setiap baris divalidasi lebih dulu: harus tepat 3 kolom, nama dan ukuran
     * tidak kosong,
     * dan harga berupa angka tidak negatif. Data yang sudah ada (kombinasi nama dan
     * ukuran)
     * dilewati, sehingga method ini aman dipanggil berulang.
     */
    public static void seedMenuIfEmpty() throws SQLException, IOException {
        // Mencari menu.txt di classpath dengan path lengkap terlebih dahulu.
        InputStream menu = PizzaDAO.class.getResourceAsStream("/main/resources/menu.txt");
        // Jika tidak ditemukan, coba path di root resource.
        if (menu == null) {
            // Mencoba lokasi alternatif /menu.txt.
            menu = PizzaDAO.class.getResourceAsStream("/menu.txt");
        }
        // Jika file tetap tidak ditemukan, hentikan proses dengan error.
        if (menu == null) {
            // Melempar error bahwa file tidak ada.
            throw new IOException("File menu.txt tidak ditemukan di classpath.");
        }

        // Tahap 1: membaca dan memvalidasi seluruh isi file sebelum menyentuh database.
        // Daftar untuk menampung setiap baris yang sudah valid dalam bentuk array
        // [nama, ukuran, harga].
        List<String[]> entries = new ArrayList<>();
        // Membaca file sebagai UTF-8 baris per baris; reader ditutup otomatis.
        try (BufferedReader br = new BufferedReader(new InputStreamReader(menu, StandardCharsets.UTF_8))) {
            // Variabel untuk menampung satu baris teks.
            String line;
            // Membaca baris demi baris sampai akhir file (readLine mengembalikan null).
            while ((line = br.readLine()) != null) {
                // Melewati baris kosong.
                if (line.trim().isEmpty()) {
                    // Lanjut ke baris berikutnya.
                    continue;
                }
                // Memecah baris berdasarkan koma; -1 agar kolom kosong di akhir tetap dihitung.
                String[] fields = line.split(",", -1);
                // Memastikan baris memiliki 3 kolom dan nama serta ukuran tidak kosong.
                if (fields.length != 3
                        || fields[0].trim().isEmpty()
                        || fields[1].trim().isEmpty()) {
                    // Melempar error jika format baris salah.
                    throw new IOException("Format menu.txt tidak valid: " + line);
                }
                // Mencoba menjalankan proses berikut; jika gagal, error ditangani di blok
                // catch.
                try {
                    // Mengubah kolom harga menjadi angka desimal.
                    double price = Double.parseDouble(fields[2].trim());
                    // Memastikan harga tidak negatif.
                    if (price < 0) {
                        // Melempar error jika harga negatif.
                        throw new NumberFormatException("Harga tidak boleh negatif.");
                    }
                } catch (NumberFormatException e) {
                    // Mengubah error harga menjadi IOException dengan informasi baris yang salah.
                    throw new IOException("Harga pada menu.txt tidak valid: " + line, e);
                }
                // Menyimpan baris yang sudah valid (nama dan ukuran dirapikan dari spasi).
                entries.add(new String[] { fields[0].trim(), fields[1].trim(), fields[2].trim() });
            }
        }

        // Tahap 2: menyimpan semua baris dalam satu transaksi database.
        // Membuka koneksi database.
        try (Connection c = PostgreSQLConnection.getConnection()) {
            // Mematikan auto-commit agar semua baris berjalan dalam satu transaksi.
            c.setAutoCommit(false);
            // Mencoba menjalankan proses berikut; jika gagal, error ditangani di blok
            // catch.
            try {
                // Memproses setiap baris menu yang sudah valid.
                for (String[] entry : entries) {
                    // INSERT ... ON CONFLICT DO NOTHING melewati pizza yang sudah ada.
                    // Cek apakah pizza dengan nama dan ukuran yang sama sudah ada.
                    boolean exists = false;

                    try (PreparedStatement check = c.prepareStatement(
                            "SELECT id FROM pizzas WHERE pizza_name=? AND size=?")) {
                        check.setString(1, entry[0]);
                        check.setString(2, entry[1]);

                        try (ResultSet rs = check.executeQuery()) {
                            exists = rs.next();
                        }
                    }

                    // Hanya INSERT jika pizza belum tersedia.
                    if (!exists) {
                        try (PreparedStatement insert = c.prepareStatement(
                                "INSERT INTO pizzas(pizza_name,size,base_price) VALUES(?,?,?)")) {
                            insert.setString(1, entry[0]);
                            insert.setString(2, entry[1]);
                            insert.setDouble(3, Double.parseDouble(entry[2]));
                            insert.executeUpdate();
                        }
                    }
                    // Mengambil ID pizza untuk menghubungkannya ke tabel subtype.
                    try (PreparedStatement find = c.prepareStatement(
                            "SELECT id FROM pizzas WHERE pizza_name=? AND size=?")) {
                        // Mengisi nama pizza yang dicari.
                        find.setString(1, entry[0]);
                        // Mengisi ukuran pizza yang dicari.
                        find.setString(2, entry[1]);
                        // Menjalankan pencarian.
                        try (ResultSet id = find.executeQuery()) {
                            // Melempar error jika pizza tidak ditemukan setelah INSERT.
                            if (!id.next()) {
                                // Melempar error dengan nama dan ukuran pizza yang bermasalah.
                                throw new SQLException(
                                        "Pizza hasil seed tidak ditemukan: " + entry[0] + " " + entry[1]);
                            }
                            // Menentukan nama tabel subtype: cheese_mania untuk CheeseMania, selain itu
                            // volcano_meat.
                            String table = "CheeseMania".equalsIgnoreCase(entry[0])
                                    ? "cheese_mania"
                                    : "volcano_meat";
                            // Menentukan deskripsi topping sesuai nama pizza.
                            String topping = "CheeseMania".equalsIgnoreCase(entry[0])
                                    ? "Mozzarella and cheese"
                                    : "Beef, sausage, spicy sauce";
                            // ON CONFLICT memperbarui topping jika relasi subtype sudah ada (tidak membuat
                            // ganda).
                            try (PreparedStatement subtype = c.prepareStatement(
                                    "INSERT INTO " + table + "(pizza_id, topping_description) VALUES(?,?) "
                                            + "ON CONFLICT (pizza_id) DO UPDATE SET topping_description=EXCLUDED.topping_description")) {
                                // Mengisi ID pizza sebagai penghubung.
                                subtype.setInt(1, id.getInt(1));
                                // Mengisi deskripsi topping.
                                subtype.setString(2, topping);
                                // Menjalankan INSERT subtype.
                                subtype.executeUpdate();
                            }
                        }
                    }
                }
                // Menyimpan semua perubahan secara permanen.
                c.commit();
            } catch (SQLException | RuntimeException e) {
                // Membatalkan semua perubahan jika ada error.
                c.rollback();
                // Melempar kembali error ke pemanggil.
                throw e;
            }
        }
    }

    /**
     * Memastikan pizza hanya tercatat di tabel subtype yang sesuai dengan namanya:
     * relasi di tabel subtype lawan dihapus, lalu relasi di tabel yang benar
     * dibuat/diperbarui.
     */
    private void syncSubtype(int id, String name, String size) throws SQLException {
        // Menentukan tabel subtype yang benar berdasarkan nama pizza.
        String table = "CheeseMania".equalsIgnoreCase(name) ? "cheese_mania" : "volcano_meat";
        // Menentukan tabel subtype lawan (yang tidak benar untuk pizza ini).
        String other = table.equals("cheese_mania") ? "volcano_meat" : "cheese_mania";
        // Membuka koneksi database.
        try (Connection c = PostgreSQLConnection.getConnection()) {
            // Hapus relasi di tabel subtype lawan agar pizza tidak tercatat di dua tabel.
            try (PreparedStatement d = c.prepareStatement("DELETE FROM " + other + " WHERE pizza_id=?")) {
                // Mengisi ID pizza yang relasinya akan dihapus.
                d.setInt(1, id);
                // Menjalankan DELETE.
                d.executeUpdate();
            }
            // Menentukan deskripsi topping sesuai nama pizza.
            String topping = "CheeseMania".equalsIgnoreCase(name)
                    ? "Mozzarella and cheese"
                    : "Beef, sausage, spicy sauce";
            // Query INSERT ke tabel subtype yang benar; jika sudah ada, topping diperbarui.
            String sql = "INSERT INTO " + table
                    + "(pizza_id, topping_description) VALUES(?,?) "
                    + "ON CONFLICT (pizza_id) DO UPDATE SET topping_description=EXCLUDED.topping_description";
            // Menyiapkan INSERT.
            try (PreparedStatement p = c.prepareStatement(sql)) {
                // Mengisi ID pizza.
                p.setInt(1, id);
                // Mengisi deskripsi topping.
                p.setString(2, topping);
                // Menjalankan INSERT.
                p.executeUpdate();
            }
        }
    }

    /**
     * Membuat objek subtype model (CheeseMania atau VolcanoMeat) berdasarkan nama
     * pizza.
     */
    private Pizza create(int id, String name, String size, double price) {
        // Jika namanya CheeseMania, buat objek CheeseMania; selain itu buat
        // VolcanoMeat.
        return "CheeseMania".equalsIgnoreCase(name)
                ? new CheeseMania(id, size, price)
                : new VolcanoMeat(id, size, price);
    }
}
