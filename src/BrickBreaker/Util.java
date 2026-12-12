package BrickBreaker;

import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

// Fungsi bantu untuk menulis teks
final class Util {

    private Util() { }

    // Tulis teks di tengah layar secara horizontal
    static void tulisTengah(Graphics2D g2, String teks, int y) {
        g2.drawString(teks, Konstanta.LEBAR / 2 - g2.getFontMetrics().stringWidth(teks) / 2, y);
    }

    // Tulis teks tepat di tengah sebuah persegi panjang
    static void tulisDalam(Graphics2D g2, String teks, Rectangle2D r) {
        FontMetrics fm = g2.getFontMetrics();
        int x = (int) (r.getX() + (r.getWidth() - fm.stringWidth(teks)) / 2);
        int y = (int) (r.getY() + (r.getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.drawString(teks, x, y);
    }
}