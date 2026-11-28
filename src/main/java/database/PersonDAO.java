package main.java.database;

// Import Cashier dari model sebagai tipe data kasir.
import main.java.model.Cashier;
// Import Customer dari model sebagai tipe data customer.
import main.java.model.Customer;

// Import BCrypt dari library jBCrypt (lib/jbcrypt-0.4.jar) untuk membuat dan memverifikasi hash password.
import org.mindrot.jbcrypt.BCrypt;

// Import semua kelas JDBC di java.sql (Connection, PreparedStatement, ResultSet, dll.) sebagai library database.
import java.sql.*;
// Import LocalDate dari java.time untuk mengubah tanggal SQL menjadi tanggal Java.
import java.time.LocalDate;
// Import semua kelas koleksi di java.util (List, ArrayList, dll.).
import java.util.*;

/**
 * Class PersonDAO.
 * Data Access Object untuk data customer dan kasir.
 *
 * Tabel yang digunakan:
 * - persons: data identitas umum (nama, HP, tanggal daftar, role, gender, tanggal lahir).
 * - customers: detail customer (email, status langganan), terhubung ke persons lewat person_id.
 * - cashiers: akun login kasir (username, password_hash), terhubung ke persons lewat person_id.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class PersonDAO {

    // ================= CUSTOMER =================

    /** Mengambil seluruh customer, termasuk gender, tanggal lahir, dan status langganan. */
    public List<Customer> getCustomers() throws SQLException {
        // Membuat daftar kosong untuk menampung customer.
        List<Customer> out = new ArrayList<>();
        // Query yang menggabungkan persons dan customers berdasarkan person_id, diurutkan berdasarkan ID.
        String q = "SELECT p.id,p.full_name,p.phone,p.registered_at,c.email,p.gender,p.birth_date,c.subscribed "
                + "FROM persons p JOIN customers c ON c.person_id=p.id ORDER BY p.id";
        // Membuka koneksi, menyiapkan query, dan menjalankannya; semuanya ditutup otomatis.
        try (Connection c = PostgreSQLConnection.getConnection();
             // Menyiapkan query daftar customer.
             PreparedStatement ps = c.prepareStatement(q);
             // Menjalankan query dan menyiapkan hasilnya untuk dibaca.
             ResultSet r = ps.executeQuery()) {
            // Membaca setiap baris hasil query.
            while (r.next()) {
                // Mengambil tanggal lahir (kolom 7) sebagai tanggal SQL; bisa null.
                java.sql.Date birth = r.getDate(7);
                // Membuat objek Customer dari kolom-kolom baris ini dan menambahkannya ke daftar.
                out.add(new Customer(r.getInt(1), r.getString(2), r.getString(3),
                        // Tanggal registrasi (kolom 4) diubah ke LocalDate.
                        r.getDate(4).toLocalDate(), r.getString(5), r.getString(6),
                        // Tanggal lahir diubah ke LocalDate, atau null jika kosong.
                        birth == null ? null : birth.toLocalDate(), r.getBoolean(8)));
            }
        }
        // Mengembalikan daftar customer.
        return out;
    }

    /**
     * Menambahkan customer baru. Data disimpan ke persons dan customers
     * dalam satu transaksi; jika salah satu gagal, keduanya dibatalkan.
     */
    public void addCustomer(Customer x) throws SQLException {
        // Memvalidasi data customer; jika tidak valid, hentikan proses.
        if (!x.validate()) {
            // Melempar error dengan pesan syarat pengisian.
            throw new IllegalArgumentException("Nama, nomor HP (8-15 digit), gender, dan birthdate wajib diisi dengan benar.");
        }
        // Membuka koneksi database.
        try (Connection c = PostgreSQLConnection.getConnection()) {
            // Mematikan auto-commit agar kedua INSERT berjalan dalam satu transaksi.
            c.setAutoCommit(false);
            // Mencoba menjalankan proses berikut; jika gagal, error ditangani di blok catch.
            try {
                // Variabel untuk menyimpan ID person yang baru dibuat.
                int personId;
                // INSERT persons lebih dulu untuk mendapatkan ID baru.
                try (PreparedStatement p = c.prepareStatement(
                        "INSERT INTO persons(full_name,phone,registered_at,role,gender,birth_date) "
                                + "VALUES(?,?,CURRENT_DATE,'CUSTOMER',?,?)", Statement.RETURN_GENERATED_KEYS)) {
                    // Mengisi nama dengan spasi di awal/akhir dibuang.
                    p.setString(1, x.getName().trim());
                    // Mengisi nomor HP dengan spasi di awal/akhir dibuang.
                    p.setString(2, x.getPhone().trim());
                    // Mengisi gender.
                    p.setString(3, x.getGender());
                    // Mengisi tanggal lahir, diubah ke tanggal SQL.
                    p.setDate(4, java.sql.Date.valueOf(x.getBirthDate()));
                    // Menjalankan INSERT.
                    p.executeUpdate();
                    // Membaca ID yang dibuat database.
                    try (ResultSet keys = p.getGeneratedKeys()) {
                        // Melempar error jika ID tidak dikembalikan.
                        if (!keys.next()) throw new SQLException("ID customer baru tidak berhasil dibuat.");
                        // Menyimpan ID person baru.
                        personId = keys.getInt(1);
                    }
                }
                // INSERT customers menyimpan detail customer dengan person_id yang baru dibuat.
                try (PreparedStatement d = c.prepareStatement(
                        "INSERT INTO customers(person_id,email,subscribed) VALUES(?,?,?)")) {
                    // Mengisi person_id sebagai penghubung ke tabel persons.
                    d.setInt(1, personId);
                    // Mengisi email.
                    d.setString(2, x.getEmail());
                    // Mengisi status langganan.
                    d.setBoolean(3, x.isSubscribed());
                    // Menjalankan INSERT.
                    d.executeUpdate();
                }
                // Menyimpan kedua INSERT secara permanen.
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
     * Memperbarui profil customer beserta status langganannya.
     * Profil di persons dan detail di customers diubah dalam satu transaksi.
     */
    public void updateCustomer(Customer customer) throws SQLException {
        // Memastikan customer dipilih (ID harus positif).
        if (customer.getId() <= 0) throw new IllegalArgumentException("Pilih customer yang ingin diubah.");
        // Memvalidasi isi data customer.
        if (!customer.validate()) {
            // Melempar error dengan pesan syarat pengisian.
            throw new IllegalArgumentException("Nama, nomor HP (8-15 digit), gender, dan birthdate wajib diisi dengan benar.");
        }
        // Membuka koneksi database.
        try (Connection c = PostgreSQLConnection.getConnection()) {
            // Mematikan auto-commit agar kedua UPDATE berjalan dalam satu transaksi.
            c.setAutoCommit(false);
            // Mencoba menjalankan proses berikut; jika gagal, error ditangani di blok catch.
            try {
                // Menyiapkan UPDATE untuk profil di tabel persons, hanya untuk role CUSTOMER.
                try (PreparedStatement person = c.prepareStatement(
                        "UPDATE persons SET full_name=?,phone=?,gender=?,birth_date=? "
                                + "WHERE id=? AND role='CUSTOMER'")) {
                    // Mengisi nama (spasi di awal/akhir dibuang).
                    person.setString(1, customer.getName().trim());
                    // Mengisi nomor HP (spasi di awal/akhir dibuang).
                    person.setString(2, customer.getPhone().trim());
                    // Mengisi gender.
                    person.setString(3, customer.getGender());
                    // Mengisi tanggal lahir.
                    person.setDate(4, java.sql.Date.valueOf(customer.getBirthDate()));
                    // Menentukan baris yang diubah berdasarkan ID.
                    person.setInt(5, customer.getId());
                    // Melempar error jika tidak ada baris yang diubah.
                    if (person.executeUpdate() != 1) throw new SQLException("Data customer tidak ditemukan.");
                }
                // Menyiapkan UPDATE untuk detail di tabel customers.
                try (PreparedStatement details = c.prepareStatement(
                        "UPDATE customers SET email=?,subscribed=? WHERE person_id=?")) {
                    // Mengisi email.
                    details.setString(1, customer.getEmail());
                    // Mengisi status langganan.
                    details.setBoolean(2, customer.isSubscribed());
                    // Menentukan baris yang diubah berdasarkan person_id.
                    details.setInt(3, customer.getId());
                    // Melempar error jika tidak ada baris yang diubah.
                    if (details.executeUpdate() != 1) throw new SQLException("Data customer tidak ditemukan.");
                }
                // Menyimpan kedua UPDATE secara permanen.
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
     * Menghapus person berdasarkan ID (berlaku untuk customer maupun kasir).
     * Apakah data detail ikut terhapus atau penghapusan ditolak ditentukan
     * oleh aturan foreign key di database.
     */
    public void deletePerson(int id) throws SQLException {
        // Membuka koneksi dan menyiapkan DELETE; keduanya ditutup otomatis.
        try (Connection c = PostgreSQLConnection.getConnection();
             // Menyiapkan DELETE person berdasarkan ID.
             PreparedStatement p = c.prepareStatement("DELETE FROM persons WHERE id=?")) {
            // Mengisi ID person yang akan dihapus.
            p.setInt(1, id);
            // Menjalankan DELETE.
            p.executeUpdate();
        }
    }

    // ================= KASIR =================

    /**
     * Mengubah password menjadi hash BCrypt sebelum disimpan.
     * BCrypt lebih aman daripada SHA-256 biasa karena otomatis memakai salt acak
     * dan sengaja dibuat lambat agar tahan terhadap brute-force.
     */
    private static String hash(String pw) {
        // gensalt() membuat salt acak baru setiap pemanggilan (log_rounds default = 10, work factor 2^10).
        // Salt disimpan di dalam string hash hasilnya, sehingga tidak perlu kolom terpisah.
        return BCrypt.hashpw(pw, BCrypt.gensalt());
    }

    /**
     * Membentuk objek Cashier dari satu baris hasil query.
     * Kolom 1-7 sesuai urutan CASHIER_SQL; password tidak dibaca (diisi null).
     */
    private static Cashier cashierFrom(ResultSet r) throws SQLException {
        // Mengambil tanggal lahir (kolom 7) sebagai tanggal SQL; bisa null.
        java.sql.Date birthDate = r.getDate(7);
        // Membuat objek Cashier dari kolom-kolom baris ini.
        return new Cashier(
                // ID person (kolom 1).
                r.getInt(1),
                // Nama (kolom 2).
                r.getString(2),
                // Nomor HP (kolom 3).
                r.getString(3),
                // Tanggal registrasi (kolom 4) diubah ke LocalDate.
                r.getDate(4).toLocalDate(),
                // Username (kolom 5).
                r.getString(5),
                // Password tidak dibaca di sini demi keamanan, jadi diisi null.
                null,
                // Gender (kolom 6).
                r.getString(6),
                // Tanggal lahir diubah ke LocalDate, atau null jika kosong.
                birthDate == null ? null : birthDate.toLocalDate());
    }

    /**
     * Query dasar kasir: menggabungkan persons dan cashiers.
     * Kolom ke-8 (password_hash) hanya dibutuhkan oleh authenticate();
     * cashierFrom() hanya membaca kolom 1-7.
     */
    private static final String CASHIER_SQL =
        // Mengambil data profil dari persons beserta username dan password_hash dari cashiers.
        "SELECT p.id,p.full_name,p.phone,p.registered_at,k.username,p.gender,p.birth_date,k.password_hash " +
        // Menghubungkan persons dan cashiers berdasarkan person_id.
        "FROM persons p JOIN cashiers k ON k.person_id=p.id";

    /** Mengambil seluruh kasir, diurutkan berdasarkan ID. */
    public List<Cashier> getCashiers() throws SQLException {
        // Membuat daftar kosong untuk menampung kasir.
        List<Cashier> out = new ArrayList<>();
        // Membuka koneksi dan menjalankan query dasar kasir yang diurutkan berdasarkan ID.
        try (Connection c = PostgreSQLConnection.getConnection();
             // Menyiapkan query daftar kasir yang diurutkan berdasarkan ID.
             PreparedStatement ps = c.prepareStatement(CASHIER_SQL + " ORDER BY p.id");
             // Menjalankan query dan menyiapkan hasilnya untuk dibaca.
             ResultSet r = ps.executeQuery()) {
            // Membaca setiap baris dan mengubahnya menjadi objek Cashier.
            while (r.next()) {
                // Menambahkan kasir ke daftar.
                out.add(cashierFrom(r));
            }
        }
        // Mengembalikan daftar kasir.
        return out;
    }

    /**
     * Menambahkan kasir baru: validasi input, lalu simpan ke persons dan cashiers
     * dalam satu transaksi. Password di-hash dengan BCrypt sebelum disimpan.
     */
    public void addCashier(
            String name,
            String username,
            String password,
            String gender,
            LocalDate birthDate) throws SQLException {
        // Membersihkan nama dari spasi; null diganti string kosong.
        String cashierName = name == null ? "" : name.trim();
        // Membersihkan username dari spasi; null diganti string kosong.
        String cashierUsername = username == null ? "" : username.trim();
        // Memvalidasi profil kasir (nama, username, gender, tanggal lahir).
        validateCashierProfile(cashierName, cashierUsername, gender, birthDate);
        // Memastikan password diisi.
        if (password == null || password.isBlank()) {
            // Melempar error jika password kosong.
            throw new IllegalArgumentException("Password wajib diisi.");
        }
        // Memastikan panjang password minimal 6 karakter.
        if (password.length() < 6) {
            // Melempar error jika password terlalu pendek.
            throw new IllegalArgumentException("Password kasir minimal 6 karakter.");
        }

        // Membuka koneksi database.
        try (Connection c = PostgreSQLConnection.getConnection()) {
            // Mematikan auto-commit agar kedua INSERT berjalan dalam satu transaksi.
            c.setAutoCommit(false);
            // Mencoba menjalankan proses berikut; jika gagal, error ditangani di blok catch.
            try {
                // Variabel untuk menyimpan ID person yang baru dibuat.
                int personId;
                // INSERT persons menyimpan profil dan mengambil ID yang baru dibuat.
                try (PreparedStatement person = c.prepareStatement(
                        "INSERT INTO persons(full_name,registered_at,role,gender,birth_date) "
                                + "VALUES(?,CURRENT_DATE,'CASHIER',?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    // Mengisi nama kasir.
                    person.setString(1, cashierName);
                    // Mengisi gender.
                    person.setString(2, gender);
                    // Mengisi tanggal lahir sebagai tanggal SQL.
                    person.setDate(3, java.sql.Date.valueOf(birthDate));
                    // Menjalankan INSERT.
                    person.executeUpdate();
                    // Membaca ID yang dibuat database.
                    try (ResultSet keys = person.getGeneratedKeys()) {
                        // Melempar error jika ID tidak dikembalikan.
                        if (!keys.next()) throw new SQLException("ID kasir baru tidak berhasil dibuat.");
                        // Menyimpan ID person baru.
                        personId = keys.getInt(1);
                    }
                }
                // INSERT cashiers menautkan username dan hash password ke person_id.
                try (PreparedStatement cashier = c.prepareStatement(
                        "INSERT INTO cashiers(person_id,username,password_hash) "
                                + "VALUES(?,?,?)")) {
                    // Mengisi person_id sebagai penghubung.
                    cashier.setInt(1, personId);
                    // Mengisi username.
                    cashier.setString(2, cashierUsername);
                    // Mengisi hash BCrypt dari password (bukan password asli).
                    cashier.setString(3, hash(password));
                    // Menjalankan INSERT.
                    cashier.executeUpdate();
                }
                // Menyimpan kedua INSERT secara permanen.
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
     * Memperbarui profil kasir. Password hanya diganti jika kolom password diisi;
     * jika kosong, password lama tetap dipakai.
     */
    public void updateCashier(int personId, String name, String username, String password,
                              String gender, LocalDate birthDate) throws SQLException {
        // Membersihkan nama dari spasi; null diganti string kosong.
        String cashierName = name == null ? "" : name.trim();
        // Membersihkan username dari spasi; null diganti string kosong.
        String cashierUsername = username == null ? "" : username.trim();
        // Memvalidasi profil kasir.
        validateCashierProfile(cashierName, cashierUsername, gender, birthDate);
        // Memastikan kasir yang dipilih memiliki ID valid.
        if (personId <= 0) throw new IllegalArgumentException("Pilih kasir yang ingin diubah.");
        // Jika password diisi, panjangnya harus minimal 6 karakter.
        if (password != null && !password.isBlank() && password.length() < 6) {
            // Melempar error jika password terlalu pendek.
            throw new IllegalArgumentException("Password kasir minimal 6 karakter.");
        }

        // Membuka koneksi database.
        try (Connection c = PostgreSQLConnection.getConnection()) {
            // Mematikan auto-commit agar kedua UPDATE berjalan dalam satu transaksi.
            c.setAutoCommit(false);
            // Mencoba menjalankan proses berikut; jika gagal, error ditangani di blok catch.
            try {
                // UPDATE persons mengubah nama, gender, dan tanggal lahir profil kasir.
                try (PreparedStatement person = c.prepareStatement(
                        "UPDATE persons SET full_name=?,gender=?,birth_date=? " +
                                "WHERE id=? AND role='CASHIER'")) {
                    // Mengisi nama baru.
                    person.setString(1, cashierName);
                    // Mengisi gender baru.
                    person.setString(2, gender);
                    // Mengisi tanggal lahir baru.
                    person.setDate(3, java.sql.Date.valueOf(birthDate));
                    // Menentukan kasir yang diubah berdasarkan ID.
                    person.setInt(4, personId);
                    // Melempar error jika tidak ada baris yang diubah.
                    if (person.executeUpdate() != 1) throw new SQLException("Data kasir tidak ditemukan.");
                }

                // Memilih query UPDATE: tanpa password jika kosong, atau sekaligus mengganti hash password.
                String sql = password == null || password.isBlank()
                        ? "UPDATE cashiers SET username=? WHERE person_id=?"
                        : "UPDATE cashiers SET username=?,password_hash=? WHERE person_id=?";
                // Menyiapkan UPDATE untuk akun login kasir.
                try (PreparedStatement cashier = c.prepareStatement(sql)) {
                    // Mengisi username baru.
                    cashier.setString(1, cashierUsername);
                    // Jika password kosong, hanya username yang diubah.
                    if (password == null || password.isBlank()) {
                        // Mengisi person_id sebagai penentu baris.
                        cashier.setInt(2, personId);
                    } else {
                        // Mengisi hash BCrypt dari password baru.
                        cashier.setString(2, hash(password));
                        // Mengisi person_id sebagai penentu baris.
                        cashier.setInt(3, personId);
                    }
                    // Melempar error jika akun login tidak ditemukan.
                    if (cashier.executeUpdate() != 1) throw new SQLException("Data login kasir tidak ditemukan.");
                }
                // Menyimpan kedua UPDATE secara permanen.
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
     * Memvalidasi profil kasir: nama dan username wajib diisi, gender harus Male atau Female,
     * tanggal lahir wajib diisi dan tidak boleh di masa depan.
     */
    private static void validateCashierProfile(String name, String username, String gender, LocalDate birthDate) {
        // Nama dan username tidak boleh kosong.
        if (name.isEmpty() || username.isEmpty()) {
            // Melempar error jika nama atau username kosong.
            throw new IllegalArgumentException("Nama dan username wajib diisi.");
        }
        // Gender harus Male atau Female.
        if (!"Male".equals(gender) && !"Female".equals(gender)) {
            // Melempar error jika gender tidak valid.
            throw new IllegalArgumentException("Pilih gender kasir.");
        }
        // Tanggal lahir wajib diisi.
        if (birthDate == null) {
            // Melempar error jika tanggal lahir kosong.
            throw new IllegalArgumentException("Tanggal lahir wajib diisi.");
        }
        // Tanggal lahir tidak boleh setelah hari ini.
        if (birthDate.isAfter(LocalDate.now())) {
            // Melempar error jika tanggal lahir di masa depan.
            throw new IllegalArgumentException("Tanggal lahir tidak boleh di masa depan.");
        }
    }

    /**
     * Login kasir. Mengembalikan objek Cashier jika username dan password cocok, selain itu null.
     *
     * Karena BCrypt menghasilkan hash berbeda untuk password yang sama (salt acak),
     * pencarian tidak bisa dilakukan dengan WHERE password_hash = ?. Solusinya: ambil
     * baris berdasarkan username, lalu verifikasi password dengan BCrypt.checkpw().
     */
    public Cashier authenticate(String username, String password) throws SQLException {
        // Membuka koneksi dan mencari kasir berdasarkan username.
        try (Connection c = PostgreSQLConnection.getConnection();
         PreparedStatement ps = c.prepareStatement(
                 CASHIER_SQL + " WHERE k.username=?")) {
            // Mengisi username yang dicari.
            ps.setString(1, username);
            // Menjalankan query.
            try (ResultSet r = ps.executeQuery()) {
                // Jika username tidak ditemukan, login gagal.
                if (!r.next()) {
                    // Mengembalikan null sebagai tanda login gagal.
                    return null;
                }
                // Mengambil hash password yang tersimpan (kolom 8).
                String storedHash = r.getString(8);
                // checkpw mengambil salt dari storedHash, lalu meng-hash ulang password
                // kandidat dengan salt tersebut dan membandingkan hasilnya.
                if (!BCrypt.checkpw(password, storedHash)) {
                    // Mengembalikan null jika password tidak cocok.
                    return null;
                }
                // Password cocok: mengembalikan data kasir.
                return cashierFrom(r);
            }
        }
    }

    /**
     * Membuat dua akun kasir bawaan (Neta dan Gresia) jika belum ada.
     * Aman dipanggil berulang: akun yang sudah ada tidak dibuat ulang.
     * Jika hash password yang tersimpan belum berformat BCrypt, hash-nya diperbarui ke BCrypt.
     *
     * Catatan: password default tertulis di kode, sebaiknya diganti setelah aplikasi dijalankan.
     */
    public static void seedCashiers() throws SQLException {
    // Data akun bawaan: {nama, username, password}.
    String[][] data = {
            // Akun pertama: Neta dengan username neta.
            {"Neta", "neta", "neta123"},
            {"Gresia", "gresia", "gresia123"}
    };

    // Membuka koneksi database.
    try (Connection c = PostgreSQLConnection.getConnection()) {
        // Mematikan auto-commit agar semua akun diproses dalam satu transaksi.
        c.setAutoCommit(false);

        // Mencoba menjalankan proses berikut; jika gagal, error ditangani di blok catch.
        try {
            // Memproses setiap akun bawaan satu per satu.
            for (String[] k : data) {

                // ID person akun ini (null jika belum ada).
                Integer personId = null;
                // Hash password yang tersimpan (null jika belum ada).
                String storedHash = null;

                // Cek apakah username sudah terdaftar.
                try (PreparedStatement chk = c.prepareStatement(
                        "SELECT person_id, password_hash FROM cashiers WHERE username=?")) {

                    // Mengisi username yang dicek.
                    chk.setString(1, k[1]);

                    // Menjalankan query pengecekan.
                    try (ResultSet r = chk.executeQuery()) {
                        // Jika ditemukan, simpan person_id dan hash-nya.
                        if (r.next()) {
                            // Menyimpan person_id.
                            personId = r.getInt("person_id");
                            // Menyimpan hash password.
                            storedHash = r.getString("password_hash");
                        }
                    }
                }

                // Username sudah ada.
                if (personId != null) {

                    // Jika hash lama bukan format BCrypt ($2a$, $2b$, atau $2y$), perbarui ke BCrypt.
                    if (storedHash == null ||
                            !(storedHash.startsWith("$2a$")
                                    || storedHash.startsWith("$2b$")
                                    || storedHash.startsWith("$2y$"))) {

                        // Menyiapkan UPDATE untuk mengganti hash dengan BCrypt.
                        try (PreparedStatement upd = c.prepareStatement(
                                "UPDATE cashiers SET password_hash=? WHERE person_id=?")) {

                            // Mengisi hash BCrypt dari password default.
                            upd.setString(1, hash(k[2]));
                            // Menentukan akun berdasarkan person_id.
                            upd.setInt(2, personId);
                            // Menjalankan UPDATE.
                            upd.executeUpdate();
                        }
                    }

                    // Lanjut ke akun berikutnya; akun ini tidak perlu dibuat lagi.
                    continue;
                }

                // Username belum ada: buat person dan akun kasir baru.
                try (PreparedStatement p = c.prepareStatement(
                        "INSERT INTO persons(full_name,role) VALUES(?, 'CASHIER')",
                        Statement.RETURN_GENERATED_KEYS)) {

                    // Mengisi nama kasir.
                    p.setString(1, k[0]);
                    // Menjalankan INSERT persons.
                    p.executeUpdate();

                    // Membaca ID person yang baru dibuat.
                    try (ResultSet key = p.getGeneratedKeys()) {
                        // Pindah ke baris pertama hasil.
                        key.next();

                        // Menyiapkan INSERT untuk akun login kasir.
                        try (PreparedStatement d = c.prepareStatement(
                                "INSERT INTO cashiers(person_id,username,password_hash) VALUES(?,?,?)")) {

                            // Mengisi person_id dari baris persons yang baru dibuat.
                            d.setInt(1, key.getInt(1));
                            // Mengisi username.
                            d.setString(2, k[1]);
                            // Mengisi hash BCrypt dari password.
                            d.setString(3, hash(k[2]));
                            // Menjalankan INSERT cashiers.
                            d.executeUpdate();
                        }
                    }
                }
            }

            // Menyimpan semua perubahan secara permanen.
            c.commit();

        } catch (SQLException e) {
            // Membatalkan semua perubahan jika ada error.
            c.rollback();
            // Melempar kembali error ke pemanggil.
            throw e;
        }
    }
    }

    /**
     * Mencari customer berdasarkan nama (tanpa membedakan huruf besar/kecil).
     * Jika tidak ditemukan, customer baru dibuat otomatis tanpa profil lengkap
     * (misalnya customer walk-in dari halaman penjualan).
     */
    public Customer findOrCreateCustomer(String name) throws SQLException {
        // Query mencari customer dengan nama yang sama (tanpa memperhatikan huruf besar/kecil), ambil yang pertama.
        String q = "SELECT p.id,p.full_name,p.phone,p.registered_at,c.email "
                + "FROM persons p JOIN customers c ON c.person_id=p.id "
                + "WHERE LOWER(p.full_name)=LOWER(?) ORDER BY p.id LIMIT 1";
        // Membuka koneksi dan menjalankan pencarian.
        try (Connection c = PostgreSQLConnection.getConnection();
             // Menyiapkan query pencarian customer berdasarkan nama.
             PreparedStatement ps = c.prepareStatement(q)) {
            // Mengisi nama yang dicari.
            ps.setString(1, name);
            // Menjalankan query.
            try (ResultSet r = ps.executeQuery()) {
                // Jika customer ditemukan, kembalikan datanya.
                if (r.next()) {
                    // Membuat objek Customer dari hasil pencarian.
                    return new Customer(r.getInt(1), r.getString(2), r.getString(3),
                            r.getDate(4).toLocalDate(), r.getString(5));
                }
            }
        }

        // Customer baru dari halaman penjualan tidak wajib mengisi profil lengkap.
        try (Connection c = PostgreSQLConnection.getConnection()) {
            // Mematikan auto-commit agar kedua INSERT berjalan dalam satu transaksi.
            c.setAutoCommit(false);
            // Mencoba menjalankan proses berikut; jika gagal, error ditangani di blok catch.
            try {
                // Variabel untuk menyimpan ID person baru.
                int id;
                // INSERT persons untuk customer baru dengan role CUSTOMER.
                try (PreparedStatement person = c.prepareStatement(
                        "INSERT INTO persons(full_name,registered_at,role) VALUES(?,CURRENT_DATE,'CUSTOMER')",
                        Statement.RETURN_GENERATED_KEYS)) {
                    // Mengisi nama customer.
                    person.setString(1, name);
                    // Menjalankan INSERT.
                    person.executeUpdate();
                    // Membaca ID yang dibuat database.
                    try (ResultSet keys = person.getGeneratedKeys()) {
                        // Melempar error jika ID tidak dikembalikan.
                        if (!keys.next()) throw new SQLException("Customer tidak berhasil dibuat.");
                        // Menyimpan ID person baru.
                        id = keys.getInt(1);
                    }
                }
                // INSERT customers dengan email kosong dan langganan nonaktif.
                try (PreparedStatement detail = c.prepareStatement(
                        "INSERT INTO customers(person_id,email,subscribed) VALUES(?,NULL,FALSE)")) {
                    // Mengisi person_id sebagai penghubung.
                    detail.setInt(1, id);
                    // Menjalankan INSERT.
                    detail.executeUpdate();
                }
                // Menyimpan kedua INSERT secara permanen.
                c.commit();
                // Mengembalikan objek Customer baru; tanggal registrasi hari ini, data lain kosong.
                return new Customer(id, name, null, LocalDate.now(), null);
            } catch (SQLException | RuntimeException e) {
                // Membatalkan semua perubahan jika ada error.
                c.rollback();
                // Melempar kembali error ke pemanggil.
                throw e;
            }
        }
    }

}
