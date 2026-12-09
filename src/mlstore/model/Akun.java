package mlstore.model;

/**
 * Kelas abstrak induk semua akun pengguna sistem (abstraction + inheritance).
 * Atribut dibuat {@code private} dan hanya dapat diakses lewat method (encapsulation).
 */
public abstract class Akun {
    private final String id;
    private final String username;
    private String password;
    private String nama;

    /**
     * @param id       ID unik akun
     * @param username nama pengguna untuk login
     * @param password kata sandi
     * @param nama     nama lengkap yang ditampilkan
     */
    protected Akun(String id, String username, String password, String nama) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.nama = nama;
    }

    /** @return ID unik akun */
    public String getId() {
        return id;
    }

    /** @return username akun */
    public String getUsername() {
        return username;
    }

    /** @return nama lengkap akun */
    public String getNama() {
        return nama;
    }

    /** @param nama nama lengkap baru */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /** @param passwordBaru kata sandi baru */
    public void setPassword(String passwordBaru) {
        this.password = passwordBaru;
    }

    /**
     * Memeriksa kata sandi tanpa membuka nilai password ke luar kelas.
     *
     * @param input kata sandi yang dimasukkan pengguna
     * @return {@code true} jika cocok
     */
    public boolean cekPassword(String input) {
        return password.equals(input);
    }

    /**
     * Peran akun; di-override oleh subkelas (polymorphism).
     *
     * @return nama peran, misalnya "Admin" atau "Pelanggan"
     */
    public abstract String getPeran();

    @Override
    public String toString() {
        return nama + " (" + getPeran() + ")";
    }
}
