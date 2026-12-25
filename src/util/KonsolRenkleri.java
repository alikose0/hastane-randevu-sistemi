package util;

// Renkli konsol yazisi icin ANSI kodlari, kalitim gerekmedigi icin final.
public final class KonsolRenkleri {

    public static final String SIFIRLA = "\u001B[0m";
    public static final String KIRMIZI = "\u001B[31m";
    public static final String YESIL = "\u001B[32m";
    public static final String MAVI = "\u001B[36m";

    // Nesne olusturulamasin diye private.
    private KonsolRenkleri() {
    }

    public static void hata(String mesaj) {
        System.out.println(KIRMIZI + "[HATA] " + mesaj + SIFIRLA);
    }

    public static void basari(String mesaj) {
        System.out.println(YESIL + mesaj + SIFIRLA);
    }

    public static void baslik(String mesaj) {
        System.out.println(MAVI + mesaj + SIFIRLA);
    }
}
