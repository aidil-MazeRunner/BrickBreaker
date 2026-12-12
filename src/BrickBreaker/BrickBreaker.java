package BrickBreaker;

import static BrickBreaker.Konstanta.*;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

// [Atribusi AI] Dibuat dengan bantuan Claude (Anthropic): game Brick Breaker dengan Java Swing
// tanpa gambar atau pustaka tambahan. Fitur: menu awal, 5 level, balok keras (2 kali kena),
// balok power-up (kapsul x2 dan x3 melipatgandakan jumlah bola), skor, rekor, dan nyawa.
//
// File yang dipakai (semua di package BrickBreaker):
//   BrickBreaker.java  alur game, gerak bola, input, gambar layar permainan (file ini)
//   MenuAwal.java      tampilan awal dan layar bantuan
//   Balok.java         satu balok (biasa, keras, emas, ungu)
//   Bola.java          satu bola
//   ItemPowerUp.java   kapsul x2 / x3 yang jatuh
//   DataLevel.java     pola semua level
//   Konstanta.java     angka dan warna tetap
//   Util.java          fungsi bantu menulis teks
public class BrickBreaker extends JPanel implements ActionListener, KeyListener {

    static final int MENU = 0, SIAP = 1, MAIN = 2, LEVEL_SELESAI = 3, MENANG = 4, KALAH = 5, LOADING = 6;

    // Fisika selalu jalan 60 langkah per detik, apa pun kecepatan timer di komputer
    static final long LANGKAH_NS = 1_000_000_000L / 60;

    private final Timer timer = new Timer(8, this);
    private final Random acak = new Random();
    private final List<Balok> balok = new ArrayList<>();
    private final List<Bola> bola = new ArrayList<>();
    private final List<ItemPowerUp> item = new ArrayList<>();
    private final MenuAwal menu = new MenuAwal(this::mulaiGame);
    private final LayarMuat muat;

    private long terakhir, akumulator;
    private boolean kiri, kanan;
    private double papanX;
    private double kecepatan, kecepatanAwal, kecepatanMaks;
    private int status, nyawa, skor, rekor, level;

    public BrickBreaker() {
        setPreferredSize(new Dimension(LEBAR, TINGGI));
        setFocusable(true);
        addKeyListener(this);

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (status == MENU) {
                    menu.gerakMouse(logisX(e), logisY(e));
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (status == LOADING) {
                    muat.lewati();
                } else if (status == MENU) {
                    menu.klik(logisX(e), logisY(e));
                }
            }
        });

        papanX = (LEBAR - LEBAR_PAPAN) / 2.0;
        muat = new LayarMuat(2600, this::keMenu);
        status = LOADING;
        muat.mulai();
        terakhir = System.nanoTime();
        timer.start();
    }

    // ------------------------------------------------------------ alur game

    private void keMenu() {
        kiri = false;
        kanan = false;
        status = MENU;
    }

    private void mulaiGame() {
        kiri = false;
        kanan = false;
        skor = 0;
        nyawa = NYAWA_AWAL;
        level = 1;
        mulaiLevel();
    }

    private void levelBerikut() {
        level++;
        mulaiLevel();
    }

    private void mulaiLevel() {
        balok.clear();
        String[] pola = DataLevel.POLA[level - 1];
        double x0 = (LEBAR - (KOLOM * LEBAR_BALOK + (KOLOM - 1) * JARAK)) / 2.0;
        for (int r = 0; r < pola.length; r++) {
            for (int c = 0; c < KOLOM; c++) {
                char t = pola[r].charAt(c);
                if (t == '.') {
                    continue;
                }
                double x = x0 + c * (LEBAR_BALOK + JARAK);
                double y = ATAS_BALOK + r * (TINGGI_BALOK + JARAK);
                balok.add(new Balok(x, y, t, WARNA[r % WARNA.length]));
            }
        }
        papanX = (LEBAR - LEBAR_PAPAN) / 2.0;
        kecepatanAwal = KECEPATAN_AWAL + (level - 1) * 0.4;
        kecepatanMaks = Math.min(14, kecepatanAwal + 4.5);
        siapkanBola();
    }

    // Satu bola menempel di papan sampai pemain menekan Spasi
    private void siapkanBola() {
        bola.clear();
        item.clear();
        status = SIAP;
        kecepatan = kecepatanAwal;
        bola.add(new Bola(0, 0, 0, 0));
        letakkanBolaDiPapan();
    }

    private void letakkanBolaDiPapan() {
        Bola b = bola.get(0);
        b.x = papanX + LEBAR_PAPAN / 2.0;
        b.y = PAPAN_Y - R - 1;
    }

    private void luncurkan() {
        Bola b = bola.get(0);
        double sudut = Math.toRadians((acak.nextBoolean() ? 1 : -1) * (15 + acak.nextInt(26)));
        b.vx = kecepatan * Math.sin(sudut);
        b.vy = -kecepatan * Math.cos(sudut);
        status = MAIN;
    }

    // ----------------------------------------------------------- pembaruan

    @Override
    public void actionPerformed(ActionEvent e) {
        // langkah waktu tetap: kalau timer telat, fisika mengejar supaya kecepatan game tidak berubah
        long sekarang = System.nanoTime();
        akumulator += Math.min(sekarang - terakhir, 100_000_000L);
        terakhir = sekarang;
        while (akumulator >= LANGKAH_NS) {
            perbarui();
            akumulator -= LANGKAH_NS;
        }
        repaint();
    }

    private void perbarui() {
        if (status == LOADING) {
            muat.perbarui();
            return;
        }
        if (status == MENU) {
            menu.perbarui();
            return;
        }
        if (status == MENANG || status == KALAH || status == LEVEL_SELESAI) {
            return;
        }
        if (kiri) { papanX -= KECEPATAN_PAPAN; }
        if (kanan) { papanX += KECEPATAN_PAPAN; }
        papanX = Math.max(0, Math.min(LEBAR - LEBAR_PAPAN, papanX));

        if (status == SIAP) {
            letakkanBolaDiPapan();
            return;
        }
        gerakSemuaBola();
        if (status == MAIN) {
            gerakItem();
        }
    }

    // Apakah bola (lingkaran) menyentuh persegi panjang ini
    private boolean bolaMenyentuh(Bola b, double x, double y, double w, double h) {
        double tx = Math.max(x, Math.min(b.x, x + w));
        double ty = Math.max(y, Math.min(b.y, y + h));
        double dx = b.x - tx, dy = b.y - ty;
        return dx * dx + dy * dy <= R * R;
    }

    // Nyawa berkurang hanya kalau SEMUA bola sudah jatuh
    private void gerakSemuaBola() {
        for (int i = bola.size() - 1; i >= 0; i--) {
            if (gerakBola(bola.get(i))) {
                bola.remove(i);
            }
            if (status != MAIN) {
                return; // level selesai di tengah langkah
            }
        }
        if (bola.isEmpty()) {
            nyawa--;
            if (nyawa <= 0) {
                status = KALAH;
            } else {
                siapkanBola();
            }
        }
    }

    // Menggerakkan satu bola. Mengembalikan true kalau bola jatuh keluar layar.
    private boolean gerakBola(Bola b) {
        b.x += b.vx;
        b.y += b.vy;

        // dinding kiri, kanan, atas
        if (b.x - R < 0) { b.x = R; b.vx = Math.abs(b.vx); }
        if (b.x + R > LEBAR) { b.x = LEBAR - R; b.vx = -Math.abs(b.vx); }
        if (b.y - R < 0) { b.y = R; b.vy = Math.abs(b.vy); }

        // papan: sudut pantul tergantung bagian papan yang terkena, bola makin cepat
        if (b.vy > 0 && b.y <= PAPAN_Y + TINGGI_PAPAN / 2.0
                && bolaMenyentuh(b, papanX, PAPAN_Y, LEBAR_PAPAN, TINGGI_PAPAN)) {
            double relatif = (b.x - (papanX + LEBAR_PAPAN / 2.0)) / (LEBAR_PAPAN / 2.0);
            relatif = Math.max(-1, Math.min(1, relatif));
            double sudut = Math.toRadians(relatif * 60);
            kecepatan = Math.min(kecepatanMaks, kecepatan + 0.25);
            b.vx = kecepatan * Math.sin(sudut);
            b.vy = -kecepatan * Math.cos(sudut);
            b.y = PAPAN_Y - R - 1;
        }

        // balok: satu balok per langkah supaya pantulan tidak ganda
        for (int i = 0; i < balok.size(); i++) {
            Balok k = balok.get(i);
            if (bolaMenyentuh(b, k.kotak.x, k.kotak.y, k.kotak.width, k.kotak.height)) {
                pantulBalok(b, k.kotak);
                k.hp--;
                if (k.hp > 0) {
                    skor += 5; // balok keras baru retak
                } else {
                    skor += k.poin;
                    if (k.penjatuhItem()) {
                        item.add(new ItemPowerUp(k.kotak.getCenterX(), k.kotak.getCenterY(), k.tipe));
                    }
                    balok.remove(i);
                    if (balok.isEmpty()) {
                        status = (level >= DataLevel.jumlah()) ? MENANG : LEVEL_SELESAI;
                    }
                }
                rekor = Math.max(rekor, skor);
                break;
            }
        }
        if (status != MAIN) {
            return false;
        }

        return b.y - R > TINGGI;
    }

    // Pantul ke arah sisi yang paling sedikit tertembus
    private void pantulBalok(Bola b, Rectangle2D.Double k) {
        double dariKiri = (b.x + R) - k.x;
        double dariKanan = (k.x + k.width) - (b.x - R);
        double dariAtas = (b.y + R) - k.y;
        double dariBawah = (k.y + k.height) - (b.y - R);
        double tembusX = Math.min(dariKiri, dariKanan);
        double tembusY = Math.min(dariAtas, dariBawah);
        if (tembusX < tembusY) {
            b.vx = dariKiri < dariKanan ? -Math.abs(b.vx) : Math.abs(b.vx);
        } else {
            b.vy = dariAtas < dariBawah ? -Math.abs(b.vy) : Math.abs(b.vy);
        }
    }

    // ------------------------------------------------------------ power-up

    private void gerakItem() {
        for (int i = item.size() - 1; i >= 0; i--) {
            ItemPowerUp it = item.get(i);
            it.y += KECEPATAN_ITEM;
            if (it.kenaPapan(papanX)) {
                gandakan(it.tipe == 'M' ? 2 : 3);
                skor += 50;
                rekor = Math.max(rekor, skor);
                item.remove(i);
            } else if (it.luarLayar()) {
                item.remove(i);
            }
        }
    }

    // Kalikan jumlah bola: setiap bola yang ada diberi (faktor - 1) salinan yang arahnya dibelokkan.
    // x2 -> jumlah bola jadi 2 kali lipat, x3 -> 3 kali lipat. Dibatasi sampai MAKS_BOLA.
    private void gandakan(int faktor) {
        List<Bola> awal = new ArrayList<>(bola);
        for (Bola b : awal) {
            for (int s = 1; s < faktor; s++) {
                if (bola.size() >= MAKS_BOLA) {
                    return;
                }
                // x2: satu salinan ke salah satu sisi. x3: dua salinan, kiri dan kanan.
                double a = (faktor == 2) ? (acak.nextBoolean() ? 0.35 : -0.35) : (s == 1 ? -0.4 : 0.4);
                double c = Math.cos(a), sn = Math.sin(a);
                bola.add(new Bola(b.x, b.y, b.vx * c - b.vy * sn, b.vx * sn + b.vy * c));
            }
        }
    }

    // ------------------------------------------------------------ gambar

    // Area permainan berukuran tetap 800x600 (LEBAR x TINGGI), lalu diskalakan agar pas di jendela
    // dengan perbandingan tetap dan diletakkan di tengah.
    private double skala() {
        return Math.min(getWidth() / (double) LEBAR, getHeight() / (double) TINGGI);
    }

    private double geserX() {
        return (getWidth() - LEBAR * skala()) / 2;
    }

    private double geserY() {
        return (getHeight() - TINGGI * skala()) / 2;
    }

    // Posisi mouse di layar -> posisi di area permainan 800x600
    private int logisX(MouseEvent e) {
        double s = skala();
        return s > 0 ? (int) ((e.getX() - geserX()) / s) : -1;
    }

    private int logisY(MouseEvent e) {
        double s = skala();
        return s > 0 ? (int) ((e.getY() - geserY()) / s) : -1;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // latar mengisi seluruh jendela (termasuk pinggirnya kalau bentuk jendela beda dari 4:3)
        g2.setPaint(new GradientPaint(0, 0, new Color(18, 18, 38), 0, getHeight(), new Color(40, 22, 62)));
        g2.fillRect(0, 0, getWidth(), getHeight());

        double s = skala();
        g2.translate(geserX(), geserY());
        g2.scale(s, s);
        g2.setColor(new Color(255, 255, 255, 30));
        g2.drawRect(0, 0, LEBAR - 1, TINGGI - 1);
        g2.clipRect(0, 0, LEBAR, TINGGI);

        if (status == LOADING) {
            muat.gambar(g2);
        } else if (status == MENU) {
            menu.gambar(g2, rekor);
        } else {
            gambarGame(g2);
        }
    }

    private void gambarGame(Graphics2D g2) {
        for (Balok b : balok) {
            b.gambar(g2);
        }
        for (ItemPowerUp it : item) {
            it.gambar(g2);
        }

        // papan
        g2.setColor(new Color(80, 170, 255));
        g2.fill(new RoundRectangle2D.Double(papanX, PAPAN_Y, LEBAR_PAPAN, TINGGI_PAPAN, 10, 10));
        g2.setColor(new Color(255, 255, 255, 70));
        g2.fill(new RoundRectangle2D.Double(papanX, PAPAN_Y, LEBAR_PAPAN, TINGGI_PAPAN / 2.0, 10, 10));

        for (Bola b : bola) {
            b.gambar(g2);
        }

        gambarInfo(g2);

        if (status == SIAP) {
            g2.setFont(new Font("SansSerif", Font.BOLD, 40));
            g2.setColor(new Color(255, 255, 255, 90));
            Util.tulisTengah(g2, "LEVEL " + level, 360);
            g2.setFont(new Font("SansSerif", Font.BOLD, 20));
            g2.setColor(Color.WHITE);
            Util.tulisTengah(g2, "Tekan SPASI untuk meluncurkan bola", 400);
        }
        if (status == LEVEL_SELESAI || status == MENANG || status == KALAH) {
            g2.setColor(new Color(0, 0, 0, 175));
            g2.fillRect(0, TINGGI / 2 - 80, LEBAR, 160);
            g2.setFont(new Font("SansSerif", Font.BOLD, 46));
            if (status == KALAH) {
                g2.setColor(Color.RED);
                Util.tulisTengah(g2, "GAME OVER", TINGGI / 2 - 8);
            } else if (status == MENANG) {
                g2.setColor(Color.GREEN);
                Util.tulisTengah(g2, "KAMU MENANG!", TINGGI / 2 - 8);
            } else {
                g2.setColor(Color.GREEN);
                Util.tulisTengah(g2, "LEVEL " + level + " SELESAI!", TINGGI / 2 - 8);
            }
            g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
            g2.setColor(Color.WHITE);
            if (status == LEVEL_SELESAI) {
                Util.tulisTengah(g2, "Skor: " + skor + "   |   Rekor: " + rekor, TINGGI / 2 + 34);
                Util.tulisTengah(g2, "Tekan SPASI untuk lanjut ke level " + (level + 1), TINGGI / 2 + 62);
            } else {
                String capai = status == MENANG ? "Semua level selesai" : "Sampai level " + level;
                Util.tulisTengah(g2, capai + "   |   Skor akhir: " + skor + "   |   Rekor: " + rekor,
                        TINGGI / 2 + 34);
                Util.tulisTengah(g2, "R = main lagi   |   ESC = menu", TINGGI / 2 + 62);
            }
        }
    }

    private void gambarInfo(Graphics2D g2) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        g2.setColor(Color.WHITE);
        g2.drawString("Skor: " + skor, 24, 36);
        Util.tulisTengah(g2, "Level " + level + " / " + DataLevel.jumlah(), 36);
        g2.drawString("Nyawa:", LEBAR - 180, 36);
        for (int i = 0; i < NYAWA_AWAL; i++) {
            int x = LEBAR - 100 + i * 26;
            if (i < nyawa) {
                g2.setColor(new Color(235, 70, 90));
                g2.fillOval(x, 22, 16, 16);
            } else {
                g2.setColor(new Color(120, 120, 140));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(x, 22, 16, 16);
                g2.setStroke(new BasicStroke(1f));
            }
        }
        g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g2.setColor(new Color(240, 210, 60));
        g2.drawString("Rekor: " + rekor, 24, 58);
        if (bola.size() > 1) {
            g2.setColor(new Color(255, 255, 255, 200));
            g2.drawString("Bola: " + bola.size(), LEBAR - 180, 58);
        }
        g2.setColor(new Color(170, 170, 190));
        Util.tulisTengah(g2, "Panah kiri/kanan atau A/D = gerak   |   Spasi = luncur   |   R = ulang   |   Esc = menu",
                TINGGI - 8);
    }

    // ------------------------------------------------------------ masukan

    @Override
    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();

        if (status == LOADING) {
            muat.lewati();
            return;
        }
        if (status == MENU) {
            menu.tekan(k);
            return;
        }

        if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) {
            kiri = true;
        } else if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) {
            kanan = true;
        } else if (k == KeyEvent.VK_SPACE) {
            if (status == SIAP) {
                luncurkan();
            } else if (status == LEVEL_SELESAI) {
                levelBerikut();
            }
        } else if (k == KeyEvent.VK_ENTER) {
            if (status == LEVEL_SELESAI) {
                levelBerikut();
            } else if (status == MENANG || status == KALAH) {
                keMenu();
            }
        } else if (k == KeyEvent.VK_R) {
            mulaiGame();
        } else if (k == KeyEvent.VK_ESCAPE) {
            keMenu();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) {
            kiri = false;
        } else if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) {
            kanan = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Brick Breaker");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            BrickBreaker game = new BrickBreaker();
            f.add(game);
            f.pack();
            f.setMinimumSize(new Dimension(480, 360));
            f.setResizable(true);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
            game.requestFocusInWindow();
        });
    }
}