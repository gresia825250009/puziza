package main.java.model;

// Import LocalDate dari java.time (library standar Java) untuk tanggal lahir.
import java.time.LocalDate;

/**
 * Class Cashier.
 * Model data kasir beserta akun login-nya (username dan password).
 * Password di level model masih berupa teks biasa; saat disimpan ke
 * database, password di-hash menggunakan BCrypt oleh PersonDAO.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class Cashier extends Person {
    // Nama akun untuk login kasir.
    private String username;
    // Password kasir dalam teks biasa (bukan hash).
    private String password;
    // Jenis kelamin kasir: "Male" atau "Female".
    private String gender;
    // Tanggal lahir kasir.
    private LocalDate birthDate;

    /** Constructor lengkap untuk kasir: profil, akun login, gender, dan tanggal lahir. */
    public Cashier(int id, String name, String phone, LocalDate registeredAt, String username, String password, String gender, LocalDate birthDate) {
        // Meneruskan ID, nama, nomor HP, dan tanggal registrasi ke constructor Person.
        super(id, name, phone, registeredAt);
        // Menyimpan username.
        this.username = username;
        // Menyimpan password.
        this.password = password;
        // Menyimpan gender.
        this.gender = gender;
        // Menyimpan tanggal lahir.
        this.birthDate = birthDate;
    }

    /** Mengembalikan username kasir. */
    public String getUsername() {
        // Mengembalikan nilai username.
        return username;
    }

    /** Mengubah username kasir. */
    public void setUsername(String username) {
        // Menimpa nilai username dengan parameter.
        this.username = username;
    }

    /** Mengembalikan password kasir. */
    public String getPassword() {
        // Mengembalikan nilai password.
        return password;
    }

    /** Mengubah password kasir. */
    public void setPassword(String password) {
        // Menimpa nilai password dengan parameter.
        this.password = password;
    }

    /** Mengembalikan gender kasir. */
    public String getGender() {
        // Mengembalikan nilai gender.
        return gender;
    }

    /** Mengubah gender kasir. */
    public void setGender(String gender) {
        // Menimpa nilai gender dengan parameter.
        this.gender = gender;
    }

    /** Mengembalikan tanggal lahir kasir. */
    public LocalDate getBirthDate() {
        // Mengembalikan nilai birthDate.
        return birthDate;
    }

    /** Mengubah tanggal lahir kasir. */
    public void setBirthDate(LocalDate birthDate) {
        // Menimpa nilai birthDate dengan parameter.
        this.birthDate = birthDate;
    }

    /** Validasi kasir: nama dan username wajib diisi, password minimal 6 karakter. */
    @Override
    public boolean validate() {
        // Mengembalikan true hanya jika nama dan username tidak kosong, serta password minimal 6 karakter.
        return getName() != null
                && !getName().isBlank()
                && username != null
                && !username.isBlank()
                && password != null
                && password.length() >= 6;
    }

    /** Label role kasir; ditampilkan sebagai "Cashier". */
    @Override
    public String getrole() {
        // Mengembalikan label role untuk kasir.
        return "Cashier";
    }

}
