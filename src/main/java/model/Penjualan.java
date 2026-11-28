package main.java.model;

// Import LocalDateTime dari java.time (library standar Java) untuk waktu transaksi.
import java.time.LocalDateTime;
// Import NumberFormat dari java.text (library standar Java) untuk memformat angka sebagai mata uang.
import java.text.NumberFormat;
// Import Locale dari java.util (library standar Java) untuk menentukan bahasa/negara format angka.
import java.util.Locale;
// Import LinkedHashMap dari java.util (library standar Java) untuk Map yang menjaga urutan penambahan.
import java.util.LinkedHashMap;
// Import Map dari java.util (library standar Java) sebagai tipe untuk daftar item pesanan.
import java.util.Map;

/**
 * Class Penjualan.
 * Model transaksi penjualan: menyimpan kode transaksi, waktu, customer, kasir,
 * dan daftar item pizza beserta jumlahnya. Juga menghitung subtotal, pajak,
 * dan total, serta membuat teks invoice.
 *
 * Relasi: satu transaksi memiliki satu customer, satu kasir, dan banyak item pizza.
 *
 * @author Gresia Valerina Widi
 * @author Garneta Auril Triasis
 */
public class Penjualan implements Invoice {
    // ID transaksi dari database (sama dengan kolom id di tabel sales).
    private int id;
    // Kode unik transaksi, misalnya "PZ-1A2B3C4D".
    private String saleCode;
    // Waktu transaksi dibuat.
    private LocalDateTime createdAt;
    // Customer yang bertransaksi; null jika walk-in.
    private Customer customer;
    // Kasir yang melayani transaksi.
    private Cashier cashier;

    /**
     * Item pesanan: pizza sebagai kunci dan jumlah unit sebagai nilai.
     * LinkedHashMap menjaga urutan pizza sesuai urutan ditambahkan.
     */
    private final Map<Pizza, Integer> items = new LinkedHashMap<>();

    /** Constructor; menetapkan informasi utama transaksi. */
    public Penjualan(int id, String saleCode, LocalDateTime createdAt, Customer customer, Cashier cashier) {
        // Menyimpan ID transaksi.
        this.id = id;
        // Menyimpan kode transaksi.
        this.saleCode = saleCode;
        // Menyimpan waktu transaksi.
        this.createdAt = createdAt;
        // Menyimpan customer.
        this.customer = customer;
        // Menyimpan kasir.
        this.cashier = cashier;
    }

    /** Mengembalikan ID transaksi. */
    public int getId() {
        // Mengembalikan nilai id.
        return id;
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

    /** Mengembalikan customer transaksi. */
    public Customer getCustomer() {
        // Mengembalikan nilai customer.
        return customer;
    }

    /** Mengembalikan kasir transaksi. */
    public Cashier getCashier() {
        // Mengembalikan nilai cashier.
        return cashier;
    }

    /** Mengatur kode transaksi; dipakai saat keranjang disimpan sebagai transaksi. */
    public void setSaleCode(String saleCode) {
        // Menimpa nilai saleCode dengan parameter.
        this.saleCode = saleCode;
    }

    /** Mengatur waktu transaksi. */
    public void setCreatedAt(LocalDateTime createdAt) {
        // Menimpa nilai createdAt dengan parameter.
        this.createdAt = createdAt;
    }

    /** Mengatur customer transaksi. */
    public void setCustomer(Customer customer) {
        // Menimpa nilai customer dengan parameter.
        this.customer = customer;
    }

    /** Mengatur kasir transaksi. */
    public void setCashier(Cashier cashier) {
        // Menimpa nilai cashier dengan parameter.
        this.cashier = cashier;
    }

    /** Mengembalikan seluruh item pesanan (pizza dan jumlahnya). */
    public Map<Pizza, Integer> getItems() {
        // Mengembalikan Map item apa adanya.
        return items;
    }

    /** Mengecek apakah keranjang/transaksi belum berisi item. */
    public boolean isEmpty() {
        // Mengembalikan true jika Map item kosong.
        return items.isEmpty();
    }

    /** Jumlah unit untuk satu jenis pizza; 0 jika pizza tidak ada di keranjang. */
    public int getQuantity(Pizza pizza) {
        // Mengambil jumlah pizza tersebut, atau 0 jika tidak ditemukan.
        return items.getOrDefault(pizza, 0);
    }

    /** Total seluruh unit (semua jenis pizza) dalam transaksi. */
    public int getTotalQuantity() {
        // Mengambil semua jumlah, mengubahnya ke int, lalu menjumlahkannya.
        return items.values().stream().mapToInt(Integer::intValue).sum();
    }

    /** Subtotal satu baris: harga akhir (setelah diskon) dikali jumlah unit. */
    public double getLineSubtotal(Pizza pizza) {
        // Harga akhir pizza dikali jumlah unit pizza tersebut.
        return pizza.getFinalPrice() * getQuantity(pizza);
    }

    /**
     * Menambahkan pizza ke transaksi. Hanya jumlah positif yang diterima.
     * Pizza yang sama digabung dalam satu baris.
     */
    public void addPizza(Pizza pizza, int jumlah) {
        // Hanya diproses jika pizza tidak null dan jumlah lebih dari 0.
        if (pizza != null && jumlah > 0) {
            // Menambahkan jumlah ke pizza yang sudah ada, atau membuat baris baru jika belum ada.
            items.merge(pizza, jumlah, Integer::sum);
        }
    }

    /** Menghapus satu jenis pizza dari transaksi. */
    public void removePizza(Pizza pizza) {
        // Menghapus pizza tersebut dari Map item.
        items.remove(pizza);
    }

    /** Mengosongkan seluruh item. */
    public void clearItems() {
        // Menghapus semua item dari Map.
        items.clear();
    }

    // ===== Perhitungan total =====

    /** Subtotal seluruh transaksi (jumlah subtotal semua baris). */
    public double getSubtotal() {
        // Mengambil semua pizza, menghitung subtotal tiap baris, lalu menjumlahkannya.
        return items.keySet().stream().mapToDouble(this::getLineSubtotal).sum();
    }

    /** Pajak 10% dari subtotal. */
    public double getTax() {
        // Subtotal dikali 0.10 (10%).
        return getSubtotal() * 0.10;
    }

    /** Total yang harus dibayar: subtotal ditambah pajak. */
    public double getTotal() {
        // Subtotal ditambah pajak.
        return getSubtotal() + getTax();
    }

    /**
     * Menyusun teks struk: header, data transaksi, rincian item,
     * lalu subtotal, pajak, dan total. Nilai uang diformat dengan locale id-ID.
     */
    @Override
    public String generateInvoice() {
        // Membuat formatter mata uang Indonesia (id-ID) untuk menampilkan angka dalam Rupiah.
        NumberFormat rp = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        // Membuat StringBuilder dan menambahkan judul serta garis pemisah.
        StringBuilder b = new StringBuilder("PUZIZA PIZZA\n================================\n");
        // Menambahkan kode transaksi dan tanggal.
        b.append("Order: ").append(saleCode).append("\nDate: ").append(createdAt).append("\n");
        // Menambahkan nama customer, atau "Walk-in" jika customer kosong.
        b.append("Customer: ")
                .append(customer == null ? "Walk-in" : customer.getName())
                .append("\n");
        // Menambahkan nama kasir, atau "-" jika kasir kosong.
        b.append("Kasir: ")
                .append(cashier == null ? "-" : cashier.getName())
                .append("\n");

        // Menelusuri setiap item untuk ditulis sebagai satu baris rincian.
        for (Map.Entry<Pizza, Integer> e : items.entrySet()) {
            // Menulis "jumlah x pizza = subtotal" untuk setiap baris.
            b.append(e.getValue())
                    .append(" x ")
                    .append(e.getKey())
                    .append(" = ")
                    .append(rp.format(getLineSubtotal(e.getKey())))
                    .append("\n");
        }

        // Menulis garis pemisah, subtotal, pajak, total, dan ucapan terima kasih.
        b.append("--------------------------------\nSubtotal: ").append(rp.format(getSubtotal()));
        // Menambahkan baris pajak 10%.
        b.append("\nTax 10%: ").append(rp.format(getTax()));
        // Menambahkan total yang harus dibayar dan ucapan penutup.
        b.append("\nTOTAL: ").append(rp.format(getTotal())).append("\nTerima kasih!");
        // Mengubah StringBuilder menjadi String dan mengembalikannya.
        return b.toString();
    }

}
