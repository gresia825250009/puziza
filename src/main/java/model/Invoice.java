package main.java.model;

/**
 * Interface Invoice.
 * Kontrak untuk membuat teks invoice (struk) dari sebuah transaksi.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public interface Invoice {
    // Method wajib diimplementasikan oleh kelas yang menjadi transaksi; mengembalikan teks struk.
    String generateInvoice();
}
