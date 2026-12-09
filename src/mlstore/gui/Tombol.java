package mlstore.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

/** Tombol membulat dengan efek hover; dapat berupa tombol terisi atau hanya garis tepi. */
final class Tombol extends JButton {
    private static final long serialVersionUID = 1L;

    private Color warna;
    private boolean garis;
    private final int arc;
    private boolean hover;

    /** Tombol terisi berukuran normal dengan teks putih. */
    Tombol(String teks, Color warna) {
        this(teks, warna, Color.WHITE, false, false);
    }

    /**
     * @param teks      tulisan pada tombol
     * @param warna     warna isi (atau warna garis jika {@code garis})
     * @param warnaTeks warna tulisan
     * @param garis     {@code true} untuk tombol outline
     * @param kecil     {@code true} untuk ukuran kecil (mis. tombol +/-)
     */
    Tombol(String teks, Color warna, Color warnaTeks, boolean garis, boolean kecil) {
        super(teks);
        this.warna = warna;
        this.garis = garis;
        this.arc = kecil ? 10 : 14;
        setFont(Tema.font(Font.BOLD, kecil ? 12 : 13));
        setForeground(warnaTeks);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setBorder(kecil ? new EmptyBorder(4, 10, 4, 10) : new EmptyBorder(10, 18, 10, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    /** Mengubah gaya tombol (dipakai untuk status aktif/tidak aktif). */
    void atur(Color warnaBaru, Color warnaTeks, boolean garisBaru) {
        this.warna = warnaBaru;
        this.garis = garisBaru;
        setForeground(warnaTeks);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        if (!isEnabled()) {
            g2.setColor(new Color(0xD5D9E6));
            g2.fillRoundRect(0, 0, w, h, arc, arc);
        } else if (garis) {
            if (hover) {
                g2.setColor(new Color(255, 255, 255, 40));
                g2.fillRoundRect(0, 0, w, h, arc, arc);
            }
            g2.setColor(warna);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
        } else {
            Color c = getModel().isPressed() ? Tema.campur(warna, Color.BLACK, .18)
                    : hover ? Tema.campur(warna, Color.WHITE, .15) : warna;
            g2.setColor(c);
            g2.fillRoundRect(0, 0, w, h, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
