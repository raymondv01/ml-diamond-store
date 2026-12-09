package mlstore.gui;

import java.awt.Dimension;
import javax.swing.JFrame;
import mlstore.Main;

/** Jendela login: pengguna wajib masuk lebih dulu sebagai Admin atau Pelanggan. */
public class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    /**
     * @param main objek utama yang memproses login
     */
    public LoginFrame(Main main) {
        super("ML Diamond Store - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        LoginPanel panel = new LoginPanel(main, this::dispose);
        setContentPane(panel);
        getRootPane().setDefaultButton(panel.getTombolMasuk());
        setMinimumSize(new Dimension(760, 500));
        pack();
        setLocationRelativeTo(null);
    }

    /** Menyiapkan font dan warna dasar komponen Swing; dipanggil sekali saat aplikasi mulai. */
    public static void siapkanTampilan() {
        Tema.pasangTampilan();
    }
}
