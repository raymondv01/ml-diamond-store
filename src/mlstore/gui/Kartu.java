package mlstore.gui;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** Panel membulat sebagai dasar kartu, banner, dan pil; mendukung gradasi dan garis tepi. */
class Kartu extends JPanel {
    private static final long serialVersionUID = 1L;

    private final Color latar;
    private final int arc;
    private Color latarAkhir;
    private Color garis;

    /**
     * @param layout layout isi kartu
     * @param latar  warna latar
     * @param arc    kebulatan sudut
     */
    Kartu(LayoutManager layout, Color latar, int arc) {
        super(layout);
        this.latar = latar;
        this.arc = arc;
        setOpaque(false);
    }

    /** Mengaktifkan gradasi diagonal dari warna latar ke warna ini. */
    Kartu gradasi(Color ke) {
        this.latarAkhir = ke;
        return this;
    }

    /** Menambahkan garis tepi tipis berwarna. */
    Kartu bergaris(Color warna) {
        this.garis = warna;
        return this;
    }

    /** Mengubah warna garis tepi (efek hover). */
    void setGaris(Color warna) {
        this.garis = warna;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (latarAkhir != null) {
            g2.setPaint(new GradientPaint(0, 0, latar, getWidth(), getHeight(), latarAkhir));
        } else {
            g2.setColor(latar);
        }
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
        if (garis != null) {
            g2.setColor(garis);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
