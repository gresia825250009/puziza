package main.java.controller;

// Import Cashier dari model sebagai tipe data kasir yang sedang login.
import main.java.model.Cashier;

/**
 * Class Session.
 * Menyimpan kasir yang sedang login agar bisa diakses dari halaman mana pun
 * (misalnya sebagai pilihan awal kasir di halaman order).
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
final class Session {

    // Kasir yang sedang login; null berarti belum ada sesi kasir.
    static Cashier currentCashier;

    /** Constructor privat; Session hanya menyimpan data statis. */
    private Session() {
    }
}
