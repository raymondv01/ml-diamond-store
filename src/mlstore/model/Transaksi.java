package mlstore.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import mlstore.payment.Pembayaran;
import mlstore.util.Format;

/** Satu transaksi checkout pelanggan. Menunggu konfirmasi admin hingga diterima atau ditolak. */
public class Transaksi {

    /** Status transaksi. */
    public enum Status {
        MENUNGGU("Menunggu"), DITERIMA("Diterima"), DITOLAK("Ditolak");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        /** @return label untuk ditampilkan di tabel */
        public String getLabel() {
            return label;
        }
    }

    private static int urutan = 0;

    private final String id;
    private final Customer akun;
    private final ArrayList<Barang> barang = new ArrayList<>();
    private final Pembayaran pembayaran;
    private final String userIdGame;
    private final String zoneId;
    private final LocalDateTime waktu = LocalDateTime.now();
    private Status status = Status.MENUNGGU;

    /**
     * @param akun       pelanggan pembeli
     * @param barang     isi keranjang (disalin agar harga terkunci saat checkout)
     * @param pembayaran metode pembayaran yang dipilih
     * @param userIdGame User ID akun Mobile Legends tujuan
     * @param zoneId     Zone ID akun Mobile Legends tujuan
     */
    public Transaksi(Customer akun, List<Barang> barang, Pembayaran pembayaran,
                     String userIdGame, String zoneId) {
        this.id = nextId();
        this.akun = akun;
        for (Barang b : barang) {
            this.barang.add(new Barang(b));
        }
        this.pembayaran = pembayaran;
        this.userIdGame = userIdGame;
        this.zoneId = zoneId;
    }

    private static synchronized String nextId() {
        urutan++;
        return String.format("TRX-%03d", urutan);
    }

    /** @return ID transaksi */
    public String getId() {
        return id;
    }

    /** @return pelanggan pembeli */
    public Customer getAkun() {
        return akun;
    }

    /** @return salinan daftar barang yang dibeli */
    public List<Barang> getBarang() {
        return new ArrayList<>(barang);
    }

    /** @return metode pembayaran */
    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    /** @return User ID Mobile Legends tujuan */
    public String getUserIdGame() {
        return userIdGame;
    }

    /** @return Zone ID Mobile Legends tujuan */
    public String getZoneId() {
        return zoneId;
    }

    /** @return waktu checkout */
    public LocalDateTime getWaktu() {
        return waktu;
    }

    /** @return status saat ini */
    public Status getStatus() {
        return status;
    }

    /** @param status status baru */
    public void setStatus(Status status) {
        this.status = status;
    }

    /** @return jumlah harga barang sebelum biaya admin */
    public long getSubtotal() {
        long total = 0;
        for (Barang b : barang) {
            total += b.getHarga();
        }
        return total;
    }

    /** @return biaya admin sesuai metode pembayaran */
    public long getBiayaAdmin() {
        return pembayaran.hitungBiaya(getSubtotal());
    }

    /** @return total yang harus dibayar (subtotal + biaya admin) */
    public long getTotal() {
        return getSubtotal() + getBiayaAdmin();
    }

    /** @return peta barang ke jumlah yang dibeli */
    public Map<Barang, Integer> ringkasan() {
        return Keranjang.kelompokkan(barang);
    }

    /** @return teks daftar item, satu item per baris */
    public String daftarItemTeks() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Barang, Integer> e : ringkasan().entrySet()) {
            Barang b = e.getKey();
            int n = e.getValue();
            sb.append(String.format("%-26s %2d x %11s %12s%n", b.getNama(), n,
                    Format.rupiah(b.getHarga()), Format.rupiah(b.getHarga() * n)));
        }
        return sb.toString();
    }

    /** @return detail lengkap transaksi untuk ditampilkan ke admin/pelanggan */
    public String detail() {
        return "Transaksi : " + id + "\nWaktu     : " + Format.waktu(waktu)
                + "\nPelanggan : " + akun.getNama()
                + "\nID Game   : " + userIdGame + " (" + zoneId + ")"
                + "\nBayar     : " + pembayaran.getNama()
                + "\nStatus    : " + status.getLabel()
                + "\n\n" + daftarItemTeks()
                + "\nSubtotal    : " + Format.rupiah(getSubtotal())
                + "\nBiaya admin : " + Format.rupiah(getBiayaAdmin())
                + "\nTOTAL       : " + Format.rupiah(getTotal()) + "\n";
    }
}
