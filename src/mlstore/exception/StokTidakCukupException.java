package mlstore.exception;

/** Dilempar ketika jumlah yang diminta melebihi stok barang yang tersedia. */
public class StokTidakCukupException extends TokoException {
    private static final long serialVersionUID = 1L;

    /** @param pesan penjelasan kesalahan */
    public StokTidakCukupException(String pesan) {
        super(pesan);
    }

    /**
     * @param pesan penjelasan kesalahan
     * @param sebab exception asal
     */
    public StokTidakCukupException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
