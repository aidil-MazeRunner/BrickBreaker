package BrickBreaker;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

// Kapsul power-up yang jatuh dari balok emas (x2) atau balok ungu (x3)
class ItemPowerUp {

    double x, y;
    final char tipe; // 'M' = x2, 'T' = x3

    ItemPowerUp(double x, double y, char tipe) {
        this.x = x;
        this.y = y;
        this.tipe = tipe;
    }

    // Apakah kapsul menyentuh papan
    boolean kenaPapan(double papanX) {
        return x + Konstanta.LEBAR_ITEM / 2 > papanX
                && x - Konstanta.LEBAR_ITEM / 2 < papanX + Konstanta.LEBAR_PAPAN
                && y + Konstanta.TINGGI_ITEM / 2 > Konstanta.PAPAN_Y
                && y - Konstanta.TINGGI_ITEM / 2 < Konstanta.PAPAN_Y + Konstanta.TINGGI_PAPAN;
    }

    boolean luarLayar() {
        return y - Konstanta.TINGGI_ITEM / 2 > Konstanta.TINGGI;
    }

    void gambar(Graphics2D g2) {
        double lebar = Konstanta.LEBAR_ITEM, tinggi = Konstanta.TINGGI_ITEM;
        double kx = x - lebar / 2, ky = y - tinggi / 2;
        Color w = tipe == 'M' ? Konstanta.EMAS : Konstanta.UNGU;

        // cahaya
        for (int i = 3; i >= 1; i--) {
            g2.setColor(new Color(w.getRed(), w.getGreen(), w.getBlue(), 32));
            g2.fill(new RoundRectangle2D.Double(kx - i * 2, ky - i * 2, lebar + i * 4, tinggi + i * 4,
                    tinggi + i * 4, tinggi + i * 4));
        }
        // badan kapsul
        RoundRectangle2D.Double badan = new RoundRectangle2D.Double(kx, ky, lebar, tinggi, tinggi, tinggi);
        g2.setPaint(new GradientPaint((float) kx, (float) ky, Balok.campur(w, Color.WHITE, 0.35),
                (float) kx, (float) (ky + tinggi), Balok.campur(w, Color.BLACK, 0.30)));
        g2.fill(badan);
        // kilap
        g2.setColor(new Color(255, 255, 255, 110));
        g2.fill(new RoundRectangle2D.Double(kx + 5, ky + 2, lebar - 10, tinggi * 0.38, tinggi * 0.38, tinggi * 0.38));
        // tepi
        g2.setStroke(new BasicStroke(1.5f));
        g2.setColor(Color.WHITE);
        g2.draw(badan);
        g2.setStroke(new BasicStroke(1f));

        // tulisan
        String teks = tipe == 'M' ? "x2" : "x3";
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        Rectangle2D.Double kotak = new Rectangle2D.Double(kx, ky, lebar, tinggi);
        g2.setColor(tipe == 'M' ? new Color(255, 245, 190, 170) : new Color(40, 10, 70, 150));
        Util.tulisDalam(g2, teks, new Rectangle2D.Double(kx + 1, ky + 1.5, lebar, tinggi));
        g2.setColor(tipe == 'M' ? new Color(95, 55, 0) : Color.WHITE);
        Util.tulisDalam(g2, teks, kotak);
    }
}