package mlstore.payment;

/** Pembayaran di tempat / di gerai (mis. Alfamart). Biaya admin tetap Rp2.500. */
public class COD extends Pembayaran {

    /** Membuat pembayaran COD baru. */
    public COD() {
        super("COD");
    }

    @Override
    public String getNama() {
        return "COD / Bayar di Gerai";
    }

    @Override
    public long hitungBiaya(long subtotal) {
        return 2500;
    }

    @Override
    public String getPetunjuk() {
        return "Bayar tunai di gerai/kurir lalu tunjukkan nomor transaksi.";
    }
}
