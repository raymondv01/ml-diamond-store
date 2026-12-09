package mlstore.model;

/** Interface untuk objek yang dapat dicetak sebagai teks (contoh: {@link Invoice}). */
public interface Cetakable {

    /**
     * @return representasi teks siap cetak dari objek ini
     */
    String cetak();
}
