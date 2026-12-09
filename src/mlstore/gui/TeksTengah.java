package mlstore.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;

/** Komponen teks kecil yang otomatis membungkus kata ke beberapa baris dan menengahkannya. */
final class TeksTengah extends JComponent {
    private static final long serialVersionUID = 1L;

    private final String teks;
    private final Color warna;

    /**
     * @param teks   isi teks
     * @param font   font teks
     * @param warna  warna teks
     * @param lebar  lebar area dalam piksel
     * @param tinggi tinggi area dalam piksel (kelebihan baris dipotong)
     */
    TeksTengah(String teks, Font font, Color warna, int lebar, int tinggi) {
        this.teks = teks;
        this.warna = warna;
        setFont(font);
        Dimension d = new Dimension(lebar, tinggi);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
    }

    /** Memecah teks menjadi baris-baris yang masing-masing muat dalam lebar tertentu. */
    private static List<String> bungkus(String teks, FontMetrics fm, int lebar) {
        List<String> baris = new ArrayList<>();
        StringBuilder sekarang = new StringBuilder();
        for (String kata : teks.split("\\s+")) {
            String kandidat = sekarang.length() == 0 ? kata : sekarang + " " + kata;
            if (fm.stringWidth(kandidat) > lebar && sekarang.length() > 0) {
                baris.add(sekarang.toString());
                sekarang = new StringBuilder(kata);
            } else {
                sekarang = new StringBuilder(kandidat);
            }
        }
        if (sekarang.length() > 0) {
            baris.add(sekarang.toString());
        }
        return baris;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(getFont());
        g2.setColor(warna);
        FontMetrics fm = g2.getFontMetrics();
        int y = fm.getAscent();
        for (String baris : bungkus(teks, fm, getWidth())) {
            if (y - fm.getAscent() + fm.getHeight() > getHeight()) {
                break;
            }
            g2.drawString(baris, (getWidth() - fm.stringWidth(baris)) / 2, y);
            y += fm.getHeight();
        }
        g2.dispose();
    }
}
