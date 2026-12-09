package mlstore.driver;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JFrame;
import mlstore.Main;
import mlstore.data.BarangRepository;
import mlstore.exception.DataBarangException;
import mlstore.exception.InputTidakValidException;
import mlstore.exception.StokTidakCukupException;
import mlstore.exception.TokoException;
import mlstore.gui.AdminFrame;
import mlstore.model.Admin;
import mlstore.model.Barang;
import mlstore.model.Invoice;
import mlstore.model.ListBarang;
import mlstore.model.Transaksi;

/** Logika bisnis untuk admin: kelola barang (tambah, edit, hapus) serta terima/tolak transaksi. */
public class AdminDriver extends Driver {
    private final Admin akun;
    private final ListBarang listBarang;
    private final ArrayList<Transaksi> listTransaksi;
    private final BarangRepository repo;

    /**
     * @param main          objek utama aplikasi
     * @param akun          admin yang login
     * @param listBarang    daftar barang bersama
     * @param listTransaksi daftar seluruh transaksi bersama
     * @param repo          penyimpanan data barang
     */
    public AdminDriver(Main main, Admin akun, ListBarang listBarang,
                       ArrayList<Transaksi> listTransaksi, BarangRepository repo) {
        super(main);
        this.akun = akun;
        this.listBarang = listBarang;
        this.listTransaksi = listTransaksi;
        this.repo = repo;
    }

    @Override
    public Admin getAkun() {
        return akun;
    }

    @Override
    protected JFrame buatFrame() {
        return new AdminFrame(this);
    }

    /** @return daftar barang toko */
    public ListBarang getListBarang() {
        return listBarang;
    }

    /** @return salinan daftar seluruh transaksi */
    public List<Transaksi> getListTransaksi() {
        return new ArrayList<>(listTransaksi);
    }

    /**
     * Menambah barang baru lalu menyimpannya ke file.
     *
     * @param nama      nama barang
     * @param kategori  kategori
     * @param deskripsi deskripsi
     * @param harga     harga (teks angka)
     * @param stok      stok (teks angka)
     * @return barang yang ditambahkan
     * @throws TokoException jika input tidak valid atau penyimpanan gagal
     */
    public Barang tambahBarang(String nama, String kategori, String deskripsi, String harga, String stok)
            throws TokoException {
        Barang b = new Barang(listBarang.buatIdBaru(), teks("Nama", nama), teks("Kategori", kategori),
                teks("Deskripsi", deskripsi), angka("Harga", harga), (int) angka("Stok", stok));
        listBarang.tambah(b);
        repo.simpan(listBarang.getSemua());
        return b;
    }

    /**
     * Mengubah data barang lalu menyimpannya ke file.
     *
     * @param id        ID barang yang diedit
     * @param nama      nama baru
     * @param kategori  kategori baru
     * @param deskripsi deskripsi baru
     * @param harga     harga baru (teks angka)
     * @param stok      stok baru (teks angka)
     * @throws TokoException jika input tidak valid, barang tidak ada, atau penyimpanan gagal
     */
    public void editBarang(String id, String nama, String kategori, String deskripsi, String harga, String stok)
            throws TokoException {
        Barang b = listBarang.cari(id);
        String n = teks("Nama", nama);
        String k = teks("Kategori", kategori);
        String d = teks("Deskripsi", deskripsi);
        long h = angka("Harga", harga);
        int s = (int) angka("Stok", stok);
        b.setNama(n);
        b.setKategori(k);
        b.setDeskripsi(d);
        b.setHarga(h);
        b.setStok(s);
        repo.simpan(listBarang.getSemua());
    }

    /**
     * Menghapus barang lalu menyimpan perubahan.
     *
     * @param id ID barang
     * @throws DataBarangException jika barang tidak ditemukan atau penyimpanan gagal
     */
    public void hapusBarang(String id) throws DataBarangException {
        listBarang.hapus(id);
        repo.simpan(listBarang.getSemua());
    }

    /**
     * Menerima transaksi: stok dikurangi, status menjadi diterima, invoice terbit dan
     * masuk ke riwayat pelanggan, serta dicetak ke folder {@code invoice/}.
     *
     * @param t transaksi yang diterima
     * @return invoice yang terbit
     * @throws TokoException jika transaksi sudah diproses, stok kurang, atau barang sudah dihapus
     */
    public Invoice terimaTransaksi(Transaksi t) throws TokoException {
        cekMenunggu(t);
        Map<Barang, Integer> ringkas = t.ringkasan();
        for (Map.Entry<Barang, Integer> e : ringkas.entrySet()) { // validasi dulu semuanya
            Barang master = listBarang.cari(e.getKey().getId());
            if (master.getStok() < e.getValue()) {
                throw new StokTidakCukupException("Stok " + master.getNama() + " tersisa "
                        + master.getStok() + ", dibutuhkan " + e.getValue());
            }
        }
        for (Map.Entry<Barang, Integer> e : ringkas.entrySet()) {
            listBarang.cari(e.getKey().getId()).kurangiStok(e.getValue());
        }
        repo.simpan(listBarang.getSemua());
        t.setStatus(Transaksi.Status.DITERIMA);
        Invoice invoice = new Invoice(t, t.getPembayaran());
        t.getAkun().tambahInvoice(invoice);
        try {
            invoice.simpanKeFile(Paths.get("invoice"));
        } catch (IOException e) {
            System.err.println("Invoice tidak tersimpan ke file: " + e.getMessage());
        }
        return invoice;
    }

    /**
     * Menolak transaksi yang masih menunggu.
     *
     * @param t transaksi yang ditolak
     * @throws InputTidakValidException jika transaksi sudah diproses
     */
    public void tolakTransaksi(Transaksi t) throws InputTidakValidException {
        cekMenunggu(t);
        t.setStatus(Transaksi.Status.DITOLAK);
    }

    private void cekMenunggu(Transaksi t) throws InputTidakValidException {
        if (t.getStatus() != Transaksi.Status.MENUNGGU) {
            throw new InputTidakValidException("Transaksi " + t.getId() + " sudah berstatus "
                    + t.getStatus().getLabel());
        }
    }

    private static String teks(String label, String nilai) throws InputTidakValidException {
        String v = nilai == null ? "" : nilai.trim();
        if (v.isEmpty()) {
            throw new InputTidakValidException(label + " wajib diisi");
        }
        if (v.contains("|") || v.contains("\n")) {
            throw new InputTidakValidException(label + " tidak boleh mengandung karakter '|'");
        }
        return v;
    }

    private static long angka(String label, String nilai) throws InputTidakValidException {
        try {
            long n = Long.parseLong(nilai == null ? "" : nilai.trim());
            if (n < 0 || n > 2_000_000_000L) {
                throw new InputTidakValidException(label + " di luar jangkauan yang diizinkan");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new InputTidakValidException(label + " harus berupa angka bulat (tanpa titik/koma)", e);
        }
    }
}
