package mlstore.model;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import mlstore.exception.DataBarangException;

/** Koleksi seluruh barang yang dijual toko beserta operasi cari, tambah, hapus, dan saring. */
public class ListBarang {
    /** Nilai filter yang berarti "semua kategori". */
    public static final String SEMUA = "Semua";

    private final ArrayList<Barang> barang = new ArrayList<>();

    /**
     * @param awal barang awal (mis. hasil muat dari file)
     * @throws DataBarangException jika terdapat ID barang yang ganda
     */
    public ListBarang(List<Barang> awal) throws DataBarangException {
        for (Barang b : awal) {
            tambah(b);
        }
    }

    /** @return salinan daftar seluruh barang */
    public List<Barang> getSemua() {
        return new ArrayList<>(barang);
    }

    /**
     * @param id ID barang
     * @return barang dengan ID tersebut
     * @throws DataBarangException jika tidak ditemukan
     */
    public Barang cari(String id) throws DataBarangException {
        for (Barang b : barang) {
            if (b.getId().equals(id)) {
                return b;
            }
        }
        throw new DataBarangException("Barang dengan ID " + id + " tidak ditemukan/sudah dihapus");
    }

    /**
     * @param b barang baru
     * @throws DataBarangException jika ID sudah dipakai
     */
    public void tambah(Barang b) throws DataBarangException {
        if (barang.contains(b)) {
            throw new DataBarangException("ID barang ganda: " + b.getId());
        }
        barang.add(b);
    }

    /**
     * @param id ID barang yang dihapus
     * @throws DataBarangException jika tidak ditemukan
     */
    public void hapus(String id) throws DataBarangException {
        barang.remove(cari(id));
    }

    /**
     * Menyaring barang berdasarkan kata kunci (nama/deskripsi) dan kategori.
     *
     * @param kata     kata kunci, boleh kosong
     * @param kategori kategori, atau {@link #SEMUA}
     * @return daftar barang yang cocok
     */
    public List<Barang> saring(String kata, String kategori) {
        String k = kata == null ? "" : kata.trim().toLowerCase();
        List<Barang> hasil = new ArrayList<>();
        for (Barang b : barang) {
            boolean cocokKategori = kategori == null || kategori.equals(SEMUA)
                    || b.getKategori().equals(kategori);
            boolean cocokKata = b.getNama().toLowerCase().contains(k)
                    || b.getDeskripsi().toLowerCase().contains(k);
            if (cocokKategori && cocokKata) {
                hasil.add(b);
            }
        }
        return hasil;
    }

    /** @return daftar kategori unik, terurut abjad */
    public List<String> daftarKategori() {
        TreeSet<String> set = new TreeSet<>();
        for (Barang b : barang) {
            set.add(b.getKategori());
        }
        return new ArrayList<>(set);
    }

    /** @return ID baru berformat {@code MLnnn} yang belum dipakai */
    public String buatIdBaru() {
        int maks = 0;
        for (Barang b : barang) {
            if (b.getId().startsWith("ML")) {
                try {
                    maks = Math.max(maks, Integer.parseInt(b.getId().substring(2)));
                } catch (NumberFormatException ignored) {
                    // ID dengan format lain diabaikan
                }
            }
        }
        return String.format("ML%03d", maks + 1);
    }
}
