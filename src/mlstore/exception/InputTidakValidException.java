package mlstore.exception;

/** Dilempar ketika input pengguna (angka, ID game, teks form) tidak memenuhi aturan. */
public class InputTidakValidException extends TokoException {
    private static final long serialVersionUID = 1L;

    /** @param pesan penjelasan kesalahan */
    public InputTidakValidException(String pesan) {
        super(pesan);
    }

    /**
     * @param pesan penjelasan kesalahan
     * @param sebab exception asal
     */
    public InputTidakValidException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
