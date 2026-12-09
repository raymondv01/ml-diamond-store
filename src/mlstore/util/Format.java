package mlstore.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Kumpulan fungsi pemformatan angka rupiah dan waktu agar tampilan seragam. */
public final class Format {
    private static final DecimalFormatSymbols SIMBOL =
            new DecimalFormatSymbols(Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private Format() {
    }

    /**
     * Mengubah angka menjadi format rupiah, misalnya {@code 1002013} menjadi {@code Rp1.002.013}.
     *
     * @param nilai nominal dalam rupiah
     * @return teks rupiah dengan pemisah ribuan titik
     */
    public static String rupiah(long nilai) {
        return "Rp" + new DecimalFormat("#,##0", SIMBOL).format(nilai);
    }

    /**
     * @param waktu waktu yang akan diformat
     * @return teks waktu berformat {@code dd-MM-yyyy HH:mm}
     */
    public static String waktu(LocalDateTime waktu) {
        return waktu.format(WAKTU);
    }
}
