package mlstore.model;

/** Akun admin: mengelola barang dan menerima transaksi pelanggan. */
public class Admin extends Akun {

    /**
     * @param id       ID unik admin
     * @param username username login
     * @param password kata sandi
     * @param nama     nama lengkap
     */
    public Admin(String id, String username, String password, String nama) {
        super(id, username, password, nama);
    }

    @Override
    public String getPeran() {
        return "Admin";
    }
}
