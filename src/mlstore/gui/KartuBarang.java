package mlstore.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import mlstore.model.Barang;
import mlstore.util.Format;

/** Kartu produk pada katalog: ikon, nama, bonus, harga, stok, dan tombol tambah ke keranjang. */
final class KartuBarang extends Kartu {
    private static final long serialVersionUID = 1L;
    private static final Pattern BONUS = Pattern.compile("(\\d+)\\s*\\+\\s*(\\d+)\\s*Bonus");

    /**
     * @param b      barang yang ditampilkan
     * @param tambah aksi yang dijalankan saat tombol tambah ditekan
     */
    KartuBarang(Barang b, Consumer<Barang> tambah) {
        super(new BorderLayout(0, 8), Color.WHITE, 18);
        bergaris(Tema.GARIS);
        setBorder(new EmptyBorder(14, 14, 14, 14));
        setPreferredSize(new Dimension(200, 312));

        JLabel ikon = new JLabel(new Ikon(b.getKategori(), 70, Ikon.tingkat(b.getHarga())), SwingConstants.CENTER);
        ikon.setBorder(new EmptyBorder(2, 0, 2, 0));

        JPanel tengah = new JPanel();
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        tengah.setOpaque(false);

        Matcher m = BONUS.matcher(b.getDeskripsi());
        int bonus = m.find() ? Integer.parseInt(m.group(2)) : 0;
        Kartu pil = bonus > 0 ? Tema.pil("+" + bonus + " BONUS", new Color(0xFFF0C9), new Color(0x9A6200))
                : Tema.pil(b.getKategori().toUpperCase(), new Color(0xECEFF8), Tema.REDUP);
        JLabel nama = Tema.label(b.getNama(), Tema.font(Font.BOLD, 15), Tema.TEKS);
        TeksTengah detail = new TeksTengah(b.getDeskripsi(), Tema.font(Font.PLAIN, 11), Tema.REDUP, 190, 48);
        JLabel harga = Tema.label(Format.rupiah(b.getHarga()), Tema.font(Font.BOLD, 17), Tema.UNGU);
        detail.setToolTipText(b.getDeskripsi());
        for (JComponent c : new JComponent[]{pil, nama, detail, harga}) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        pil.setMaximumSize(pil.getPreferredSize());
        tengah.add(pil);
        tengah.add(Box.createVerticalStrut(8));
        tengah.add(nama);
        tengah.add(Box.createVerticalStrut(2));
        tengah.add(detail);
        tengah.add(Box.createVerticalGlue());
        tengah.add(Box.createVerticalStrut(6));
        tengah.add(harga);

        JPanel bawah = new JPanel(new BorderLayout(0, 4));
        bawah.setOpaque(false);
        Tombol tombol = b.getStok() > 0 ? new Tombol("+ Keranjang", Tema.UNGU) : new Tombol("Stok habis", Tema.REDUP);
        tombol.setEnabled(b.getStok() > 0);
        tombol.addActionListener(e -> tambah.accept(b));
        JLabel stok = Tema.label("Stok " + b.getStok(), Tema.font(Font.PLAIN, 11), Tema.REDUP);
        stok.setHorizontalAlignment(SwingConstants.CENTER);
        bawah.add(tombol, BorderLayout.CENTER);
        bawah.add(stok, BorderLayout.SOUTH);

        add(ikon, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        pasangHover(this);
    }

    /** Memasang efek hover pada kartu dan seluruh anak komponennya tanpa berkedip. */
    private void pasangHover(Container c) {
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setGaris(Tema.EMAS);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                java.awt.Point p = SwingUtilities.convertPoint((Component) e.getSource(), e.getPoint(),
                        KartuBarang.this);
                if (!new Rectangle(getSize()).contains(p)) {
                    setGaris(Tema.GARIS);
                }
            }
        };
        c.addMouseListener(ma);
        for (Component k : c.getComponents()) {
            if (k instanceof Container) {
                pasangHover((Container) k);
            }
        }
    }
}
