package mlstore.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableModel;
import mlstore.driver.CustomerDriver;
import mlstore.exception.TokoException;
import mlstore.model.Barang;
import mlstore.model.Invoice;
import mlstore.model.Keranjang;
import mlstore.model.ListBarang;
import mlstore.model.Transaksi;
import mlstore.payment.Pembayaran;
import mlstore.util.Format;

/** Isi jendela pelanggan: halaman Toko (katalog kartu + keranjang samping), Pesanan, dan Riwayat. */
final class CustomerPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int KOLOM = 3;
    private static final String TOKO = "toko";
    private static final String PESANAN = "pesanan";
    private static final String RIWAYAT = "riwayat";
    private static final String[] URUTAN = {"Diamond", "Pass", "Bundle", "First Recharge"};

    private final CustomerDriver driver;
    private final CardLayout susunan = new CardLayout();
    private final JPanel halaman = new JPanel(susunan);
    private final Tombol navToko = new Tombol("Toko", Tema.EMAS);
    private final Tombol navPesanan = new Tombol("Pesanan Saya", Tema.EMAS);
    private final Tombol navRiwayat = new Tombol("Riwayat Belanja", Tema.EMAS);

    private final JTextField cari = Tema.fieldCari("Cari paket, mis. 296", 18);
    private final Map<String, Tombol> chip = new LinkedHashMap<>();
    private String kategoriAktif = ListBarang.SEMUA;
    private final JPanel daftarBarang = new JPanel();

    private final PanelGulir isiKeranjang = new PanelGulir(null);
    private final JLabel jumlahItem = Tema.label("0 item", Tema.font(Font.BOLD, 12), Tema.UNGU);
    private final JLabel totalLabel = Tema.label("Rp0", Tema.font(Font.BOLD, 20), Tema.TEKS);
    private final Tombol tombolCheckout = new Tombol("Checkout", Tema.EMAS, Tema.NAVY, false, false);

    private final DefaultTableModel mPesanan = Tema.model("No. Transaksi", "Waktu", "Metode", "Total", "Status");
    private final JTable tPesanan = Tema.tabel(mPesanan);
    private List<Transaksi> pesananTampil = new ArrayList<>();

    private final DefaultTableModel mRiwayat = Tema.model("No. Invoice", "Waktu", "Metode", "Total");
    private final JTable tRiwayat = Tema.tabel(mRiwayat);
    private List<Invoice> riwayatTampil = new ArrayList<>();

    /**
     * @param driver pengendali logika untuk pelanggan yang login
     */
    CustomerPanel(CustomerDriver driver) {
        super(new BorderLayout());
        this.driver = driver;
        setBackground(Tema.LATAR);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        nav.setOpaque(false);
        nav.add(navToko);
        nav.add(navPesanan);
        nav.add(navRiwayat);
        navToko.addActionListener(e -> tampilkan(TOKO));
        navPesanan.addActionListener(e -> tampilkan(PESANAN));
        navRiwayat.addActionListener(e -> tampilkan(RIWAYAT));
        add(new Header("Top Up Mobile Legends", "Halo, " + driver.getAkun().getNama(), driver::logout, nav),
                BorderLayout.NORTH);

        halaman.add(buatToko(), TOKO);
        halaman.add(buatPesanan(), PESANAN);
        halaman.add(buatRiwayat(), RIWAYAT);
        add(halaman, BorderLayout.CENTER);
        tampilkan(TOKO);
    }

    /** Menampilkan halaman tertentu, memperbarui gaya menu, dan memuat ulang data. */
    void tampilkan(String nama) {
        susunan.show(halaman, nama);
        Tema.gayaNav(navToko, TOKO.equals(nama));
        Tema.gayaNav(navPesanan, PESANAN.equals(nama));
        Tema.gayaNav(navRiwayat, RIWAYAT.equals(nama));
        muatSemua();
    }

    // ---------- halaman Toko ----------

    private JPanel buatToko() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Tema.LATAR);

        JPanel konten = new JPanel();
        konten.setLayout(new BoxLayout(konten, BoxLayout.Y_AXIS));
        konten.setOpaque(false);
        konten.setBorder(new EmptyBorder(20, 24, 24, 24));
        JComponent banner = buatBanner();
        JComponent filter = buatFilter();
        daftarBarang.setLayout(new BoxLayout(daftarBarang, BoxLayout.Y_AXIS));
        daftarBarang.setOpaque(false);
        daftarBarang.setAlignmentX(Component.LEFT_ALIGNMENT);
        konten.add(banner);
        konten.add(Box.createVerticalStrut(18));
        konten.add(filter);
        konten.add(Box.createVerticalStrut(16));
        konten.add(daftarBarang);

        PanelGulir bungkus = new PanelGulir(new BorderLayout());
        bungkus.setBackground(Tema.LATAR);
        bungkus.add(konten, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(bungkus);
        sp.setBorder(null);
        sp.getViewport().setBackground(Tema.LATAR);
        Tema.ramping(sp);

        p.add(sp, BorderLayout.CENTER);
        p.add(buatSidebar(), BorderLayout.EAST);
        return p;
    }

    private JComponent buatBanner() {
        Kartu b = new Kartu(new BorderLayout(), Tema.UNGU, 26).gradasi(Tema.BIRU);
        b.setBorder(new EmptyBorder(18, 30, 18, 30));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setPreferredSize(new Dimension(100, 150));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        JLabel teks = new JLabel("<html><span style='font-size:22pt;color:white'><b>Top Up Diamond</b></span><br>"
                + "<span style='font-size:12pt;color:#FFC145'><b>Mobile Legends: Bang Bang</b></span><br><br>"
                + "<span style='color:#E6E9FF'>Pilih paket, isi User ID &amp; Zone ID,<br>"
                + "bayar dengan QRIS, Bank, atau COD.</span></html>");
        b.add(teks, BorderLayout.WEST);
        b.add(new JLabel(new Ikon("Diamond", 112, 3)), BorderLayout.EAST);
        return b;
    }

    private JComponent buatFilter() {
        JPanel f = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        f.setOpaque(false);
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        cari.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                muatKatalog();
            }
        });
        f.add(cari);
        f.add(Box.createHorizontalStrut(14));
        List<String> semua = new ArrayList<>();
        semua.add(ListBarang.SEMUA);
        semua.addAll(urutKategori(driver.getBarang().daftarKategori()));
        for (String k : semua) {
            Tombol t = new Tombol(k, Tema.UNGU, Tema.UNGU, true, true);
            t.addActionListener(e -> {
                kategoriAktif = k;
                gayaChip();
                muatKatalog();
            });
            chip.put(k, t);
            f.add(t);
            f.add(Box.createHorizontalStrut(8));
        }
        gayaChip();
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, f.getPreferredSize().height));
        return f;
    }

    private void gayaChip() {
        for (Map.Entry<String, Tombol> e : chip.entrySet()) {
            if (e.getKey().equals(kategoriAktif)) {
                e.getValue().atur(Tema.UNGU, Color.WHITE, false);
            } else {
                e.getValue().atur(Tema.UNGU, Tema.UNGU, true);
            }
        }
    }

    private static List<String> urutKategori(List<String> kategori) {
        List<String> hasil = new ArrayList<>();
        for (String k : URUTAN) {
            if (kategori.contains(k)) {
                hasil.add(k);
            }
        }
        for (String k : kategori) {
            if (!hasil.contains(k)) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    private JPanel buatSidebar() {
        JPanel s = new JPanel(new BorderLayout(0, 12));
        s.setBackground(Color.WHITE);
        s.setPreferredSize(new Dimension(350, 100));
        s.setBorder(new CompoundBorder(new MatteBorder(0, 1, 0, 0, Tema.GARIS), new EmptyBorder(18, 18, 18, 18)));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(Tema.label("Keranjang", Tema.font(Font.BOLD, 20), Tema.TEKS), BorderLayout.WEST);
        atas.add(jumlahItem, BorderLayout.EAST);

        isiKeranjang.setLayout(new BoxLayout(isiKeranjang, BoxLayout.Y_AXIS));
        isiKeranjang.setBackground(Color.WHITE);
        JScrollPane sp = new JScrollPane(isiKeranjang);
        sp.setBorder(null);
        sp.getViewport().setBackground(Color.WHITE);
        Tema.ramping(sp);

        JPanel bawah = new JPanel();
        bawah.setLayout(new BoxLayout(bawah, BoxLayout.Y_AXIS));
        bawah.setOpaque(false);
        JPanel baris = new JPanel(new BorderLayout());
        baris.setOpaque(false);
        baris.add(Tema.label("Total", Tema.font(Font.PLAIN, 14), Tema.REDUP), BorderLayout.WEST);
        baris.add(totalLabel, BorderLayout.EAST);
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombolCheckout.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombolCheckout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        tombolCheckout.addActionListener(e -> checkout());
        Tombol kosong = new Tombol("Kosongkan keranjang", Tema.REDUP, Tema.REDUP, true, true);
        kosong.setAlignmentX(Component.LEFT_ALIGNMENT);
        kosong.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        kosong.addActionListener(e -> {
            driver.getKeranjang().kosongkan();
            muatKeranjang();
        });
        bawah.add(baris);
        bawah.add(Box.createVerticalStrut(12));
        bawah.add(tombolCheckout);
        bawah.add(Box.createVerticalStrut(8));
        bawah.add(kosong);

        s.add(atas, BorderLayout.NORTH);
        s.add(sp, BorderLayout.CENTER);
        s.add(bawah, BorderLayout.SOUTH);
        return s;
    }

    private JPanel barisKeranjang(Barang b, int n) {
        JPanel r = new JPanel(new BorderLayout(10, 0));
        r.setOpaque(false);
        r.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, Tema.GARIS), new EmptyBorder(10, 0, 10, 0)));
        r.add(new JLabel(new Ikon(b.getKategori(), 42, Ikon.tingkat(b.getHarga()))), BorderLayout.WEST);

        JPanel tengah = new JPanel();
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        tengah.setOpaque(false);
        JLabel nama = Tema.label(b.getNama(), Tema.font(Font.BOLD, 13), Tema.TEKS);
        JLabel harga = Tema.label(Format.rupiah(b.getHarga()), Tema.font(Font.PLAIN, 12), Tema.REDUP);
        nama.setAlignmentX(Component.LEFT_ALIGNMENT);
        harga.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel qty = new JPanel(new BorderLayout());
        qty.setOpaque(false);
        qty.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        ctrl.setOpaque(false);
        Tombol kurang = new Tombol("-", Tema.NAVY2, Tema.NAVY2, true, true);
        Tombol tambah = new Tombol("+", Tema.NAVY2, Tema.NAVY2, true, true);
        kurang.addActionListener(e -> {
            driver.kurangiDariKeranjang(b.getId());
            muatKeranjang();
        });
        tambah.addActionListener(e -> tambahKeKeranjang(b));
        JLabel jml = Tema.label(String.valueOf(n), Tema.font(Font.BOLD, 13), Tema.TEKS);
        jml.setHorizontalAlignment(SwingConstants.CENTER);
        jml.setPreferredSize(new Dimension(22, 20));
        ctrl.add(kurang);
        ctrl.add(jml);
        ctrl.add(tambah);
        qty.add(ctrl, BorderLayout.WEST);
        qty.add(Tema.label(Format.rupiah(b.getHarga() * n), Tema.font(Font.BOLD, 13), Tema.UNGU), BorderLayout.EAST);

        tengah.add(nama);
        tengah.add(harga);
        tengah.add(Box.createVerticalStrut(6));
        tengah.add(qty);
        r.add(tengah, BorderLayout.CENTER);

        Tombol hapus = new Tombol("\u00D7", Tema.MERAH, Tema.MERAH, true, true);
        hapus.setToolTipText("Hapus dari keranjang");
        hapus.addActionListener(e -> {
            driver.hapusDariKeranjang(b.getId());
            muatKeranjang();
        });
        JPanel timur = new JPanel(new BorderLayout());
        timur.setOpaque(false);
        timur.add(hapus, BorderLayout.NORTH);
        r.add(timur, BorderLayout.EAST);
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, r.getPreferredSize().height));
        r.setAlignmentX(Component.LEFT_ALIGNMENT);
        return r;
    }

    // ---------- halaman Pesanan & Riwayat ----------

    private JPanel buatPesanan() {
        Tema.rataKanan(tPesanan, 3);
        Tema.kolomStatus(tPesanan, 4);
        Tombol detail = new Tombol("Lihat Detail", Tema.BIRU);
        detail.addActionListener(e -> {
            int r = Tema.pilihBaris(tPesanan, this);
            if (r >= 0) {
                Transaksi t = pesananTampil.get(r);
                Tema.tampilTeks(this, "Detail " + t.getId(), t.detail() + "\nCara bayar: "
                        + t.getPembayaran().getPetunjuk() + "\n");
            }
        });
        return Tema.halaman("Status Pesanan", "Pantau pesananmu sampai dikonfirmasi admin.", null,
                Tema.gulir(tPesanan), detail);
    }

    private JPanel buatRiwayat() {
        Tema.rataKanan(tRiwayat, 3);
        Tombol lihat = new Tombol("Lihat Invoice", Tema.BIRU);
        lihat.addActionListener(e -> {
            int r = Tema.pilihBaris(tRiwayat, this);
            if (r >= 0) {
                Invoice inv = riwayatTampil.get(r);
                Tema.tampilTeks(this, "Invoice " + inv.getId(), inv.cetak());
            }
        });
        return Tema.halaman("Riwayat Belanja", "Invoice dari transaksi yang sudah diterima admin.", null,
                Tema.gulir(tRiwayat), lihat);
    }

    // ---------- aksi ----------

    private void tambahKeKeranjang(Barang b) {
        try {
            driver.tambahKeKeranjang(b, 1);
            muatKeranjang();
        } catch (TokoException ex) {
            Tema.error(this, ex.getMessage());
        }
    }

    private void checkout() {
        Keranjang k = driver.getKeranjang();
        if (k.isKosong()) {
            Tema.info(this, "Keranjang masih kosong.");
            return;
        }
        JTextField userId = new JTextField(14);
        JTextField zoneId = new JTextField(6);
        Tema.gayaField(userId);
        Tema.gayaField(zoneId);
        JComboBox<String> metode = new JComboBox<>(CustomerDriver.METODE_BAYAR);
        JLabel ringkas = new JLabel();
        Runnable perbarui = () -> {
            Pembayaran p = driver.buatPembayaran((String) metode.getSelectedItem());
            long sub = k.hitungTotal();
            ringkas.setText("<html><div style='width:250px'>Subtotal: " + Format.rupiah(sub)
                    + "<br>Biaya admin: " + Format.rupiah(p.hitungBiaya(sub))
                    + "<br><b style='font-size:13pt'>Total: " + Format.rupiah(sub + p.hitungBiaya(sub))
                    + "</b><br><span style='color:gray'>" + p.getPetunjuk() + "</span></div></html>");
        };
        metode.addActionListener(e -> perbarui.run());
        perbarui.run();

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 4, 5, 4);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        String[] label = {"User ID Mobile Legends", "Zone ID", "Metode pembayaran", "Ringkasan"};
        JComponent[] isi = {userId, zoneId, metode, ringkas};
        for (int i = 0; i < label.length; i++) {
            c.gridy = i;
            c.gridx = 0;
            c.weightx = 0;
            form.add(Tema.label(label[i], Tema.font(Font.BOLD, 12), Tema.TEKS), c);
            c.gridx = 1;
            c.weightx = 1;
            form.add(isi[i], c);
        }

        while (true) {
            int r = JOptionPane.showConfirmDialog(this, form, "Checkout",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                Transaksi t = driver.checkout(userId.getText(), zoneId.getText(),
                        driver.buatPembayaran((String) metode.getSelectedItem()));
                Tema.info(this, "Pesanan " + t.getId() + " berhasil dibuat.\nTotal: " + Format.rupiah(t.getTotal())
                        + "\nMenunggu konfirmasi admin.");
                tampilkan(PESANAN);
                return;
            } catch (TokoException ex) {
                Tema.error(this, ex.getMessage());
            }
        }
    }

    // ---------- muat data ----------

    private void muatSemua() {
        muatKatalog();
        muatKeranjang();
        muatPesanan();
        muatRiwayat();
    }

    private void muatKatalog() {
        daftarBarang.removeAll();
        List<Barang> hasil = driver.getBarang().saring(cari.getText(), kategoriAktif);
        if (hasil.isEmpty()) {
            JLabel kosong = Tema.label("Tidak ada paket yang cocok dengan pencarianmu.",
                    Tema.font(Font.PLAIN, 14), Tema.REDUP);
            kosong.setAlignmentX(Component.LEFT_ALIGNMENT);
            daftarBarang.add(kosong);
        }
        for (String k : urutKategori(driver.getBarang().daftarKategori())) {
            List<Barang> item = new ArrayList<>();
            for (Barang b : hasil) {
                if (b.getKategori().equals(k)) {
                    item.add(b);
                }
            }
            if (item.isEmpty()) {
                continue;
            }
            JLabel judul = new JLabel("<html><b>" + k + "</b> <span style='color:#6B7280;font-size:10pt'>&nbsp;"
                    + item.size() + " paket</span></html>");
            judul.setFont(Tema.font(Font.PLAIN, 18));
            judul.setForeground(Tema.TEKS);
            judul.setBorder(new EmptyBorder(0, 2, 10, 0));
            judul.setAlignmentX(Component.LEFT_ALIGNMENT);
            JPanel grid = new JPanel(new GridLayout(0, KOLOM, 14, 14));
            grid.setOpaque(false);
            grid.setAlignmentX(Component.LEFT_ALIGNMENT);
            for (Barang b : item) {
                grid.add(new KartuBarang(b, this::tambahKeKeranjang));
            }
            for (int i = item.size() % KOLOM; i != 0 && i < KOLOM; i++) {
                JPanel kosong = new JPanel();
                kosong.setOpaque(false);
                grid.add(kosong);
            }
            daftarBarang.add(judul);
            daftarBarang.add(grid);
            daftarBarang.add(Box.createVerticalStrut(22));
        }
        daftarBarang.revalidate();
        daftarBarang.repaint();
    }

    private void muatKeranjang() {
        isiKeranjang.removeAll();
        Keranjang k = driver.getKeranjang();
        if (k.isKosong()) {
            JLabel kosong = new JLabel("<html><div style='text-align:center;width:240px;color:#6B7280'>"
                    + "<br><br><b style='font-size:12pt'>Keranjang masih kosong</b><br>"
                    + "Pilih paket di sebelah kiri,<br>lalu klik &quot;+ Keranjang&quot;.</div></html>");
            kosong.setAlignmentX(Component.LEFT_ALIGNMENT);
            isiKeranjang.add(kosong);
        }
        for (Map.Entry<Barang, Integer> e : k.ringkasan().entrySet()) {
            isiKeranjang.add(barisKeranjang(e.getKey(), e.getValue()));
        }
        int n = k.getBarang().size();
        jumlahItem.setText(n + " item");
        totalLabel.setText(Format.rupiah(k.hitungTotal()));
        tombolCheckout.setEnabled(n > 0);
        isiKeranjang.revalidate();
        isiKeranjang.repaint();
    }

    private void muatPesanan() {
        mPesanan.setRowCount(0);
        pesananTampil = driver.getTransaksiSaya();
        int menunggu = 0;
        for (Transaksi t : pesananTampil) {
            mPesanan.addRow(new Object[]{t.getId(), Format.waktu(t.getWaktu()), t.getPembayaran().getNama(),
                Format.rupiah(t.getTotal()), t.getStatus().getLabel()});
            if (t.getStatus() == Transaksi.Status.MENUNGGU) {
                menunggu++;
            }
        }
        navPesanan.setText(menunggu > 0 ? "Pesanan Saya (" + menunggu + ")" : "Pesanan Saya");
    }

    private void muatRiwayat() {
        mRiwayat.setRowCount(0);
        riwayatTampil = driver.getAkun().getInvoiceSelesai();
        for (Invoice i : riwayatTampil) {
            mRiwayat.addRow(new Object[]{i.getId(), Format.waktu(i.getWaktuTerbit()),
                i.getPembayaran().getNama(), Format.rupiah(i.getTransaksi().getTotal())});
        }
    }
}
