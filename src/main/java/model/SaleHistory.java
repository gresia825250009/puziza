package main.java.model;

// Import LocalDateTime dari java.time (library standar Java) untuk tanggal dan jam transaksi.
import java.time.LocalDateTime;

/**
 * Class SaleHistory.
 * Ringkasan satu transaksi untuk ditampilkan pada tabel riwayat penjualan.
 * Bersifat read-only: nilainya diisi sekali lewat constructor.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class SaleHistory {
    // Kode transaksi, misalnya "PZ-1A2B3C4D".
    private final String saleCode;
    // Waktu transaksi dibuat.
    private final LocalDateTime createdAt;
    // Total jumlah unit pizza dalam transaksi.
    private final int quantity;
    // Nama customer ("Walk-in" jika tidak tercatat).
    private final String customerName;
    // Nama kasir yang melayani ("-" jika tidak tercatat).
    private final String cashierName;

    /** Mengisi seluruh nilai ringkasan yang ditampilkan pada tabel. */
    public SaleHistory(String saleCode, LocalDateTime createdAt, int quantity,
            String customerName, String cashierName) {
        // Menyimpan kode transaksi.
        this.saleCode = saleCode;
        // Menyimpan waktu transaksi.
        this.createdAt = createdAt;
        // Menyimpan jumlah unit.
        this.quantity = quantity;
        // Menyimpan nama customer.
        this.customerName = customerName;
        // Menyimpan nama kasir.
        this.cashierName = cashierName;
    }

    /** Mengembalikan kode transaksi. */
    public String getSaleCode() {
        // Mengembalikan nilai saleCode.
        return saleCode;
    }

    /** Mengembalikan waktu transaksi. */
    public LocalDateTime getCreatedAt() {
        // Mengembalikan nilai createdAt.
        return createdAt;
    }

    /** Mengembalikan jumlah unit dalam transaksi. */
    public int getQuantity() {
        // Mengembalikan nilai quantity.
        return quantity;
    }

    /** Mengembalikan nama customer. */
    public String getCustomerName() {
        // Mengembalikan nilai customerName.
        return customerName;
    }

    /** Mengembalikan nama kasir. */
    public String getCashierName() {
        // Mengembalikan nilai cashierName.
        return cashierName;
    }
}
