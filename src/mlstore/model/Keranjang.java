package mlstore.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mlstore.exception.InputTidakValidException;
import mlstore.exception.StokTidakCukupException;

/** Keranjang belanja pelanggan. Jumlah barang direpresentasikan dengan mengulang barang yang sama. */
public class Keranjang {
    private final ArrayList<Barang> barang = new ArrayList<>();

    /**
     * Memasukkan barang ke keranjang.
     *
     * @param b      barang yang dipilih
     * @param jumlah banyaknya, minimal 1
     * @throws InputTidakValidException jika jumlah kurang dari 1
     * @throws StokTidakCukupException  jika total di keranjang melebihi stok
     */
    public void tambah(Barang b, int jumlah) throws InputTidakValidException, StokTidakCukupException {
        if (jumlah < 1) {
            throw new InputTidakValidException("Jumlah minimal 1");
        }
        if (hitung(b) + jumlah > b.getStok()) {
            throw new StokTidakCukupException("Stok " + b.getNama() + " hanya " + b.getStok()
                    + " (di keranjang sudah " + hitung(b) + ")");
        }
        for (int i = 0; i < jumlah; i++) {
            barang.add(b);
        }
    }

    /**
     * @param b barang yang dihitung
     * @return banyaknya barang tersebut di keranjang
     */
    public int hitung(Barang b) {
        int n = 0;
        for (Barang x : barang) {
            if (x.equals(b)) {
                n++;
            }
        }
        return n;
    }

    /** @param id ID barang yang jumlahnya dikurangi satu di keranjang */
    public void kurangi(String id) {
        for (int i = barang.size() - 1; i >= 0; i--) {
            if (barang.get(i).getId().equals(id)) {
                barang.remove(i);
                return;
            }
        }
    }

    /** @param id ID barang yang dihapus seluruhnya dari keranjang */
    public void hapus(String id) {
        barang.removeIf(b -> b.getId().equals(id));
    }

    /** Mengosongkan keranjang. */
    public void kosongkan() {
        barang.clear();
    }

    /** @return {@code true} jika keranjang kosong */
    public boolean isKosong() {
        return barang.isEmpty();
    }

    /** @return total harga seluruh isi keranjang */
    public long hitungTotal() {
        long total = 0;
        for (Barang b : barang) {
            total += b.getHarga();
        }
        return total;
    }

    /** @return salinan daftar barang di keranjang */
    public List<Barang> getBarang() {
        return new ArrayList<>(barang);
    }

    /** @return peta barang ke jumlahnya, urut sesuai pemasukan */
    public Map<Barang, Integer> ringkasan() {
        return kelompokkan(barang);
    }

    /**
     * Mengelompokkan daftar barang menjadi pasangan barang dan jumlahnya.
     *
     * @param daftar daftar barang (boleh berisi barang yang sama berulang)
     * @return peta berurutan barang ke jumlah
     */
    public static Map<Barang, Integer> kelompokkan(List<Barang> daftar) {
        Map<Barang, Integer> peta = new LinkedHashMap<>();
        for (Barang b : daftar) {
            peta.merge(b, 1, Integer::sum);
        }
        return peta;
    }
}
