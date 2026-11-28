package main.java.model;

// Import LocalDate dari java.time (library standar Java) untuk tanggal lahir dan registrasi.
import java.time.LocalDate;

/**
 * Class Customer.
 * Model profil customer (pembeli), termasuk email, gender, tanggal lahir,
 * dan status berlangganan (subscribed).
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class Customer extends Person {
    // Alamat email customer; boleh kosong.
    private String email;
    // Jenis kelamin: "Male" atau "Female".
    private String gender;
    // Tanggal lahir customer.
    private LocalDate birthDate;
    // Status berlangganan (true jika customer berlangganan).
    private boolean subscribed;

    /** Constructor lengkap untuk customer dengan seluruh profil. */
    public Customer(int id, String name, String phone, LocalDate registeredAt,
            String email, String gender, LocalDate birthDate, boolean subscribed) {
        // Meneruskan ID, nama, nomor HP, dan tanggal registrasi ke constructor Person.
        super(id, name, phone, registeredAt);
        // Menyimpan email.
        this.email = email;
        // Menyimpan gender.
        this.gender = gender;
        // Menyimpan tanggal lahir.
        this.birthDate = birthDate;
        // Menyimpan status langganan.
        this.subscribed = subscribed;
    }

    /** Constructor ringkas (tanpa gender, tanggal lahir, dan langganan); dipakai saat customer walk-in. */
    public Customer(int id, String name, String phone, LocalDate registeredAt, String email) {
        // Memanggil constructor lengkap dengan gender dan tanggal lahir kosong, serta langganan false.
        this(id, name, phone, registeredAt, email, null, null, false);
    }

    /** Mengembalikan email customer. */
    public String getEmail() {
        // Mengembalikan nilai email.
        return email;
    }

    /** Mengubah email customer. */
    public void setEmail(String email) {
        // Menimpa nilai email dengan parameter.
        this.email = email;
    }

    /** Mengembalikan gender customer. */
    public String getGender() {
        // Mengembalikan nilai gender.
        return gender;
    }

    /** Mengubah gender customer. */
    public void setGender(String gender) {
        // Menimpa nilai gender dengan parameter.
        this.gender = gender;
    }

    /** Mengembalikan tanggal lahir customer. */
    public LocalDate getBirthDate() {
        // Mengembalikan nilai birthDate.
        return birthDate;
    }

    /** Mengubah tanggal lahir customer. */
    public void setBirthDate(LocalDate birthDate) {
        // Menimpa nilai birthDate dengan parameter.
        this.birthDate = birthDate;
    }

    /** Mengecek apakah customer berlangganan. */
    public boolean isSubscribed() {
        // Mengembalikan status langganan.
        return subscribed;
    }

    /** Mengubah status langganan customer. */
    public void setSubscribed(boolean subscribed) {
        // Menimpa status langganan dengan parameter.
        this.subscribed = subscribed;
    }

    /**
     * Validasi customer: nama wajib diisi, nomor HP 8-15 digit,
     * gender dan tanggal lahir wajib ada.
     */
    @Override
    public boolean validate() {
        // Mengembalikan true hanya jika semua syarat terpenuhi: nama tidak kosong,
        // nomor HP berupa 8-15 digit angka, gender tidak kosong, dan tanggal lahir terisi.
        return getName() != null && !getName().isBlank()
                && getPhone() != null && getPhone().matches("\\d{8,15}")
                && gender != null && !gender.isBlank()
                && birthDate != null;
    }

    /** Label role customer; ditampilkan sebagai "Buyer". */
    @Override
    public String getrole() {
        // Mengembalikan label role untuk customer.
        return "Buyer";
    }
}
