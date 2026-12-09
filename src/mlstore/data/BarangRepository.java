package mlstore.data;

import java.util.List;
import mlstore.exception.DataBarangException;
import mlstore.model.Barang;

/**
 * Kontrak penyimpanan data barang ("database" toko).
 * Implementasi saat ini memakai file teks, tetapi dapat diganti (mis. MySQL)
 * tanpa mengubah kelas lain karena semua bergantung pada interface ini.
 */
public interface BarangRepository {

    /**
     * Memuat seluruh barang dari penyimpanan.
     *
     * @return daftar barang
     * @throws DataBarangException jika penyimpanan tidak dapat dibaca atau formatnya salah
     */
    List<Barang> muat() throws DataBarangException;

    /**
     * Menyimpan seluruh barang ke penyimpanan (menimpa isi sebelumnya).
     *
     * @param daftar barang yang akan disimpan
     * @throws DataBarangException jika penyimpanan tidak dapat ditulis
     */
    void simpan(List<Barang> daftar) throws DataBarangException;
}
