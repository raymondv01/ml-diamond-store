package mlstore.payment;

import java.util.UUID;

/**
 * Kelas abstrak metode pembayaran. Setiap subkelas ({@link QRIS}, {@link Bank}, {@link COD})
 * menentukan sendiri nama, biaya admin, dan petunjuk bayar (polymorphism).
 */
public abstract class Pembayaran {
    private final String id;

    /** @param prefiks awalan kode pembayaran, contoh "QRIS" */
    protected Pembayaran(String prefiks) {
        this.id = prefiks + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /** @return kode unik pembayaran */
    public String getId() {
        return id;
    }

    /** @return nama metode untuk ditampilkan */
    public abstract String getNama();

    /**
     * @param subtotal jumlah harga barang
     * @return biaya admin metode ini (rupiah)
     */
    public abstract long hitungBiaya(long subtotal);

    /** @return petunjuk singkat cara membayar */
    public abstract String getPetunjuk();

    @Override
    public String toString() {
        return getNama();
    }
}
