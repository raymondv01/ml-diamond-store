package mlstore.gui;

import java.awt.Dimension;
import javax.swing.JFrame;
import mlstore.driver.CustomerDriver;

/** Jendela pelanggan: toko (katalog + keranjang), status pesanan, dan riwayat belanja. */
public class CustomerFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    /**
     * @param driver pengendali logika untuk pelanggan yang login
     */
    public CustomerFrame(CustomerDriver driver) {
        super("ML Diamond Store - Pelanggan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(new CustomerPanel(driver));
        setSize(1240, 780);
        setMinimumSize(new Dimension(1060, 660));
        setLocationRelativeTo(null);
    }
}
