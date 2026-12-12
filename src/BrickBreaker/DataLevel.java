package BrickBreaker;

// Pola semua level. Setiap huruf = satu balok (10 kolom per baris):
//   .  kosong
//   N  balok biasa (1 kali kena)
//   K  balok keras (2 kali kena)
//   M  balok emas: kalau hancur jatuh kapsul x2 (jumlah bola jadi 2 kali lipat)
//   T  balok ungu: kalau hancur jatuh kapsul x3 (jumlah bola jadi 3 kali lipat)
// Mau tambah level? Cukup tambah satu blok di POLA.
final class DataLevel {

    private DataLevel() { }

    static final String[][] POLA = {
        { // level 1
            "NNNNNNNNNN",
            "NNNNNNNNNN",
            "NNMNNNNMNN",
            "NNNNNNNNNN"
        },
        { // level 2
            "NNNNNNNNNN",
            "NKNNNNNNKN",
            "NNNMNNTNNN",
            "NKNNNNNNKN",
            "NNNNNNNNNN"
        },
        { // level 3
            "KKKKKKKKKK",
            "NNNMNNMNNN",
            ".NNNNNNNN.",
            "..NNKKNN..",
            "...NNNN...",
            "....TT...."
        },
        { // level 4
            "KNKNKNKNKN",
            "NKNKNKNKNK",
            "KNKTKNKMKN",
            "NKNKNKNKNK",
            "KNKNKNKNKN"
        },
        { // level 5
            "KKKKKKKKKK",
            "KMNNNNNNTK",
            "KNKKKKKKNK",
            "KNKTNNMKNK",
            "KNKKKKKKNK",
            "KNNNNNNNNK",
            "KKKKKKKKKK"
        }
    };

    static int jumlah() {
        return POLA.length;
    }
}