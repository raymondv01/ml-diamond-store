package mlstore.gui;

import java.awt.Dimension;
import javax.swing.JFrame;
import mlstore.driver.AdminDriver;

/** Jendela admin: ringkasan toko, kelola barang, serta lihat dan terima transaksi. */
public class AdminFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    /**
     * @param driver pengendali logika untuk admin yang login
     */
    public AdminFrame(AdminDriver driver) {
        super("ML Diamond Store - Admin");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(new AdminPanel(driver));
        setSize(1180, 760);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);
    }
}
