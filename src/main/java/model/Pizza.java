package main.java.model;

/**
 * Class Pizza.
 * Kelas abstrak dasar untuk seluruh varian pizza. Menyimpan ID, ukuran,
 * dan harga dasar, serta menghitung diskon dan harga akhir.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public abstract class Pizza {
    // ID pizza (sama dengan kolom id di tabel pizzas).
    private int id;
    // Ukuran pizza, misalnya "Small", "Medium", atau "Large".
    private String size;
    // Harga dasar sebelum diskon.
    private double basePrice;

    /** Constructor parent; menyiapkan ID, ukuran, dan harga dasar. */
    protected Pizza(int id, String size, double basePrice) {
        // Menyimpan ID.
        this.id = id;
        // Menyimpan ukuran.
        this.size = size;
        // Menyimpan harga dasar.
        this.basePrice = basePrice;
    }

    /** Mengembalikan ID pizza. */
    public int getId() {
        // Mengembalikan nilai id.
        return id;
    }

    /** Mengubah ID pizza. */
    public void setId(int id) {
        // Menimpa nilai id dengan parameter.
        this.id = id;
    }

    /** Mengembalikan ukuran pizza. */
    public String getSize() {
        // Mengembalikan nilai size.
        return size;
    }

    /** Mengubah ukuran pizza. */
    public void setSize(String size) {
        // Menimpa nilai size dengan parameter.
        this.size = size;
    }

    /** Mengembalikan harga dasar pizza. */
    public double getBasePrice() {
        // Mengembalikan nilai basePrice.
        return basePrice;
    }

    /** Mengubah harga dasar pizza. */
    public void setBasePrice(double basePrice) {
        // Menimpa nilai basePrice dengan parameter.
        this.basePrice = basePrice;
    }

    /** Nama jenis pizza; wajib diimplementasikan oleh setiap subtype. */
    public abstract String getName();

    /** Deskripsi topping; wajib diimplementasikan oleh setiap subtype. */
    public abstract String getTopping();

    /** Diskon 45% khusus untuk ukuran Medium; ukuran lain tidak mendapat diskon. */
    public double getDiscountRate() {
        // Mengembalikan 0.45 jika ukuran Medium (tanpa membedakan huruf besar/kecil), selain itu 0.
        return "Medium".equalsIgnoreCase(size) ? 0.45 : 0.0;
    }

    /** Harga akhir setelah diskon. */
    public double getFinalPrice() {
        // Harga dasar dikali (1 - tingkat diskon).
        return basePrice * (1 - getDiscountRate());
    }

    /** Representasi teks, misalnya "CheeseMania - Medium - Rp..."; dipakai di ComboBox. */
    @Override
    public String toString() {
        // Menggabungkan nama, ukuran, dan harga akhir yang diformat dengan pemisah ribuan.
        return getName() + " - " + size + " - Rp" + String.format("%,.0f", getFinalPrice());
    }
}
