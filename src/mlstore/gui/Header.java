package mlstore.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/** Bar atas aplikasi: logo toko, menu navigasi di tengah, serta nama pengguna dan tombol logout. */
final class Header extends JPanel {
    private static final long serialVersionUID = 1L;

    /**
     * @param subjudul teks kecil di bawah nama toko
     * @param sapa     tulisan sapaan, mis. "Halo, Budi"
     * @param logout   aksi yang dijalankan saat tombol Logout ditekan
     * @param nav      panel tombol navigasi untuk bagian tengah
     */
    Header(String subjudul, String sapa, Runnable logout, JComponent nav) {
        super(new BorderLayout(20, 0));
        setBackground(Tema.NAVY);
        setBorder(new EmptyBorder(12, 24, 12, 24));

        JLabel logo = new JLabel("<html><b style='font-size:15pt'>ML Diamond Store</b><br>"
                + "<span style='color:#9AA3C7'>" + subjudul + "</span></html>",
                new Ikon("Diamond", 40, 1), SwingConstants.LEFT);
        logo.setForeground(Color.WHITE);
        logo.setIconTextGap(12);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        kanan.setOpaque(false);
        kanan.add(Tema.label(sapa, Tema.font(Font.PLAIN, 13), new Color(0xDDE2F5)));
        Tombol keluar = new Tombol("Logout", new Color(255, 255, 255, 140), Color.WHITE, true, true);
        keluar.addActionListener(e -> logout.run());
        kanan.add(keluar);

        add(logo, BorderLayout.WEST);
        add(nav, BorderLayout.CENTER);
        add(kanan, BorderLayout.EAST);
    }
}
