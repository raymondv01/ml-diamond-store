package mlstore.driver;

import javax.swing.JFrame;
import mlstore.Main;
import mlstore.model.Akun;

/**
 * Kelas abstrak pengendali alur aplikasi untuk satu akun yang sedang login.
 * Subkelas menentukan akun dan tampilan GUI-nya; urutan kerja
 * ({@link #jalankan()}) diatur di sini (template method).
 */
public abstract class Driver {
    private final Main main;
    private JFrame frame;

    /** @param main objek utama aplikasi, dipakai untuk logout */
    protected Driver(Main main) {
        this.main = main;
    }

    /** @return akun yang sedang dikendalikan driver ini */
    public abstract Akun getAkun();

    /** @return jendela GUI yang sesuai dengan peran akun */
    protected abstract JFrame buatFrame();

    /** Membuat dan menampilkan jendela utama untuk akun ini. */
    public final void jalankan() {
        frame = buatFrame();
        frame.setVisible(true);
    }

    /** Menutup jendela saat ini dan kembali ke halaman login. */
    public void logout() {
        main.logout(); // tampilkan login dulu agar selalu ada jendela aktif
        if (frame != null) {
            frame.dispose();
        }
    }
}
