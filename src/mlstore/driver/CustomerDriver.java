package mlstore.driver;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JFrame;
import mlstore.Main;
import mlstore.exception.DataBarangException;
import mlstore.exception.InputTidakValidException;
import mlstore.exception.KeranjangKosongException;
import mlstore.exception.StokTidakCukupException;
import mlstore.exception.TokoException;
import mlstore.gui.CustomerFrame;
import mlstore.model.Barang;
import mlstore.model.Customer;
import mlstore.model.Keranjang;
import mlstore.model.ListBarang;
import mlstore.model.Transaksi;
import mlstore.payment.Bank;
import mlstore.payment.COD;
import mlstore.payment.Pembayaran;
import mlstore.payment.QRIS;

/** Logika bisnis untuk pelanggan: keranjang, checkout, pilih metode bayar, dan riwayat. */
public class CustomerDriver extends Driver {
    /** Pilihan metode pembayaran yang tampil di dialog checkout. */
    public static final String[] METODE_BAYAR = {
        "QRIS", "Transfer Bank BCA", "Transfer Bank Mandiri", "Transfer Bank BRI",
        "Transfer Bank BNI", "COD / Bayar di Gerai"
    };

    private final Customer akun;
    private Transaksi transaksi;
    private final ListBarang barang;
    private final ArrayList<Transaksi> daftarTransaksi;

    /**
     * @param main            objek utama aplikasi
     * @param akun            pelanggan yang login
     * @param barang          daftar barang bersama
     * @param daftarTransaksi daftar seluruh transaksi bersama (dibaca juga oleh admin)
     */
    public CustomerDriver(Main main, Customer akun, ListBarang barang, ArrayList<Transaksi> daftarTransaksi) {
        super(main);
        this.akun = akun;
        this.barang = barang;
        this.daftarTransaksi = daftarTransaksi;
    }

    @Override
    public Customer getAkun() {
        return akun;
    }

    @Override
    protected JFrame buatFrame() {
        return new CustomerFrame(this);
    }

    /** @return daftar barang toko */
    public ListBarang getBarang() {
        return barang;
    }

    /** @return keranjang milik pelanggan */
    public Keranjang getKeranjang() {
        return akun.getKeranjang();
    }

    /** @return transaksi terakhir yang dibuat pelanggan ini, atau {@code null} jika belum ada */
    public Transaksi getTransaksi() {
        return transaksi;
    }

    /**
     * @param b      barang yang dipilih
     * @param jumlah banyaknya
     * @throws InputTidakValidException jika jumlah kurang dari 1
     * @throws StokTidakCukupException  jika melebihi stok
     */
    public void tambahKeKeranjang(Barang b, int jumlah) throws InputTidakValidException, StokTidakCukupException {
        akun.getKeranjang().tambah(b, jumlah);
    }

    /** @param id ID barang yang dihapus dari keranjang */
    public void hapusDariKeranjang(String id) {
        akun.getKeranjang().hapus(id);
    }

    /** @param id ID barang yang jumlahnya dikurangi satu di keranjang */
    public void kurangiDariKeranjang(String id) {
        akun.getKeranjang().kurangi(id);
    }

    /** @return seluruh transaksi milik pelanggan ini (semua status), urut dari yang terlama */
    public List<Transaksi> getTransaksiSaya() {
        List<Transaksi> hasil = new ArrayList<>();
        for (Transaksi t : daftarTransaksi) {
            if (t.getAkun() == akun) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    /**
     * Membuat objek pembayaran dari pilihan di {@link #METODE_BAYAR}.
     *
     * @param pilihan teks pilihan metode
     * @return objek {@link Pembayaran} sesuai pilihan (polymorphism)
     */
    public Pembayaran buatPembayaran(String pilihan) {
        if ("QRIS".equals(pilihan)) {
            return new QRIS();
        }
        if (pilihan != null && pilihan.startsWith("Transfer Bank ")) {
            return new Bank(pilihan.substring("Transfer Bank ".length()));
        }
        return new COD();
    }

    /**
     * Checkout seluruh isi keranjang menjadi satu transaksi berstatus menunggu.
     *
     * @param userId     User ID Mobile Legends (5-12 digit)
     * @param zoneId     Zone ID Mobile Legends (3-5 digit)
     * @param pembayaran metode pembayaran
     * @return transaksi yang dibuat
     * @throws TokoException jika keranjang kosong, ID game tidak valid, atau stok tidak mencukupi
     */
    public Transaksi checkout(String userId, String zoneId, Pembayaran pembayaran) throws TokoException {
        Keranjang k = akun.getKeranjang();
        if (k.isKosong()) {
            throw new KeranjangKosongException("Keranjang masih kosong");
        }
        String uid = userId == null ? "" : userId.trim();
        String zid = zoneId == null ? "" : zoneId.trim();
        if (!uid.matches("\\d{5,12}")) {
            throw new InputTidakValidException("User ID harus 5-12 digit angka");
        }
        if (!zid.matches("\\d{3,5}")) {
            throw new InputTidakValidException("Zone ID harus 3-5 digit angka");
        }
        if (pembayaran == null) {
            throw new InputTidakValidException("Pilih metode pembayaran");
        }
        for (Map.Entry<Barang, Integer> e : k.ringkasan().entrySet()) {
            Barang master = barang.cari(e.getKey().getId()); // DataBarangException jika sudah dihapus
            if (master.getStok() < e.getValue()) {
                throw new StokTidakCukupException("Stok " + master.getNama() + " tersisa " + master.getStok());
            }
        }
        transaksi = new Transaksi(akun, k.getBarang(), pembayaran, uid, zid);
        daftarTransaksi.add(transaksi);
        k.kosongkan();
        return transaksi;
    }

    /**
     * @param id ID barang
     * @return barang dari katalog
     * @throws DataBarangException jika barang tidak ditemukan
     */
    public Barang cariBarang(String id) throws DataBarangException {
        return barang.cari(id);
    }
}
