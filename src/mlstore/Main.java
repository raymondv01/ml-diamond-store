package mlstore;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import mlstore.data.BarangRepository;
import mlstore.data.FileBarangRepository;
import mlstore.driver.AdminDriver;
import mlstore.driver.CustomerDriver;
import mlstore.driver.Driver;
import mlstore.exception.DataBarangException;
import mlstore.exception.LoginGagalException;
import mlstore.gui.LoginFrame;
import mlstore.model.Admin;
import mlstore.model.Akun;
import mlstore.model.Customer;
import mlstore.model.ListBarang;
import mlstore.model.Transaksi;

/**
 * Titik masuk aplikasi ML Diamond Store. Menyimpan akun yang login ({@code akun}),
 * driver yang sesuai perannya ({@code driverAkun}), serta data bersama (barang dan transaksi).
 */
public class Main {
    private Akun akun;
    private Driver driverAkun;

    private final List<Akun> daftarAkun = new ArrayList<>();
    private final BarangRepository repo;
    private final ListBarang listBarang;
    private final ArrayList<Transaksi> daftarTransaksi = new ArrayList<>();

    /**
     * @param pathBarang lokasi file data barang (default {@code file.txt})
     * @throws DataBarangException jika file data tidak dapat dibaca
     */
    public Main(String pathBarang) throws DataBarangException {
        this.repo = new FileBarangRepository(Paths.get(pathBarang));
        this.listBarang = new ListBarang(repo.muat());
        daftarAkun.add(new Admin("ADM001", "admin", "admin123", "Admin Toko"));
        daftarAkun.add(new Customer("CUS001", "user", "user123", "Pelanggan Satu"));
        daftarAkun.add(new Customer("CUS002", "budi", "budi123", "Budi Santoso"));
    }

    /**
     * Memeriksa kredensial. Jika benar, memilih driver sesuai jenis akun lalu menjalankannya.
     *
     * @param username nama pengguna
     * @param password kata sandi
     * @throws LoginGagalException jika kosong atau tidak cocok
     */
    public void login(String username, String password) throws LoginGagalException {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new LoginGagalException("Username dan password wajib diisi");
        }
        for (Akun a : daftarAkun) {
            if (a.getUsername().equalsIgnoreCase(username.trim()) && a.cekPassword(password)) {
                akun = a;
                if (a instanceof Admin) {
                    driverAkun = new AdminDriver(this, (Admin) a, listBarang, daftarTransaksi, repo);
                } else {
                    driverAkun = new CustomerDriver(this, (Customer) a, listBarang, daftarTransaksi);
                }
                driverAkun.jalankan();
                return;
            }
        }
        throw new LoginGagalException("Username atau password salah");
    }

    /** Mengakhiri sesi dan menampilkan kembali halaman login. */
    public void logout() {
        akun = null;
        driverAkun = null;
        new LoginFrame(this).setVisible(true);
    }

    /** @return akun yang sedang login, atau {@code null} */
    public Akun getAkun() {
        return akun;
    }

    /** @return driver yang sedang aktif sesuai peran akun, atau {@code null} */
    public Driver getDriverAkun() {
        return driverAkun;
    }

    /**
     * Menjalankan aplikasi.
     *
     * @param args opsional: lokasi file data barang
     */
    public static void main(String[] args) {
        String path = args.length > 0 ? args[0] : "file.txt";
        System.setProperty("swing.boldMetal", "false");
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // gunakan tampilan bawaan jika gagal
            }
            LoginFrame.siapkanTampilan();
            try {
                new LoginFrame(new Main(path)).setVisible(true);
            } catch (DataBarangException e) {
                JOptionPane.showMessageDialog(null, "Gagal memuat data barang:\n" + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
