package mlstore.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import mlstore.payment.Pembayaran;
import mlstore.util.Format;

/** Invoice yang terbit setelah admin menerima transaksi. */
public class Invoice implements Cetakable {
    private static final String GARIS = "=".repeat(56);

    private final String id;
    private final Transaksi transaksi;
    private final Pembayaran pembayaran;
    private final LocalDateTime waktuTerbit = LocalDateTime.now();

    /**
     * @param transaksi  transaksi yang diterima
     * @param pembayaran pembayaran yang dipakai pada transaksi
     */
    public Invoice(Transaksi transaksi, Pembayaran pembayaran) {
        this.id = transaksi.getId().replace("TRX", "INV");
        this.transaksi = transaksi;
        this.pembayaran = pembayaran;
    }

    /** @return nomor invoice */
    public String getId() {
        return id;
    }

    /** @return transaksi asal invoice */
    public Transaksi getTransaksi() {
        return transaksi;
    }

    /** @return pembayaran pada invoice */
    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    /** @return waktu invoice terbit */
    public LocalDateTime getWaktuTerbit() {
        return waktuTerbit;
    }

    @Override
    public String cetak() {
        return GARIS + "\n            ML DIAMOND STORE - INVOICE\n" + GARIS
                + "\nNo. Invoice : " + id
                + "\nTanggal     : " + Format.waktu(waktuTerbit)
                + "\nPelanggan   : " + transaksi.getAkun().getNama()
                + "\nID Game     : " + transaksi.getUserIdGame() + " (" + transaksi.getZoneId() + ")"
                + "\nPembayaran  : " + pembayaran.getNama() + " [" + pembayaran.getId() + "]"
                + "\n" + "-".repeat(56) + "\n"
                + transaksi.daftarItemTeks()
                + "-".repeat(56)
                + "\nSubtotal    : " + Format.rupiah(transaksi.getSubtotal())
                + "\nBiaya admin : " + Format.rupiah(transaksi.getBiayaAdmin())
                + "\nTOTAL       : " + Format.rupiah(transaksi.getTotal())
                + "\n" + GARIS + "\nDiamond dikirim ke User ID di atas. Terima kasih!\n";
    }

    /**
     * Menyimpan invoice sebagai file teks {@code <nomor-invoice>.txt}.
     *
     * @param folder folder tujuan (dibuat jika belum ada)
     * @return lokasi file yang dibuat
     * @throws IOException jika file gagal ditulis
     */
    public Path simpanKeFile(Path folder) throws IOException {
        Files.createDirectories(folder);
        return Files.write(folder.resolve(id + ".txt"), cetak().getBytes(StandardCharsets.UTF_8));
    }
}
