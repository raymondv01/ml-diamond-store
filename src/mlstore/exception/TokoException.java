package mlstore.exception;

/**
 * Induk dari seluruh exception kustom pada aplikasi toko diamond.
 * Dengan satu induk, lapisan GUI cukup menangkap {@code TokoException}
 * untuk menampilkan pesan kesalahan yang ramah ke pengguna.
 */
public class TokoException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * @param pesan penjelasan kesalahan yang akan ditampilkan ke pengguna
     */
    public TokoException(String pesan) {
        super(pesan);
    }

    /**
     * @param pesan penjelasan kesalahan
     * @param sebab exception asal yang menyebabkan kesalahan ini
     */
    public TokoException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
