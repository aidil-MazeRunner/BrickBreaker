package BrickBreaker;

import java.awt.Color;

// Semua angka dan warna tetap yang dipakai bersama oleh kelas-kelas game
final class Konstanta {

    private Konstanta() { }

    static final int LEBAR = 800, TINGGI = 600;

    static final int KOLOM = 10;
    static final int LEBAR_BALOK = 70, TINGGI_BALOK = 24, JARAK = 6, ATAS_BALOK = 80;

    static final int PAPAN_Y = 550, LEBAR_PAPAN = 110, TINGGI_PAPAN = 14;
    static final double KECEPATAN_PAPAN = 10;

    static final double R = 8; // jari-jari bola
    static final double KECEPATAN_AWAL = 7; // piksel per langkah (60 langkah per detik)
    static final int NYAWA_AWAL = 3;
    static final int MAKS_BOLA = 24;

    static final double LEBAR_ITEM = 46, TINGGI_ITEM = 20, KECEPATAN_ITEM = 4;

    static final Color[] WARNA = {
        new Color(235, 70, 70), new Color(245, 150, 50), new Color(240, 210, 60),
        new Color(90, 200, 100), new Color(70, 160, 240)
    };
    static final Color EMAS = new Color(250, 195, 50);
    static final Color UNGU = new Color(175, 95, 235);
}