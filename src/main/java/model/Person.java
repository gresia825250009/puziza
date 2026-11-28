package main.java.model;

// Import LocalDate dari java.time (library standar Java) untuk tanggal registrasi tanpa jam.
import java.time.LocalDate;

/**
 * Class Person.
 * Kelas abstrak dasar untuk data umum customer dan kasir
 * (ID, nama, nomor HP, dan tanggal registrasi).
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public abstract class Person {
    // ID unik person (sama dengan kolom id di tabel persons).
    private int id;
    // Nama lengkap person.
    private String name;
    // Nomor telepon person.
    private String phone;
    // Tanggal person didaftarkan.
    private LocalDate registeredAt;

    /** Constructor parent; hanya dapat dipanggil oleh turunan Person. */
    protected Person(int id, String name, String phone, LocalDate registeredAt) {
        // Menyimpan ID ke atribut id.
        this.id = id;
        // Menyimpan nama ke atribut name.
        this.name = name;
        // Menyimpan nomor HP ke atribut phone.
        this.phone = phone;
        // Menyimpan tanggal registrasi ke atribut registeredAt.
        this.registeredAt = registeredAt;
    }

    /** Mengembalikan ID person. */
    public int getId() {
        // Mengembalikan nilai id.
        return id;
    }

    /** Mengubah ID person. */
    public void setId(int id) {
        // Menimpa nilai id dengan parameter.
        this.id = id;
    }

    /** Mengembalikan nama person. */
    public String getName() {
        // Mengembalikan nilai name.
        return name;
    }

    /** Mengubah nama person. */
    public void setName(String name) {
        // Menimpa nilai name dengan parameter.
        this.name = name;
    }

    /** Mengembalikan nomor HP person. */
    public String getPhone() {
        // Mengembalikan nilai phone.
        return phone;
    }

    /** Mengubah nomor HP person. */
    public void setPhone(String phone) {
        // Menimpa nilai phone dengan parameter.
        this.phone = phone;
    }

    /** Mengembalikan tanggal registrasi person. */
    public LocalDate getRegisteredAt() {
        // Mengembalikan nilai registeredAt.
        return registeredAt;
    }

    /** Mengubah tanggal registrasi person. */
    public void setRegisteredAt(LocalDate registeredAt) {
        // Menimpa nilai registeredAt dengan parameter.
        this.registeredAt = registeredAt;
    }

    /** Validasi data person; wajib diimplementasikan oleh setiap turunan. */
    public abstract boolean validate();

    /** Label jenis person (misalnya "Buyer" atau "Cashier"); wajib diimplementasikan oleh turunan. */
    public abstract String getrole();

    /** Representasi ringkas person dalam bentuk teks, misalnya "Budi (Buyer)". */
    @Override
    public String toString() {
        // Menggabungkan nama dan role menjadi satu teks, contoh "Budi (Buyer)".
        return name + " (" + getrole() + ")";
    }
}
