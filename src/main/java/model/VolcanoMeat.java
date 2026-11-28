package main.java.model;

/**
 * Class VolcanoMeat.
 * Varian pizza VolcanoMeat dengan topping daging sapi, sosis, dan saus pedas.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class VolcanoMeat extends Pizza {

    /** Meneruskan ID, ukuran, dan harga dasar ke kelas induk Pizza. */
    public VolcanoMeat(int id, String size, double price) {
        // Memanggil constructor Pizza dengan ID, ukuran, dan harga.
        super(id, size, price);
    }

    /** Nama pizza ini; dipakai untuk tampilan dan pemetaan ke database. */
    @Override
    public String getName() {
        // Mengembalikan nama pizza.
        return "VolcanoMeat";
    }

    /** Deskripsi topping VolcanoMeat. */
    @Override
    public String getTopping() {
        // Mengembalikan deskripsi topping.
        return "Beef, sausage, spicy sauce";
    }
}
