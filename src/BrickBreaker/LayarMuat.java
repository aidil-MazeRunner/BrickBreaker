package BrickBreaker;

import static BrickBreaker.Konstanta.*;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;

// Layar loading saat game dibuka: balok tersusun satu per satu, bilah kemajuan, dan tips.
// Tekan tombol apa saja atau klik untuk melewati.
class LayarMuat {

    private static final String[] TIPS = {
        "Tangkap kapsul x2 untuk melipatgandakan jumlah bola",
        "Balok keras abu-abu harus dihantam 2 kali",
        "Pantulkan bola dengan tepi papan untuk sudut yang lebih tajam",
        "Nyawa baru berkurang kalau SEMUA bola jatuh",
        "Kapsul x3 membuat setiap bola menjadi tiga"
    };

    private final long durasiMs;
    private final Runnable saatSelesai;
    private long mulaiNs;
    private boolean selesai;

    LayarMuat(long durasiMs, Runnable saatSelesai) {
        this.durasiMs = durasiMs;
        this.saatSelesai = saatSelesai;
    }

    void mulai() {
        mulaiNs = System.nanoTime();
        selesai = false;
    }

    private double waktuMs() {
        return (System.nanoTime() - mulaiNs) / 1_000_000.0;
    }

    void perbarui() {
        if (!selesai && waktuMs() >= durasiMs) {
            lewati();
        }
    }

    void lewati() {
        if (!selesai) {
            selesai = true;
            saatSelesai.run();
        }
    }

    // Kemajuan tidak lurus: sempat melambat di tengah supaya terasa seperti memuat sungguhan
    private double kemajuan(double t) {
        t = Math.max(0, Math.min(1, t));
        if (t < 0.30) { return t / 0.30 * 0.35; }
        if (t < 0.55) { return 0.35 + (t - 0.30) / 0.25 * 0.15; }
        if (t < 0.85) { return 0.50 + (t - 0.55) / 0.30 * 0.40; }
        return 0.90 + (t - 0.85) / 0.15 * 0.10;
    }

    void gambar(Graphics2D g2) {
        gambarPada(g2, waktuMs());
    }

    // Menggambar layar pada waktu tertentu (milidetik sejak mulai)
    void gambarPada(Graphics2D g2, double ms) {
        double p = kemajuan(ms / durasiMs);

        // judul
        g2.setFont(new Font("SansSerif", Font.BOLD, 64));
        g2.translate(4, 5);
        g2.setColor(new Color(0, 0, 0, 130));
        Util.tulisTengah(g2, "BRICK BREAKER", 130);
        g2.translate(-4, -5);
        g2.setPaint(new GradientPaint(0, 85, new Color(255, 225, 90), 0, 140, new Color(255, 100, 90)));
        Util.tulisTengah(g2, "BRICK BREAKER", 130);

        // baris balok: bayangan kosong dulu, lalu balok muncul satu per satu sesuai kemajuan
        double lebar = 70, jarak = 6;
        double x0 = (LEBAR - (10 * lebar + 9 * jarak)) / 2.0;
        g2.setStroke(new BasicStroke(1f));
        for (int i = 0; i < 10; i++) {
            g2.setColor(new Color(255, 255, 255, 28));
            g2.draw(new RoundRectangle2D.Double(x0 + i * (lebar + jarak), 180, lebar, 24, 10, 10));
        }
        int tampil = (int) Math.floor(p * 10 + 0.0001);
        for (int i = 0; i < tampil && i < 10; i++) {
            new Balok(x0 + i * (lebar + jarak), 180, 'N', WARNA[i % WARNA.length]).gambar(g2);
        }

        // lingkaran berputar
        double cx = LEBAR / 2.0, cy = 285;
        double sudut = -(ms * 0.45) % 360;
        g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(255, 255, 255, 40));
        g2.draw(new Arc2D.Double(cx - 20, cy - 20, 40, 40, 0, 360, Arc2D.OPEN));
        g2.setColor(new Color(90, 180, 255));
        g2.draw(new Arc2D.Double(cx - 20, cy - 20, 40, 40, sudut, 100, Arc2D.OPEN));
        g2.setColor(new Color(90, 180, 255, 130));
        g2.draw(new Arc2D.Double(cx - 20, cy - 20, 40, 40, sudut + 180, 60, Arc2D.OPEN));
        g2.setStroke(new BasicStroke(1f));

        // pesan tahap
        String pesan;
        if (p < 0.25) {
            pesan = "Menyiapkan papan dan bola...";
        } else if (p < 0.50) {
            pesan = "Menyusun balok...";
        } else if (p < 0.75) {
            pesan = "Memuat " + DataLevel.jumlah() + " level...";
        } else if (p < 0.97) {
            pesan = "Menyiapkan power-up x2 dan x3...";
        } else {
            pesan = "Siap!";
        }
        g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
        g2.setColor(new Color(215, 215, 235));
        Util.tulisTengah(g2, pesan, 356);

        // bilah kemajuan
        double bx = 150, by = 372, bl = 500, bt = 22;
        g2.setColor(new Color(255, 255, 255, 34));
        g2.fill(new RoundRectangle2D.Double(bx, by, bl, bt, bt, bt));
        g2.setColor(new Color(255, 255, 255, 90));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(new RoundRectangle2D.Double(bx, by, bl, bt, bt, bt));
        g2.setStroke(new BasicStroke(1f));
        if (p > 0) {
            double isi = Math.max(bt, bl * p);
            g2.setPaint(new GradientPaint((float) bx, 0, new Color(80, 170, 255),
                    (float) (bx + bl), 0, new Color(170, 110, 255)));
            g2.fill(new RoundRectangle2D.Double(bx, by, isi, bt, bt, bt));
            g2.setColor(new Color(255, 255, 255, 70));
            g2.fill(new RoundRectangle2D.Double(bx + 3, by + 2, isi - 6, bt * 0.38, bt, bt));
        }
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2.setColor(Color.WHITE);
        Util.tulisTengah(g2, (int) Math.round(p * 100) + "%", 432);

        // tips (berganti tiap 1,3 detik)
        g2.setFont(new Font("SansSerif", Font.ITALIC, 15));
        g2.setColor(new Color(240, 210, 60));
        Util.tulisTengah(g2, "Tips: " + TIPS[(int) (ms / 1300) % TIPS.length], 520);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g2.setColor(new Color(170, 170, 190));
        Util.tulisTengah(g2, "Tekan tombol apa saja untuk melewati", 572);
    }
}