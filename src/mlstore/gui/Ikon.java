package mlstore.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/**
 * Ikon produk yang digambar dengan Java2D (tanpa file gambar): permata untuk Diamond,
 * tiket untuk Pass, kotak hadiah untuk Bundle, dan permata berlencana 2x untuk First Recharge.
 */
final class Ikon implements Icon {
    private final String kategori;
    private final int ukuran;
    private final int tingkat;

    /**
     * @param kategori kategori barang
     * @param ukuran   panjang sisi ikon dalam piksel
     * @param tingkat  1 sampai 3: banyaknya permata yang ditumpuk (untuk kategori Diamond)
     */
    Ikon(String kategori, int ukuran, int tingkat) {
        this.kategori = kategori;
        this.ukuran = ukuran;
        this.tingkat = tingkat;
    }

    /** @return tingkat tumpukan permata (1 sampai 3) berdasarkan harga */
    static int tingkat(long harga) {
        return harga < 50_000 ? 1 : harga < 500_000 ? 2 : 3;
    }

    /** @return warna khas kategori */
    static Color warna(String kategori) {
        switch (kategori) {
            case "Diamond":
                return new Color(0x2EB8F0);
            case "Pass":
                return Tema.UNGU;
            case "Bundle":
                return Tema.ORANYE;
            case "First Recharge":
                return new Color(0x2FBF71);
            default:
                return Tema.EMAS;
        }
    }

    @Override
    public int getIconWidth() {
        return ukuran;
    }

    @Override
    public int getIconHeight() {
        return ukuran;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        double s = ukuran;
        Color w = warna(kategori);
        switch (kategori) {
            case "Pass":
                tiket(g2, s, w);
                break;
            case "Bundle":
                kotak(g2, s, w);
                break;
            case "First Recharge":
                gem(g2, s * .04, s * .16, s * .82, w);
                lencana(g2, s);
                break;
            default:
                if (tingkat <= 1) {
                    gem(g2, s * .1, s * .06, s * .8, w);
                } else if (tingkat == 2) {
                    gem(g2, 0, s * .22, s * .62, w);
                    gem(g2, s * .36, s * .04, s * .64, w);
                } else {
                    gem(g2, 0, s * .36, s * .5, w);
                    gem(g2, s * .5, s * .36, s * .5, w);
                    gem(g2, s * .22, s * .02, s * .56, w);
                }
        }
        g2.dispose();
    }

    private static Path2D poly(double x, double y, double w, double h, double... p) {
        Path2D.Double path = new Path2D.Double();
        for (int i = 0; i < p.length; i += 2) {
            double px = x + p[i] * w;
            double py = y + p[i + 1] * h;
            if (i == 0) {
                path.moveTo(px, py);
            } else {
                path.lineTo(px, py);
            }
        }
        path.closePath();
        return path;
    }

    private static void gem(Graphics2D g, double x, double y, double w, Color base) {
        double h = w * .9;
        Path2D atas = poly(x, y, w, h, .22, 0, .78, 0, 1, .34, 0, .34);
        Path2D bawah = poly(x, y, w, h, 0, .34, 1, .34, .5, 1);
        g.setPaint(new GradientPaint(0f, (float) y, Tema.campur(base, Color.WHITE, .6),
                0f, (float) (y + h * .34), Tema.campur(base, Color.WHITE, .1)));
        g.fill(atas);
        g.setPaint(new GradientPaint(0f, (float) (y + h * .34), base, 0f, (float) (y + h),
                Tema.campur(base, Color.BLACK, .35)));
        g.fill(bawah);
        g.setStroke(new BasicStroke((float) Math.max(1, w / 45)));
        g.setColor(new Color(255, 255, 255, 140));
        garis(g, x, y, w, h, .22, 0, .36, .34);
        garis(g, x, y, w, h, .78, 0, .64, .34);
        garis(g, x, y, w, h, .36, .34, .5, 1);
        garis(g, x, y, w, h, .64, .34, .5, 1);
        g.setColor(Tema.campur(base, Color.BLACK, .4));
        g.draw(atas);
        g.draw(bawah);
        g.setColor(new Color(255, 255, 255, 190));
        g.fill(poly(x, y, w, h, .27, .06, .42, .06, .35, .27, .25, .27));
    }

    private static void garis(Graphics2D g, double x, double y, double w, double h,
                              double x1, double y1, double x2, double y2) {
        g.draw(new java.awt.geom.Line2D.Double(x + x1 * w, y + y1 * h, x + x2 * w, y + y2 * h));
    }

    private static Path2D bintang(double cx, double cy, double r) {
        Path2D.Double p = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double rad = i % 2 == 0 ? r : r * .45;
            double a = -Math.PI / 2 + i * Math.PI / 5;
            double px = cx + rad * Math.cos(a);
            double py = cy + rad * Math.sin(a);
            if (i == 0) {
                p.moveTo(px, py);
            } else {
                p.lineTo(px, py);
            }
        }
        p.closePath();
        return p;
    }

    private static void tiket(Graphics2D g, double s, Color base) {
        double x0 = s * .04;
        double y0 = s * .2;
        double w = s * .92;
        double h = s * .6;
        double r = s * .1;
        Area a = new Area(new RoundRectangle2D.Double(x0, y0, w, h, s * .16, s * .16));
        a.subtract(new Area(new Ellipse2D.Double(x0 - r, y0 + h / 2 - r, 2 * r, 2 * r)));
        a.subtract(new Area(new Ellipse2D.Double(x0 + w - r, y0 + h / 2 - r, 2 * r, 2 * r)));
        g.setPaint(new GradientPaint(0f, (float) y0, Tema.campur(base, Color.WHITE, .3),
                0f, (float) (y0 + h), Tema.campur(base, Color.BLACK, .2)));
        g.fill(a);
        g.setStroke(new BasicStroke((float) Math.max(1, s / 45)));
        g.setColor(Tema.campur(base, Color.BLACK, .4));
        g.draw(a);
        g.setColor(Tema.EMAS);
        g.fill(bintang(s / 2, y0 + h / 2, s * .21));
        g.setColor(Tema.campur(Tema.EMAS, Color.BLACK, .35));
        g.draw(bintang(s / 2, y0 + h / 2, s * .21));
    }

    private static void kotak(Graphics2D g, double s, Color base) {
        g.setPaint(new GradientPaint(0f, (float) (s * .46), Tema.campur(base, Color.WHITE, .25),
                0f, (float) (s * .88), Tema.campur(base, Color.BLACK, .15)));
        g.fill(new RoundRectangle2D.Double(s * .12, s * .46, s * .76, s * .42, s * .06, s * .06));
        g.setColor(Tema.campur(base, Color.BLACK, .12));
        g.fill(new RoundRectangle2D.Double(s * .06, s * .32, s * .88, s * .17, s * .06, s * .06));
        g.setColor(Tema.EMAS);
        g.fill(new Rectangle2D.Double(s * .46, s * .32, s * .08, s * .56));
        g.fill(new Ellipse2D.Double(s * .28, s * .12, s * .22, s * .22));
        g.fill(new Ellipse2D.Double(s * .5, s * .12, s * .22, s * .22));
        g.setStroke(new BasicStroke((float) Math.max(1, s / 50)));
        g.setColor(Tema.campur(Tema.EMAS, Color.BLACK, .35));
        g.draw(new Ellipse2D.Double(s * .28, s * .12, s * .22, s * .22));
        g.draw(new Ellipse2D.Double(s * .5, s * .12, s * .22, s * .22));
    }

    private static void lencana(Graphics2D g, double s) {
        double d = s * .44;
        double x = s - d;
        g.setColor(Tema.MERAH);
        g.fill(new Ellipse2D.Double(x, 0, d, d));
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke((float) Math.max(1, s / 40)));
        g.draw(new Ellipse2D.Double(x, 0, d, d));
        g.setFont(Tema.font(Font.BOLD, Math.max(8, (int) Math.round(s * .21))));
        FontMetrics fm = g.getFontMetrics();
        g.drawString("2x", (float) (x + (d - fm.stringWidth("2x")) / 2),
                (float) (d / 2 + (fm.getAscent() - fm.getDescent()) / 2.0));
    }
}
