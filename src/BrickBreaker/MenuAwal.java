package BrickBreaker;

import static BrickBreaker.Konstanta.*;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Tampilan awal: judul, tombol (Mulai Main, Cara Main, Keluar), dan layar bantuan
class MenuAwal {

    private static final String[] TEKS = {"MULAI MAIN", "CARA MAIN", "KELUAR"};

    private final Rectangle2D.Double[] tombol = new Rectangle2D.Double[TEKS.length];
    private final List<double[]> hiasan = new ArrayList<>(); // bola hiasan: x, y, vx, vy, radius, warna
    private final Runnable saatMulai;
    private int pilih;
    private boolean bantuan;

    MenuAwal(Runnable saatMulai) {
        this.saatMulai = saatMulai;
        Random acak = new Random();
        for (int i = 0; i < tombol.length; i++) {
            tombol[i] = new Rectangle2D.Double((LEBAR - 280) / 2.0, 300 + i * 70, 280, 52);
        }
        for (int i = 0; i < 16; i++) {
            double vx = (acak.nextDouble() - 0.5) * 2.4;
            double vy = (acak.nextDouble() - 0.5) * 2.4;
            if (Math.abs(vx) < 0.4) { vx = 0.8; }
            if (Math.abs(vy) < 0.4) { vy = -0.8; }
            hiasan.add(new double[] {
                acak.nextInt(LEBAR), acak.nextInt(TINGGI), vx, vy, 8 + acak.nextInt(22), acak.nextInt(WARNA.length)
            });
        }
    }

    // ------------------------------------------------------------ logika

    void perbarui() {
        for (double[] h : hiasan) {
            h[0] += h[2];
            h[1] += h[3];
            if (h[0] < h[4]) { h[0] = h[4]; h[2] = Math.abs(h[2]); }
            if (h[0] > LEBAR - h[4]) { h[0] = LEBAR - h[4]; h[2] = -Math.abs(h[2]); }
            if (h[1] < h[4]) { h[1] = h[4]; h[3] = Math.abs(h[3]); }
            if (h[1] > TINGGI - h[4]) { h[1] = TINGGI - h[4]; h[3] = -Math.abs(h[3]); }
        }
    }

    private void jalankan() {
        if (pilih == 0) {
            saatMulai.run();
        } else if (pilih == 1) {
            bantuan = true;
        } else {
            System.exit(0);
        }
    }

    void tekan(int kode) {
        if (bantuan) {
            bantuan = false;
            return;
        }
        if (kode == KeyEvent.VK_UP || kode == KeyEvent.VK_W) {
            pilih = (pilih + tombol.length - 1) % tombol.length;
        } else if (kode == KeyEvent.VK_DOWN || kode == KeyEvent.VK_S) {
            pilih = (pilih + 1) % tombol.length;
        } else if (kode == KeyEvent.VK_ENTER || kode == KeyEvent.VK_SPACE) {
            jalankan();
        }
    }

    void gerakMouse(int x, int y) {
        if (bantuan) {
            return;
        }
        for (int i = 0; i < tombol.length; i++) {
            if (tombol[i].contains(x, y)) {
                pilih = i;
            }
        }
    }

    void klik(int x, int y) {
        if (bantuan) {
            bantuan = false;
            return;
        }
        for (int i = 0; i < tombol.length; i++) {
            if (tombol[i].contains(x, y)) {
                pilih = i;
                jalankan();
                break;
            }
        }
    }

    // ------------------------------------------------------------ gambar

    void gambar(Graphics2D g2, int rekor) {
        gambarMenu(g2, rekor);
        if (bantuan) {
            gambarBantuan(g2);
        }
    }

    private void gambarMenu(Graphics2D g2, int rekor) {
        // bola hiasan yang melayang
        for (double[] h : hiasan) {
            Color w = WARNA[(int) h[5]];
            g2.setColor(new Color(w.getRed(), w.getGreen(), w.getBlue(), 70));
            int d = (int) (h[4] * 2);
            g2.fillOval((int) (h[0] - h[4]), (int) (h[1] - h[4]), d, d);
        }

        // judul
        g2.setFont(new Font("SansSerif", Font.BOLD, 72));
        g2.translate(4, 5);
        g2.setColor(new Color(0, 0, 0, 130));
        Util.tulisTengah(g2, "BRICK BREAKER", 150);
        g2.translate(-4, -5);
        g2.setPaint(new GradientPaint(0, 95, new Color(255, 225, 90), 0, 155, new Color(255, 100, 90)));
        Util.tulisTengah(g2, "BRICK BREAKER", 150);

        // deretan balok kecil di bawah judul
        double lebar = 60, jarak = 8;
        double x0 = (LEBAR - (10 * lebar + 9 * jarak)) / 2.0;
        for (int i = 0; i < 10; i++) {
            double x = x0 + i * (lebar + jarak);
            g2.setColor(WARNA[i % WARNA.length]);
            g2.fill(new RoundRectangle2D.Double(x, 185, lebar, 16, 8, 8));
            g2.setColor(new Color(255, 255, 255, 60));
            g2.fill(new RoundRectangle2D.Double(x, 185, lebar, 8, 8, 8));
        }

        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g2.setColor(new Color(200, 200, 225));
        Util.tulisTengah(g2, DataLevel.jumlah() + " level   |   balok keras   |   power-up bola x2 dan x3", 242);

        // tombol
        for (int i = 0; i < tombol.length; i++) {
            Rectangle2D.Double t = tombol[i];
            boolean aktif = (i == pilih);
            RoundRectangle2D.Double rr = new RoundRectangle2D.Double(t.x, t.y, t.width, t.height, 26, 26);
            if (aktif) {
                g2.setPaint(new GradientPaint(0, (float) t.y, new Color(90, 180, 255),
                        0, (float) (t.y + t.height), new Color(60, 110, 230)));
            } else {
                g2.setColor(new Color(255, 255, 255, 28));
            }
            g2.fill(rr);
            g2.setColor(aktif ? Color.WHITE : new Color(255, 255, 255, 90));
            g2.setStroke(new BasicStroke(aktif ? 2.5f : 1.5f));
            g2.draw(rr);
            g2.setStroke(new BasicStroke(1f));
            g2.setFont(new Font("SansSerif", Font.BOLD, 22));
            g2.setColor(aktif ? Color.WHITE : new Color(210, 210, 230));
            Util.tulisDalam(g2, TEKS[i], t);
        }

        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.setColor(new Color(240, 210, 60));
        Util.tulisTengah(g2, "Rekor: " + rekor, 542);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g2.setColor(new Color(170, 170, 190));
        Util.tulisTengah(g2, "Panah atas/bawah + Enter, atau klik tombol", 578);
    }

    private void gambarBantuan(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, LEBAR, TINGGI);
        RoundRectangle2D.Double panel = new RoundRectangle2D.Double(80, 50, 640, 500, 30, 30);
        g2.setColor(new Color(14, 14, 34, 240));
        g2.fill(panel);
        g2.setColor(new Color(255, 255, 255, 110));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(panel);
        g2.setStroke(new BasicStroke(1f));

        g2.setFont(new Font("SansSerif", Font.BOLD, 32));
        g2.setColor(Color.WHITE);
        Util.tulisTengah(g2, "CARA MAIN", 100);

        char[] jenis = {'N', 'K', 'M', 'T'};
        String[] judul = {"Balok biasa", "Balok keras (abu-abu)", "Balok x2 (emas)", "Balok x3 (ungu)"};
        String[] isi = {
            "Kena 1 kali langsung hancur",
            "Harus dihantam 2 kali (retak setelah pukulan pertama)",
            "Hancur jatuhkan kapsul x2: tangkap = jumlah bola jadi 2 kali lipat",
            "Hancur jatuhkan kapsul x3: tangkap = jumlah bola jadi 3 kali lipat"
        };
        for (int i = 0; i < jenis.length; i++) {
            double y = 128 + i * 58;
            new Balok(110, y, jenis[i], WARNA[3]).gambar(g2);
            g2.setFont(new Font("SansSerif", Font.BOLD, 17));
            g2.setColor(Color.WHITE);
            g2.drawString(judul[i], 205, (int) y + 14);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
            g2.setColor(new Color(185, 185, 210));
            g2.drawString(isi[i], 205, (int) y + 34);
        }

        g2.setFont(new Font("SansSerif", Font.PLAIN, 15));
        g2.setColor(new Color(220, 220, 240));
        Util.tulisTengah(g2, "Panah kiri/kanan atau A / D = gerakkan papan", 392);
        Util.tulisTengah(g2, "SPASI = luncurkan bola / lanjut ke level berikutnya", 418);
        Util.tulisTengah(g2, "R = mulai ulang   |   ESC = kembali ke menu", 444);
        Util.tulisTengah(g2, "Nyawa berkurang kalau SEMUA bola jatuh.", 470);
        Util.tulisTengah(g2, "Selesaikan " + DataLevel.jumlah() + " level untuk menang!", 494);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g2.setColor(new Color(240, 210, 60));
        Util.tulisTengah(g2, "Tekan tombol apa saja atau klik untuk kembali", 530);
    }
}