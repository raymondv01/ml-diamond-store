package mlstore.exception;

/** Dilempar ketika username/password salah atau kosong saat login. */
public class LoginGagalException extends TokoException {
    private static final long serialVersionUID = 1L;

    /** @param pesan penjelasan kesalahan */
    public LoginGagalException(String pesan) {
        super(pesan);
    }

    /**
     * @param pesan penjelasan kesalahan
     * @param sebab exception asal
     */
    public LoginGagalException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
