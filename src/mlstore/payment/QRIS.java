package mlstore.payment;

/** Pembayaran QRIS (GoPay, DANA, OVO, ShopeePay, dll). Biaya admin 0,7% dari subtotal. */
public class QRIS extends Pembayaran {

    /** Membuat pembayaran QRIS baru. */
    public QRIS() {
        super("QRIS");
    }

    @Override
    public String getNama() {
        return "QRIS";
    }

    @Override
    public long hitungBiaya(long subtotal) {
        return (subtotal * 7 + 999) / 1000; // 0,7% dibulatkan ke atas
    }

    @Override
    public String getPetunjuk() {
        return "Scan kode QRIS memakai e-wallet atau mobile banking.";
    }
}
