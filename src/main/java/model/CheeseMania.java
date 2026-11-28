package main.java.model;

/**
 * Class CheeseMania.
 * Varian pizza CheeseMania dengan topping mozzarella dan keju.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class CheeseMania extends Pizza {

    /** Meneruskan ID, ukuran, dan harga dasar ke kelas induk Pizza. */
    public CheeseMania(int id, String size, double price) {
        // Memanggil constructor Pizza dengan ID, ukuran, dan harga.
        super(id, size, price);
    }

    /** Nama pizza ini; dipakai untuk tampilan dan pemetaan ke database. */
    @Override
    public String getName() {
        // Mengembalikan nama pizza.
        return "CheeseMania";
    }

    /** Deskripsi topping CheeseMania. */
    @Override
    public String getTopping() {
        // Mengembalikan deskripsi topping.
        return "Mozzarella and cheese";
    }
}
