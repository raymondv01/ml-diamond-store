package mlstore.data;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import mlstore.exception.DataBarangException;
import mlstore.model.Barang;

/**
 * Implementasi {@link BarangRepository} berbasis file teks (misalnya {@code file.txt}).
 * Satu baris = satu barang dengan format
 * {@code id|nama|kategori|deskripsi|harga|stok}. Baris kosong dan baris
 * berawalan {@code #} dianggap komentar.
 */
public class FileBarangRepository implements BarangRepository {
    private final Path file;

    /**
     * @param file lokasi file teks data barang
     */
    public FileBarangRepository(Path file) {
        this.file = file;
    }

    @Override
    public List<Barang> muat() throws DataBarangException {
        List<Barang> hasil = new ArrayList<>();
        try {
            List<String> baris = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (int i = 0; i < baris.size(); i++) {
                String b = baris.get(i).trim();
                if (b.isEmpty() || b.startsWith("#")) {
                    continue;
                }
                try {
                    hasil.add(Barang.dariBaris(b));
                } catch (DataBarangException e) {
                    throw new DataBarangException("Baris " + (i + 1) + ": " + e.getMessage(), e);
                }
            }
        } catch (NoSuchFileException e) {
            throw new DataBarangException("File data tidak ditemukan: " + file.toAbsolutePath(), e);
        } catch (IOException e) {
            throw new DataBarangException("Gagal membaca file data: " + e.getMessage(), e);
        }
        return hasil;
    }

    @Override
    public void simpan(List<Barang> daftar) throws DataBarangException {
        List<String> baris = new ArrayList<>();
        baris.add("# id|nama|kategori|deskripsi|harga|stok");
        for (Barang b : daftar) {
            baris.add(b.toBaris());
        }
        try {
            Files.write(file, baris, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataBarangException("Gagal menyimpan file data: " + e.getMessage(), e);
        }
    }
}
