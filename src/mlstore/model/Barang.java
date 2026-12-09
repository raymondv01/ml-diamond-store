package mlstore.model;

import java.util.Objects;
import mlstore.exception.DataBarangException;
import mlstore.exception.StokTidakCukupException;

/**
 * Barang yang dijual: paket Diamond, Weekly Diamond Pass, Twilight Pass, bundle, dsb.
 * Dua barang dianggap sama jika ID-nya sama.
 */
public class Barang {
    private String id;
    private String nama;
    private String kategori;
    private String deskripsi;
    private long harga;
    private int stok;

    /**
     * @param id        ID unik barang (contoh: ML001)
     * @param nama      nama barang
     * @param kategori  kategori barang
     * @param deskripsi keterangan singkat (contoh: "256 + 40 Bonus")
     * @param harga     harga satuan dalam rupiah
     * @param stok      jumlah stok tersedia
     */
    public Barang(String id, String nama, String kategori, String deskripsi, long harga, int stok) {
        this.id = id;
        this.nama = nama;
        this.kategori = kategori;
        this.deskripsi = deskripsi;
        this.harga = harga;
        this.stok = stok;
    }

    /**
     * Copy constructor, dipakai untuk menyimpan salinan harga saat transaksi dibuat.
     *
     * @param lain barang yang disalin
     */
    public Barang(Barang lain) {
        this(lain.id, lain.nama, lain.kategori, lain.deskripsi, lain.harga, lain.stok);
    }

    /** @return ID barang */
    public String getId() {
        return id;
    }

    /** @return nama barang */
    public String getNama() {
        return nama;
    }

    /** @param nama nama baru */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /** @return kategori barang */
    public String getKategori() {
        return kategori;
    }

    /** @param kategori kategori baru */
    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    /** @return deskripsi barang */
    public String getDeskripsi() {
        return deskripsi;
    }

    /** @param deskripsi deskripsi baru */
    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    /** @return harga satuan (rupiah) */
    public long getHarga() {
        return harga;
    }

    /**
     * @param harga harga baru, tidak boleh negatif
     * @throws IllegalArgumentException jika harga negatif
     */
    public void setHarga(long harga) {
        if (harga < 0) {
            throw new IllegalArgumentException("Harga tidak boleh negatif");
        }
        this.harga = harga;
    }

    /** @return stok tersedia */
    public int getStok() {
        return stok;
    }

    /**
     * @param stok stok baru, tidak boleh negatif
     * @throws IllegalArgumentException jika stok negatif
     */
    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        this.stok = stok;
    }

    /**
     * Mengurangi stok setelah transaksi diterima.
     *
     * @param jumlah jumlah yang dikurangkan
     * @throws StokTidakCukupException jika stok kurang dari jumlah yang diminta
     */
    public void kurangiStok(int jumlah) throws StokTidakCukupException {
        if (jumlah > stok) {
            throw new StokTidakCukupException("Stok " + nama + " tidak cukup (tersisa " + stok + ")");
        }
        stok -= jumlah;
    }

    /** @return satu baris teks {@code id|nama|kategori|deskripsi|harga|stok} untuk file data */
    public String toBaris() {
        return String.join("|", id, nama, kategori, deskripsi, String.valueOf(harga), String.valueOf(stok));
    }

    /**
     * Membuat {@code Barang} dari satu baris file data.
     *
     * @param baris teks berformat {@code id|nama|kategori|deskripsi|harga|stok}
     * @return objek barang
     * @throws DataBarangException jika jumlah kolom salah atau harga/stok bukan angka
     */
    public static Barang dariBaris(String baris) throws DataBarangException {
        String[] p = baris.split("\\|", -1);
        if (p.length != 6) {
            throw new DataBarangException("Harus 6 kolom dipisah '|': " + baris);
        }
        try {
            return new Barang(p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim(),
                    Long.parseLong(p[4].trim()), Integer.parseInt(p[5].trim()));
        } catch (NumberFormatException e) {
            throw new DataBarangException("Harga/stok bukan angka: " + baris, e);
        }
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Barang && ((Barang) o).id.equals(id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nama;
    }
}
