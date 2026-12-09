package mlstore.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import mlstore.driver.AdminDriver;
import mlstore.exception.TokoException;
import mlstore.model.Barang;
import mlstore.model.Invoice;
import mlstore.model.ListBarang;
import mlstore.model.Transaksi;
import mlstore.util.Format;

/** Isi jendela admin: kartu ringkasan, halaman Kelola Barang, dan halaman Transaksi Masuk. */
final class AdminPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String BARANG = "barang";
    private static final String TRANSAKSI = "transaksi";

    private final AdminDriver driver;
    private final CardLayout susunan = new CardLayout();
    private final JPanel halaman = new JPanel(susunan);
    private final Tombol navBarang = new Tombol("Kelola Barang", Tema.EMAS);
    private final Tombol navTrx = new Tombol("Transaksi Masuk", Tema.EMAS);

    private final JLabel statBarang = new JLabel("0");
    private final JLabel statMenunggu = new JLabel("0");
    private final JLabel statDiterima = new JLabel("0");
    private final JLabel statPendapatan = new JLabel("Rp0");

    private final DefaultTableModel mBarang = Tema.model("ID", "Nama Item", "Kategori", "Detail", "Harga", "Stok");
    private final JTable tBarang = Tema.tabel(mBarang);
    private final JTextField cari = Tema.fieldCari("Cari nama atau detail barang", 22);

    private final DefaultTableModel mTrx = Tema.model("No. Transaksi", "Waktu", "Pelanggan", "ID Game",
            "Metode", "Total", "Status");
    private final JTable tTrx = Tema.tabel(mTrx);
    private List<Transaksi> trxTampil = new ArrayList<>();

    /**
     * @param driver pengendali logika untuk admin yang login
     */
    AdminPanel(AdminDriver driver) {
        super(new BorderLayout());
        this.driver = driver;
        setBackground(Tema.LATAR);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        nav.setOpaque(false);
        nav.add(navBarang);
        nav.add(navTrx);
        navBarang.addActionListener(e -> tampilkan(BARANG));
        navTrx.addActionListener(e -> tampilkan(TRANSAKSI));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(new Header("Panel Admin", "Masuk sebagai " + driver.getAkun().getNama(), driver::logout, nav),
                BorderLayout.NORTH);
        atas.add(buatStatistik(), BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);

        halaman.add(buatHalamanBarang(), BARANG);
        halaman.add(buatHalamanTransaksi(), TRANSAKSI);
        add(halaman, BorderLayout.CENTER);
        tampilkan(BARANG);
    }

    /** Menampilkan halaman tertentu, memperbarui gaya menu, dan memuat ulang data. */
    void tampilkan(String nama) {
        susunan.show(halaman, nama);
        Tema.gayaNav(navBarang, BARANG.equals(nama));
        Tema.gayaNav(navTrx, TRANSAKSI.equals(nama));
        muatSemua();
    }

    // ---------- komponen ----------

    private JPanel buatStatistik() {
        JPanel p = new JPanel(new GridLayout(1, 4, 14, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(18, 24, 0, 24));
        p.add(kartuStat("Total barang dijual", statBarang, Tema.BIRU));
        p.add(kartuStat("Menunggu konfirmasi", statMenunggu, Tema.ORANYE));
        p.add(kartuStat("Transaksi diterima", statDiterima, Tema.HIJAU));
        p.add(kartuStat("Pendapatan", statPendapatan, Tema.UNGU));
        return p;
    }

    private Kartu kartuStat(String judul, JLabel nilai, Color aksen) {
        Kartu k = new Kartu(new BorderLayout(0, 6), Color.WHITE, 18).bergaris(Tema.GARIS);
        k.setBorder(new EmptyBorder(14, 18, 14, 18));
        JLabel j = Tema.label(judul, Tema.font(Font.PLAIN, 12), Tema.REDUP);
        j.setIcon(Tema.titik(aksen));
        j.setIconTextGap(8);
        nilai.setFont(Tema.font(Font.BOLD, 24));
        nilai.setForeground(Tema.TEKS);
        k.add(j, BorderLayout.NORTH);
        k.add(nilai, BorderLayout.CENTER);
        return k;
    }

    private JPanel buatHalamanBarang() {
        cari.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                muatBarang();
            }
        });
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filter.setOpaque(false);
        filter.add(cari);
        Tema.rataKanan(tBarang, 4, 5);

        Tombol tambah = new Tombol("+ Tambah Barang", Tema.HIJAU);
        Tombol edit = new Tombol("Edit", Tema.BIRU);
        Tombol hapus = new Tombol("Hapus", Tema.MERAH);
        tambah.addActionListener(e -> {
            if (formBarang(null)) {
                muatSemua();
            }
        });
        edit.addActionListener(e -> {
            int r = Tema.pilihBaris(tBarang, this);
            if (r < 0) {
                return;
            }
            try {
                if (formBarang(driver.getListBarang().cari((String) mBarang.getValueAt(r, 0)))) {
                    muatSemua();
                }
            } catch (TokoException ex) {
                Tema.error(this, ex.getMessage());
            }
        });
        hapus.addActionListener(e -> hapusBarang());
        return Tema.halaman("Kelola Barang", "Tambah, ubah, atau hapus paket. Perubahan langsung tersimpan ke file.txt.",
                filter, Tema.gulir(tBarang), tambah, edit, hapus);
    }

    private JPanel buatHalamanTransaksi() {
        Tema.rataKanan(tTrx, 5);
        Tema.kolomStatus(tTrx, 6);
        Tombol detail = new Tombol("Lihat Detail", Tema.BIRU);
        Tombol terima = new Tombol("Terima", Tema.HIJAU);
        Tombol tolak = new Tombol("Tolak", Tema.MERAH);
        detail.addActionListener(e -> {
            int r = Tema.pilihBaris(tTrx, this);
            if (r >= 0) {
                Transaksi t = trxTampil.get(r);
                Tema.tampilTeks(this, "Detail " + t.getId(), t.detail());
            }
        });
        terima.addActionListener(e -> terimaTransaksi());
        tolak.addActionListener(e -> tolakTransaksi());
        return Tema.halaman("Transaksi Masuk", "Terima transaksi untuk menerbitkan invoice dan mengurangi stok.",
                null, Tema.gulir(tTrx), detail, terima, tolak);
    }

    // ---------- aksi ----------

    /** Menampilkan form tambah (awal == null) atau edit; mengembalikan true jika berhasil disimpan. */
    private boolean formBarang(Barang awal) {
        JTextField nama = new JTextField(awal == null ? "" : awal.getNama(), 22);
        JComboBox<String> kategori = new JComboBox<>(driver.getListBarang().daftarKategori().toArray(new String[0]));
        kategori.setEditable(true);
        if (awal != null) {
            kategori.setSelectedItem(awal.getKategori());
        }
        JTextField deskripsi = new JTextField(awal == null ? "" : awal.getDeskripsi());
        JTextField harga = new JTextField(awal == null ? "" : String.valueOf(awal.getHarga()));
        JTextField stok = new JTextField(awal == null ? "" : String.valueOf(awal.getStok()));
        for (JTextField f : new JTextField[]{nama, deskripsi, harga, stok}) {
            Tema.gayaField(f);
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 4, 5, 4);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        String[] label = {"Nama item", "Kategori (boleh ketik baru)", "Detail / bonus", "Harga (Rp, angka)", "Stok"};
        JComponent[] isi = {nama, kategori, deskripsi, harga, stok};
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
            int r = JOptionPane.showConfirmDialog(this, form, awal == null ? "Tambah Barang" : "Edit Barang",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) {
                return false;
            }
            try {
                String kat = String.valueOf(kategori.getSelectedItem());
                if (awal == null) {
                    driver.tambahBarang(nama.getText(), kat, deskripsi.getText(), harga.getText(), stok.getText());
                } else {
                    driver.editBarang(awal.getId(), nama.getText(), kat, deskripsi.getText(),
                            harga.getText(), stok.getText());
                }
                return true;
            } catch (TokoException ex) {
                Tema.error(this, ex.getMessage());
            }
        }
    }

    private void hapusBarang() {
        int r = Tema.pilihBaris(tBarang, this);
        if (r < 0) {
            return;
        }
        String id = (String) mBarang.getValueAt(r, 0);
        int ok = JOptionPane.showConfirmDialog(this, "Hapus barang " + mBarang.getValueAt(r, 1) + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                driver.hapusBarang(id);
                muatSemua();
            } catch (TokoException ex) {
                Tema.error(this, ex.getMessage());
            }
        }
    }

    private void terimaTransaksi() {
        int r = Tema.pilihBaris(tTrx, this);
        if (r < 0) {
            return;
        }
        try {
            Invoice inv = driver.terimaTransaksi(trxTampil.get(r));
            muatSemua();
            Tema.tampilTeks(this, "Invoice " + inv.getId() + " (tersimpan di folder invoice/)", inv.cetak());
        } catch (TokoException ex) {
            Tema.error(this, ex.getMessage());
        }
    }

    private void tolakTransaksi() {
        int r = Tema.pilihBaris(tTrx, this);
        if (r < 0) {
            return;
        }
        try {
            driver.tolakTransaksi(trxTampil.get(r));
            muatSemua();
        } catch (TokoException ex) {
            Tema.error(this, ex.getMessage());
        }
    }

    // ---------- muat data ----------

    private void muatSemua() {
        muatBarang();
        muatTransaksi();
        muatStatistik();
    }

    private void muatBarang() {
        mBarang.setRowCount(0);
        for (Barang b : driver.getListBarang().saring(cari.getText(), ListBarang.SEMUA)) {
            mBarang.addRow(new Object[]{b.getId(), b.getNama(), b.getKategori(), b.getDeskripsi(),
                Format.rupiah(b.getHarga()), String.valueOf(b.getStok())});
        }
    }

    private void muatTransaksi() {
        mTrx.setRowCount(0);
        trxTampil = driver.getListTransaksi();
        Collections.reverse(trxTampil); // terbaru di atas
        for (Transaksi t : trxTampil) {
            mTrx.addRow(new Object[]{t.getId(), Format.waktu(t.getWaktu()), t.getAkun().getNama(),
                t.getUserIdGame() + " (" + t.getZoneId() + ")", t.getPembayaran().getNama(),
                Format.rupiah(t.getTotal()), t.getStatus().getLabel()});
        }
    }

    private void muatStatistik() {
        int menunggu = 0;
        int diterima = 0;
        long pendapatan = 0;
        for (Transaksi t : trxTampil) {
            if (t.getStatus() == Transaksi.Status.MENUNGGU) {
                menunggu++;
            } else if (t.getStatus() == Transaksi.Status.DITERIMA) {
                diterima++;
                pendapatan += t.getTotal();
            }
        }
        statBarang.setText(String.valueOf(driver.getListBarang().getSemua().size()));
        statMenunggu.setText(String.valueOf(menunggu));
        statDiterima.setText(String.valueOf(diterima));
        statPendapatan.setText(Format.rupiah(pendapatan));
        navTrx.setText(menunggu > 0 ? "Transaksi Masuk (" + menunggu + ")" : "Transaksi Masuk");
    }
}
