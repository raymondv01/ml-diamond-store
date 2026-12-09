package mlstore.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.JTextComponent;

/** Pusat gaya tampilan: palet warna, font, tabel, field, dialog, dan layout halaman bersama. */
final class Tema {
    static final Color NAVY = new Color(0x0B1026);
    static final Color NAVY2 = new Color(0x1A2150);
    static final Color UNGU = new Color(0x6C3BD6);
    static final Color BIRU = new Color(0x2D7FF9);
    static final Color EMAS = new Color(0xFFC145);
    static final Color LATAR = new Color(0xF3F5FB);
    static final Color TEKS = new Color(0x1B1F3B);
    static final Color REDUP = new Color(0x6B7280);
    static final Color GARIS = new Color(0xE2E6F0);
    static final Color MERAH = new Color(0xE5484D);
    static final Color HIJAU = new Color(0x22A06B);
    static final Color ORANYE = new Color(0xF08A24);

    private static final String KELUARGA = pilihKeluarga();

    private Tema() {
    }

    private static String pilihKeluarga() {
        Set<String> ada = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Segoe UI", "SF Pro Text", "Helvetica Neue", "Inter", "Roboto"}) {
            if (ada.contains(f)) {
                return f;
            }
        }
        return Font.SANS_SERIF;
    }

    /** Membuat font aplikasi dengan gaya dan ukuran tertentu. */
    static Font font(int gaya, int ukuran) {
        return new Font(KELUARGA, gaya, ukuran);
    }

    /** Menyamakan font dan warna dasar komponen Swing standar (dialog, tooltip, dll). */
    static void pasangTampilan() {
        FontUIResource f = new FontUIResource(font(Font.PLAIN, 13));
        for (String k : new String[]{"Label.font", "Button.font", "TextField.font", "PasswordField.font",
            "ComboBox.font", "Table.font", "TableHeader.font", "OptionPane.messageFont",
            "OptionPane.buttonFont", "Spinner.font", "ToolTip.font"}) {
            UIManager.put(k, f);
        }
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
    }

    /** Mencampur dua warna; {@code f} = porsi warna {@code b} (0 sampai 1). */
    static Color campur(Color a, Color b, double f) {
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * f),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * f),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * f));
    }

    /** Membuat label dengan font dan warna tertentu. */
    static JLabel label(String teks, Font font, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(font);
        l.setForeground(warna);
        return l;
    }

    /** Memberi field teks tampilan modern: sudut membulat dan padding. */
    static void gayaField(JTextComponent f) {
        f.setFont(font(Font.PLAIN, 14));
        f.setForeground(TEKS);
        f.setBackground(Color.WHITE);
        f.setCaretColor(UNGU);
        f.setBorder(new CompoundBorder(new LineBorder(new Color(0xD0D5E4), 1, true), new EmptyBorder(8, 12, 8, 12)));
    }

    /** Membuat field pencarian bergaya dengan teks petunjuk abu-abu saat masih kosong. */
    static javax.swing.JTextField fieldCari(String petunjuk, int kolom) {
        javax.swing.JTextField f = new javax.swing.JTextField(kolom) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(new Color(0x9AA1B5));
                    g2.setFont(font(Font.PLAIN, 14));
                    java.awt.FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(petunjuk, getInsets().left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                    g2.dispose();
                }
            }
        };
        gayaField(f);
        return f;
    }

    /** Membuat label kecil berbentuk pil berwarna. */
    static Kartu pil(String teks, Color latar, Color huruf) {
        Kartu k = new Kartu(new FlowLayout(FlowLayout.CENTER, 0, 0), latar, 14);
        k.setBorder(new EmptyBorder(3, 10, 3, 10));
        k.add(label(teks, font(Font.BOLD, 11), huruf));
        return k;
    }

    /** Membuat ikon titik berwarna (untuk bullet dan penanda). */
    static Icon titik(Color warna) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(warna);
                g2.fillOval(x, y, 9, 9);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 9;
            }

            @Override
            public int getIconHeight() {
                return 9;
            }
        };
    }

    /** Mengatur gaya tombol navigasi: aktif (emas) atau tidak aktif (garis putih). */
    static void gayaNav(Tombol t, boolean aktif) {
        if (aktif) {
            t.atur(EMAS, NAVY, false);
        } else {
            t.atur(new Color(255, 255, 255, 90), Color.WHITE, true);
        }
    }

    // ---------- tabel ----------

    /** Membuat model tabel yang tidak dapat diedit langsung. */
    static DefaultTableModel model(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
    }

    /** Membuat tabel bergaya: baris selang-seling, header gelap, tanpa garis grid. */
    static JTable tabel(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setRowHeight(36);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        t.setBackground(Color.WHITE);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(100, 38));
        t.getTableHeader().setDefaultRenderer(new RendererHeader());
        t.setDefaultRenderer(Object.class, new RendererSel());
        t.getColumnModel().getColumn(0).setPreferredWidth(110);
        t.getColumnModel().getColumn(0).setMaxWidth(140);
        return t;
    }

    /** Menandai kolom (indeks 0 dst) yang rata kanan, mis. harga dan total. */
    static void rataKanan(JTable t, int... kolom) {
        t.putClientProperty("kanan", kolom);
        t.getTableHeader().repaint();
    }

    /** Menandai kolom status agar diberi warna sesuai nilainya. */
    static void kolomStatus(JTable t, int kolom) {
        t.putClientProperty("status", kolom);
    }

    private static boolean kanan(JTable t, int kolom) {
        Object o = t.getClientProperty("kanan");
        if (o instanceof int[]) {
            for (int k : (int[]) o) {
                if (k == kolom) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Color warnaStatus(String s) {
        switch (s) {
            case "Menunggu":
                return ORANYE;
            case "Diterima":
                return HIJAU;
            case "Ditolak":
                return MERAH;
            default:
                return TEKS;
        }
    }

    /** Renderer sel tabel: warna selang-seling dan status berwarna. */
    private static final class RendererSel extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean fokus,
                                                       int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, false, false, r, c);
            l.setBorder(new EmptyBorder(0, 12, 0, 12));
            l.setFont(font(Font.PLAIN, 13));
            l.setForeground(TEKS);
            l.setBackground(sel ? new Color(0xFFF0C9) : (r % 2 == 0 ? Color.WHITE : new Color(0xF7F8FC)));
            l.setHorizontalAlignment(kanan(t, c) ? RIGHT : LEFT);
            Object st = t.getClientProperty("status");
            if (st instanceof Integer && (Integer) st == c) {
                l.setFont(font(Font.BOLD, 13));
                l.setForeground(warnaStatus(String.valueOf(v)));
            }
            return l;
        }
    }

    /** Renderer header tabel: latar gelap, teks putih tebal. */
    private static final class RendererHeader extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean fokus,
                                                       int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, false, false, r, c);
            l.setOpaque(true);
            l.setBackground(NAVY2);
            l.setForeground(Color.WHITE);
            l.setFont(font(Font.BOLD, 12));
            l.setBorder(new EmptyBorder(0, 12, 0, 12));
            l.setHorizontalAlignment(kanan(t, c) ? RIGHT : LEFT);
            return l;
        }
    }

    // ---------- scroll & halaman ----------

    /** Membungkus komponen dalam scroll pane bergaya dengan scrollbar tipis. */
    static JScrollPane gulir(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(new LineBorder(GARIS));
        sp.getViewport().setBackground(Color.WHITE);
        ramping(sp);
        return sp;
    }

    /** Mengganti scrollbar bawaan dengan scrollbar tipis tanpa tombol panah. */
    static void ramping(JScrollPane sp) {
        sp.getVerticalScrollBar().setUI(new ScrollTipis());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(11, 0));
        sp.getVerticalScrollBar().setUnitIncrement(20);
        sp.getHorizontalScrollBar().setUI(new ScrollTipis());
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 11));
    }

    /** Scrollbar tipis dengan thumb membulat. */
    private static final class ScrollTipis extends BasicScrollBarUI {
        @Override
        protected JButton createDecreaseButton(int orientation) {
            return kosong();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return kosong();
        }

        private static JButton kosong() {
            JButton b = new JButton();
            Dimension d = new Dimension(0, 0);
            b.setPreferredSize(d);
            b.setMinimumSize(d);
            b.setMaximumSize(d);
            return b;
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isDragging ? new Color(0x9AA3BD) : new Color(0xC3C9DA));
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(LATAR);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
    }

    /**
     * Menyusun halaman standar: judul, subjudul, area atas opsional, isi, dan tombol di bawah kanan.
     */
    static JPanel halaman(String judul, String sub, JComponent atas, JComponent tengah, JComponent... tombol) {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setBackground(LATAR);
        p.setBorder(new EmptyBorder(20, 24, 20, 24));
        JPanel kepala = new JPanel();
        kepala.setLayout(new BoxLayout(kepala, BoxLayout.Y_AXIS));
        kepala.setOpaque(false);
        JLabel j = label(judul, font(Font.BOLD, 22), TEKS);
        JLabel s = label(sub, font(Font.PLAIN, 13), REDUP);
        j.setAlignmentX(0f);
        s.setAlignmentX(0f);
        kepala.add(j);
        kepala.add(Box.createVerticalStrut(2));
        kepala.add(s);
        if (atas != null) {
            kepala.add(Box.createVerticalStrut(12));
            atas.setAlignmentX(0f);
            kepala.add(atas);
        }
        p.add(kepala, BorderLayout.NORTH);
        p.add(tengah, BorderLayout.CENTER);
        if (tombol.length > 0) {
            JPanel b = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            b.setOpaque(false);
            for (JComponent t : tombol) {
                b.add(t);
            }
            p.add(b, BorderLayout.SOUTH);
        }
        return p;
    }

    // ---------- dialog ----------

    /** Mengembalikan baris terpilih; jika belum ada, menampilkan pesan dan mengembalikan -1. */
    static int pilihBaris(JTable t, Component induk) {
        int r = t.getSelectedRow();
        if (r < 0) {
            info(induk, "Pilih satu baris pada tabel terlebih dahulu.");
        }
        return r;
    }

    /** Menampilkan dialog kesalahan. */
    static void error(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Terjadi kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    /** Menampilkan dialog informasi. */
    static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Menampilkan teks monospasi (invoice/detail transaksi) pada dialog. */
    static void tampilTeks(Component induk, String judul, String teks) {
        JTextArea area = new JTextArea(teks);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(540, 380));
        JOptionPane.showMessageDialog(induk, sp, judul, JOptionPane.PLAIN_MESSAGE);
    }
}
