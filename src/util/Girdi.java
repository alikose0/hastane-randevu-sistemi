package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import model.Randevu;

// Klavyeden veri okur, hatali girisi tekrar sorar.
public class Girdi {

    private static Scanner scanner = new Scanner(System.in);

    // Bos olmayan metin okur.
    public static String metinOku(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String giris = scanner.nextLine().trim();
            if (!giris.isEmpty()) {
                return giris;
            }
            KonsolRenkleri.hata("Bos birakilamaz!");
        }
    }

    // Ad soyadin bas harfini buyutur.
    public static String adOku(String mesaj) {
        return Formatlayici.adDuzelt(metinOku(mesaj));
    }

    // Telefondaki bosluk ve tireleri siler.
    public static String telefonOku(String mesaj) {
        return Formatlayici.telefonTemizle(metinOku(mesaj));
    }

    // Tam sayi okur.
    public static int intOku(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String giris = scanner.nextLine().trim();
            try {
                Integer sayi = Integer.valueOf(giris);
                return sayi; // Integer -> int (implicit donusum)
            } catch (NumberFormatException e) {
                KonsolRenkleri.hata("Lutfen tam sayi giriniz!");
            }
        }
    }

    // Ayni metot, min-max kontrolu ile (overload).
    public static int intOku(String mesaj, int min, int max) {
        int sayi;
        while (true) {
            sayi = intOku(mesaj);
            if (sayi < min || sayi > max) {
                KonsolRenkleri.hata(min + " ile " + max + " arasinda bir sayi giriniz!");
                continue;
            }
            break;
        }
        return sayi;
    }

    public static long longOku(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String giris = scanner.nextLine().trim();
            try {
                Long sayi = Long.valueOf(giris);
                return sayi;
            } catch (NumberFormatException e) {
                KonsolRenkleri.hata("Lutfen sayi giriniz!");
            }
        }
    }

    // Virgulu noktaya cevirerek ondalikli sayi okur.
    public static double doubleOku(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String giris = scanner.nextLine().trim().replace(',', '.');
            try {
                Double sayi = Double.valueOf(giris);
                return sayi;
            } catch (NumberFormatException e) {
                KonsolRenkleri.hata("Lutfen sayi giriniz!");
            }
        }
    }

    public static char cinsiyetOku() {
        while (true) {
            String giris = metinOku("Cinsiyet (E/K): ").toUpperCase();
            if (giris.equals("E") || giris.equals("K")) {
                return giris.charAt(0);
            }
            KonsolRenkleri.hata("E veya K yaziniz!");
        }
    }

    public static LocalDateTime tarihSaatOku(String mesaj) {
        while (true) {
            try {
                return LocalDateTime.parse(metinOku(mesaj), Randevu.FORMAT);
            } catch (DateTimeParseException e) {
                KonsolRenkleri.hata("Tarih gg.aa.yyyy ss:dd seklinde olmali (ornek: 05.01.2027 10:30)");
            }
        }
    }
}
