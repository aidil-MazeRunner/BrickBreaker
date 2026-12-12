package BrickBreaker;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

// Satu balok: bentuk, jenis, warna, nyawa (jumlah pukulan), dan poin
//   N biasa (1 kali kena), K keras (2 kali), M emas (jatuh kapsul x2), T ungu (jatuh kapsul x3)
class Balok {

    final Rectangle2D.Double kotak;
    final char tipe;
    final Color warna;
    final int poin, hpMaks;
    int hp;

    Balok(double x, double y, char tipe, Color warnaBiasa) {
        this.kotak = new Rectangle2D.Double(x, y, Konstanta.LEBAR_BALOK, Konstanta.TINGGI_BALOK);
        this.tipe = tipe;
        switch (tipe) {
            case 'K':
                warna = new Color(138, 146, 168); poin = 30; hpMaks = 2; break;
            case 'M':
                warna = Konstanta.EMAS; poin = 20; hpMaks = 1; break;
            case 'T':
                warna = Konstanta.UNGU; poin = 30; hpMaks = 1; break;
            default:
                warna = warnaBiasa; poin = 10; hpMaks = 1;
        }
        this.hp = hpMaks;
    }

    // Balok yang menjatuhkan kapsul saat hancur
    boolean penjatuhItem() {
        return tipe == 'M' || tipe == 'T';
    }

    // Campur warna a dengan warna b sebanyak t (0 = a, 1 = b)
    static Color campur(Color a, Color b, double t) {
        int r = (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t);
        int g = (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl = (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t);
        return new Color(r, g, bl);
    }

    // ------------------------------------------------------------ gambar

    void gambar(Graphics2D g2) {
        double x = kotak.x, y = kotak.y, w = kotak.width, h = kotak.height;
        Color dasar = warna;
        if (tipe == 'K' && hp == 1) {
            dasar = campur(dasar, Color.BLACK, 0.30); // balok keras yang sudah retak jadi lebih gelap
        }

        // cahaya di sekeliling balok spesial
        if (penjatuhItem()) {
            for (int i = 3; i >= 1; i--) {
                g2.setColor(new Color(dasar.getRed(), dasar.getGreen(), dasar.getBlue(), 30));
                g2.fill(new RoundRectangle2D.Double(x - i * 2, y - i * 2, w + i * 4, h + i * 4, 12 + i * 2, 12 + i * 2));
            }
        }

        // bayangan
        g2.setColor(new Color(0, 0, 0, 85));
        g2.fill(new RoundRectangle2D.Double(x + 1, y + 3, w, h, 10, 10));

        // badan: gradasi dari terang (atas) ke gelap (bawah)
        RoundRectangle2D.Double badan = new RoundRectangle2D.Double(x, y, w, h, 10, 10);
        g2.setPaint(new GradientPaint((float) x, (float) y, campur(dasar, Color.WHITE, 0.35),
                (float) x, (float) (y + h), campur(dasar, Color.BLACK, 0.35)));
        g2.fill(badan);

        Shape klipLama = g2.getClip();
        g2.clip(badan);

        // kilap di separuh atas
        g2.setPaint(new GradientPaint((float) x, (float) y, new Color(255, 255, 255, 130),
                (float) x, (float) (y + h * 0.55), new Color(255, 255, 255, 8)));
        g2.fill(new Rectangle2D.Double(x, y, w, h * 0.55));
        // garis terang di tepi atas, garis gelap di tepi bawah (efek timbul)
        g2.setColor(new Color(255, 255, 255, 150));
        g2.fill(new Rectangle2D.Double(x, y, w, 1.5));
        g2.setColor(new Color(0, 0, 0, 85));
        g2.fill(new Rectangle2D.Double(x, y + h - 2.5, w, 2.5));

        switch (tipe) {
            case 'K': hiasKeras(g2, x, y, w, h); break;
            case 'M': hiasEmas(g2, x, y, w, h); break;
            case 'T': hiasUngu(g2, x, y, w, h); break;
            default: hiasBiasa(g2, x, y, w, h);
        }
        g2.setClip(klipLama);

        // tepi
        g2.setStroke(new BasicStroke(1.2f));
        g2.setColor(campur(dasar, Color.BLACK, 0.50));
        g2.draw(badan);
        g2.setStroke(new BasicStroke(1f));

        // tulisan x2 / x3
        if (penjatuhItem()) {
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            String teks = tipe == 'M' ? "x2" : "x3";
            g2.setColor(tipe == 'M' ? new Color(255, 245, 190, 170) : new Color(40, 10, 70, 150));
            Util.tulisDalam(g2, teks, new Rectangle2D.Double(x + 1, y + 1.5, w, h));
            g2.setColor(tipe == 'M' ? new Color(95, 55, 0) : Color.WHITE);
            Util.tulisDalam(g2, teks, kotak);
        }
    }

    // Balok biasa: bingkai tipis di dalam
    private void hiasBiasa(Graphics2D g2, double x, double y, double w, double h) {
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(new Color(255, 255, 255, 45));
        g2.draw(new RoundRectangle2D.Double(x + 2.5, y + 2.5, w - 5, h - 5, 7, 7));
    }

    // Balok keras: pelat logam bersekrup, retak setelah pukulan pertama
    private void hiasKeras(Graphics2D g2, double x, double y, double w, double h) {
        // goresan baja
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(new Color(255, 255, 255, 30));
        for (int i = 1; i <= 3; i++) {
            double ly = y + h * i / 4.0;
            g2.draw(new java.awt.geom.Line2D.Double(x + 4, ly, x + w - 4, ly));
        }
        // bingkai pelat
        g2.setColor(new Color(40, 44, 60, 140));
        g2.draw(new RoundRectangle2D.Double(x + 2.5, y + 2.5, w - 5, h - 5, 6, 6));
        // paku di empat sudut
        double[][] paku = {{x + 8, y + 7}, {x + w - 8, y + 7}, {x + 8, y + h - 7}, {x + w - 8, y + h - 7}};
        for (double[] p : paku) {
            g2.setColor(new Color(35, 38, 55, 220));
            g2.fill(new Ellipse2D.Double(p[0] - 2.6, p[1] - 2.6, 5.2, 5.2));
            g2.setColor(new Color(220, 225, 240, 200));
            g2.fill(new Ellipse2D.Double(p[0] - 1.5, p[1] - 1.6, 2.2, 2.2));
        }
        if (hp == 1) {
            Path2D.Double retak = new Path2D.Double();
            retak.moveTo(x + w * 0.42, y);
            retak.lineTo(x + w * 0.51, y + h * 0.30);
            retak.lineTo(x + w * 0.40, y + h * 0.52);
            retak.lineTo(x + w * 0.56, y + h * 0.76);
            retak.lineTo(x + w * 0.48, y + h);
            retak.moveTo(x + w * 0.51, y + h * 0.30);
            retak.lineTo(x + w * 0.66, y + h * 0.42);
            retak.lineTo(x + w * 0.74, y + h * 0.38);
            retak.moveTo(x + w * 0.40, y + h * 0.52);
            retak.lineTo(x + w * 0.27, y + h * 0.64);
            // sisi terang retakan, lalu garis gelapnya
            g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.translate(1, 1);
            g2.setColor(new Color(255, 255, 255, 90));
            g2.draw(retak);
            g2.translate(-1, -1);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(25, 25, 38, 230));
            g2.draw(retak);
            g2.setStroke(new BasicStroke(1f));
        }
    }

    // Balok emas: garis kilau miring dan kilatan bintang
    private void hiasEmas(Graphics2D g2, double x, double y, double w, double h) {
        Path2D.Double garis1 = new Path2D.Double();
        garis1.moveTo(x + w * 0.16, y + h);
        garis1.lineTo(x + w * 0.30, y + h);
        garis1.lineTo(x + w * 0.50, y);
        garis1.lineTo(x + w * 0.36, y);
        garis1.closePath();
        g2.setColor(new Color(255, 255, 255, 75));
        g2.fill(garis1);
        Path2D.Double garis2 = new Path2D.Double();
        garis2.moveTo(x + w * 0.34, y + h);
        garis2.lineTo(x + w * 0.39, y + h);
        garis2.lineTo(x + w * 0.59, y);
        garis2.lineTo(x + w * 0.54, y);
        garis2.closePath();
        g2.setColor(new Color(255, 255, 255, 55));
        g2.fill(garis2);
        kilatan(g2, x + w * 0.85, y + h * 0.30, 4.5);
    }

    // Balok ungu: seperti kristal dengan sisi-sisi bersegi
    private void hiasUngu(Graphics2D g2, double x, double y, double w, double h) {
        Path2D.Double terang = new Path2D.Double();
        terang.moveTo(x, y);
        terang.lineTo(x + w * 0.50, y);
        terang.lineTo(x + w * 0.26, y + h);
        terang.lineTo(x, y + h);
        terang.closePath();
        g2.setColor(new Color(255, 255, 255, 38));
        g2.fill(terang);
        Path2D.Double gelap = new Path2D.Double();
        gelap.moveTo(x + w, y);
        gelap.lineTo(x + w * 0.72, y);
        gelap.lineTo(x + w * 0.50, y + h);
        gelap.lineTo(x + w, y + h);
        gelap.closePath();
        g2.setColor(new Color(0, 0, 0, 38));
        g2.fill(gelap);
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(new Color(255, 255, 255, 60));
        g2.draw(new java.awt.geom.Line2D.Double(x + w * 0.50, y, x + w * 0.26, y + h));
        g2.draw(new java.awt.geom.Line2D.Double(x + w * 0.72, y, x + w * 0.50, y + h));
        kilatan(g2, x + w * 0.86, y + h * 0.30, 4);
    }

    // Kilatan kecil berbentuk bintang
    private void kilatan(Graphics2D g2, double cx, double cy, double r) {
        g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(255, 255, 255, 220));
        g2.draw(new java.awt.geom.Line2D.Double(cx - r, cy, cx + r, cy));
        g2.draw(new java.awt.geom.Line2D.Double(cx, cy - r, cx, cy + r));
        g2.setColor(new Color(255, 255, 255, 120));
        g2.draw(new java.awt.geom.Line2D.Double(cx - r * 0.55, cy - r * 0.55, cx + r * 0.55, cy + r * 0.55));
        g2.draw(new java.awt.geom.Line2D.Double(cx - r * 0.55, cy + r * 0.55, cx + r * 0.55, cy - r * 0.55));
        g2.setStroke(new BasicStroke(1f));
    }
}