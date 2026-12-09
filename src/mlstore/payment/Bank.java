package mlstore.payment;

/** Pembayaran transfer Virtual Account bank. Biaya admin tetap Rp1.500. */
public class Bank extends Pembayaran {
    private final String namaBank;

    /** @param namaBank nama bank, contoh "BCA" */
    public Bank(String namaBank) {
        super("VA");
        this.namaBank = namaBank;
    }

    /** @return nama bank yang dipilih */
    public String getNamaBank() {
        return namaBank;
    }

    @Override
    public String getNama() {
        return "Transfer Bank " + namaBank;
    }

    @Override
    public long hitungBiaya(long subtotal) {
        return 1500;
    }

    @Override
    public String getPetunjuk() {
        return "Transfer ke Virtual Account " + namaBank + " sesuai total tagihan.";
    }
}
