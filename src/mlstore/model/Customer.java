package mlstore.model;

import java.util.ArrayList;
import java.util.List;

/** Akun pelanggan: memiliki keranjang belanja dan riwayat invoice yang sudah selesai. */
public class Customer extends Akun {
    private final Keranjang keranjang = new Keranjang();
    private final ArrayList<Invoice> invoiceSelesai = new ArrayList<>();

    /**
     * @param id       ID unik pelanggan
     * @param username username login
     * @param password kata sandi
     * @param nama     nama lengkap
     */
    public Customer(String id, String username, String password, String nama) {
        super(id, username, password, nama);
    }

    @Override
    public String getPeran() {
        return "Pelanggan";
    }

    /** @return keranjang belanja milik pelanggan ini */
    public Keranjang getKeranjang() {
        return keranjang;
    }

    /** @return salinan daftar invoice dari transaksi yang telah diterima admin */
    public List<Invoice> getInvoiceSelesai() {
        return new ArrayList<>(invoiceSelesai);
    }

    /**
     * Menyimpan invoice ke riwayat belanja (dipanggil setelah admin menerima transaksi).
     *
     * @param invoice invoice yang telah terbit
     */
    public void tambahInvoice(Invoice invoice) {
        invoiceSelesai.add(invoice);
    }
}
