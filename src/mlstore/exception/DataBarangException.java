package mlstore.exception;

/** Dilempar ketika data barang bermasalah: file rusak, ID ganda, atau barang tidak ditemukan. */
public class DataBarangException extends TokoException {
    private static final long serialVersionUID = 1L;

    /** @param pesan penjelasan kesalahan */
    public DataBarangException(String pesan) {
        super(pesan);
    }

    /**
     * @param pesan penjelasan kesalahan
     * @param sebab exception asal
     */
    public DataBarangException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
