package mlstore.exception;

/** Dilempar ketika pengguna melakukan checkout padahal keranjang masih kosong. */
public class KeranjangKosongException extends TokoException {
    private static final long serialVersionUID = 1L;

    /** @param pesan penjelasan kesalahan */
    public KeranjangKosongException(String pesan) {
        super(pesan);
    }

    /**
     * @param pesan penjelasan kesalahan
     * @param sebab exception asal
     */
    public KeranjangKosongException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
