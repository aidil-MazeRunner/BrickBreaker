package BrickBreaker;

import java.awt.Color;
import java.awt.Graphics2D;

// Satu bola (bisa banyak sekaligus)
class Bola {

    double x, y, vx, vy;

    Bola(double x, double y, double vx, double vy) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
    }

    void gambar(Graphics2D g2) {
        double r = Konstanta.R;
        g2.setColor(new Color(255, 255, 255, 50));
        g2.fillOval((int) (x - r - 4), (int) (y - r - 4), (int) ((r + 4) * 2), (int) ((r + 4) * 2));
        g2.setColor(Color.WHITE);
        g2.fillOval((int) (x - r), (int) (y - r), (int) (r * 2), (int) (r * 2));
    }
}