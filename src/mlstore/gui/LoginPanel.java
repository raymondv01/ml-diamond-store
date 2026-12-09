package mlstore.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import mlstore.Main;
import mlstore.exception.LoginGagalException;

/** Isi halaman login: sisi kiri berisi branding toko, sisi kanan berisi form masuk. */
final class LoginPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JTextField username = new JTextField(18);
    private final JPasswordField password = new JPasswordField(18);
    private final Tombol masuk = new Tombol("Masuk", Tema.UNGU);

    /**
     * @param main        objek utama yang memvalidasi login
     * @param setelahMasuk dijalankan setelah login berhasil (menutup jendela login)
     */
    LoginPanel(Main main, Runnable setelahMasuk) {
        super(new GridLayout(1, 2));
        setPreferredSize(new Dimension(880, 540));
        add(buatBranding());
        add(buatForm());

        Runnable proses = () -> {
            try {
                main.login(username.getText(), new String(password.getPassword()));
                setelahMasuk.run();
            } catch (LoginGagalException ex) {
                Tema.error(this, ex.getMessage());
                password.setText("");
            }
        };
        masuk.addActionListener(e -> proses.run());
        password.addActionListener(e -> proses.run());
    }

    /** @return tombol Masuk (dipasang sebagai default button pada jendela) */
    Tombol getTombolMasuk() {
        return masuk;
    }

    private JPanel buatBranding() {
        Kartu p = new Kartu(new GridBagLayout(), Tema.NAVY, 0).gradasi(Tema.UNGU);
        p.setBorder(new EmptyBorder(30, 44, 30, 44));
        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setOpaque(false);

        JLabel logo = new JLabel(new Ikon("Diamond", 120, 3));
        JLabel judul = Tema.label("ML Diamond Store", Tema.font(Font.BOLD, 30), Color.WHITE);
        JLabel tagline = Tema.label("<html>Top up Diamond Mobile Legends<br>cepat, aman, dan murah.</html>",
                Tema.font(Font.PLAIN, 15), new Color(0xD9DDF5));
        isi.add(rata(logo));
        isi.add(Box.createVerticalStrut(14));
        isi.add(rata(judul));
        isi.add(Box.createVerticalStrut(6));
        isi.add(rata(tagline));
        isi.add(Box.createVerticalStrut(26));
        for (String f : new String[]{"Proses cepat setelah dikonfirmasi admin",
            "Cukup User ID dan Zone ID, tanpa password game",
            "Bayar dengan QRIS, Transfer Bank, atau COD"}) {
            JLabel l = Tema.label(f, Tema.font(Font.PLAIN, 13), Color.WHITE);
            l.setIcon(Tema.titik(Tema.EMAS));
            l.setIconTextGap(10);
            isi.add(rata(l));
            isi.add(Box.createVerticalStrut(8));
        }
        p.add(isi);
        return p;
    }

    private JPanel buatForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(30, 50, 30, 50));
        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setOpaque(false);

        Tema.gayaField(username);
        Tema.gayaField(password);
        masuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        isi.add(rata(Tema.label("Selamat datang", Tema.font(Font.BOLD, 26), Tema.TEKS)));
        isi.add(Box.createVerticalStrut(4));
        isi.add(rata(Tema.label("Masuk untuk mulai top up diamond", Tema.font(Font.PLAIN, 13), Tema.REDUP)));
        isi.add(Box.createVerticalStrut(24));
        isi.add(rata(Tema.label("Username", Tema.font(Font.BOLD, 12), Tema.TEKS)));
        isi.add(Box.createVerticalStrut(5));
        isi.add(rata(username));
        isi.add(Box.createVerticalStrut(14));
        isi.add(rata(Tema.label("Password", Tema.font(Font.BOLD, 12), Tema.TEKS)));
        isi.add(Box.createVerticalStrut(5));
        isi.add(rata(password));
        isi.add(Box.createVerticalStrut(20));
        isi.add(rata(masuk));
        isi.add(Box.createVerticalStrut(26));
        isi.add(rata(Tema.label("Akun demo (klik untuk mengisi otomatis)", Tema.font(Font.PLAIN, 12), Tema.REDUP)));
        isi.add(Box.createVerticalStrut(8));

        JPanel demo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        demo.setOpaque(false);
        demo.add(tombolDemo("Admin", "admin", "admin123"));
        demo.add(Box.createHorizontalStrut(8));
        demo.add(tombolDemo("Pelanggan", "user", "user123"));
        isi.add(rata(demo));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        p.add(isi, c);
        return p;
    }

    private Tombol tombolDemo(String teks, String user, String pass) {
        Tombol t = new Tombol(teks, Tema.UNGU, Tema.UNGU, true, true);
        t.addActionListener(e -> {
            username.setText(user);
            password.setText(pass);
            password.requestFocusInWindow();
        });
        return t;
    }

    private static JComponent rata(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (c instanceof JLabel) {
            ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
        }
        return c;
    }
}
