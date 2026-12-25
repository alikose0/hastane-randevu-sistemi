package util;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.Kisi;
import model.TibbiIslem;

// Hasta ve doktor icin generic depo, sadece Kisi turleri girebilir.
public class Depo<T extends Kisi> {

    private List<T> liste = new ArrayList<>();
    // Ayni TC'li kisiyi engellemek icin HashSet de tutulur.
    private Set<T> kume = new HashSet<>();

    // Ayni kisi varsa eklemez.
    public boolean ekle(T eleman) {
        if (!kume.add(eleman)) {
            return false;
        }
        liste.add(eleman);
        return true;
    }

    // TC'ye gore siler.
    public boolean sil(long tc) {
        T bulunan = bul(tc);
        if (bulunan == null) {
            return false;
        }
        liste.remove(bulunan);
        kume.remove(bulunan);
        return true;
    }

    // TC'ye gore arar.
    public T bul(long tc) {
        for (T eleman : liste) {
            if (eleman.getTcNo() == tc) {
                return eleman;
            }
        }
        return null;
    }

    // Listedeki kaydi yenisiyle degistirir.
    public boolean guncelle(long tc, T yeni) {
        int sira = -1;
        for (int i = 0; i < liste.size(); i++) {
            if (liste.get(i).getTcNo() == tc) {
                sira = i;
                break;
            }
        }
        if (sira == -1) {
            return false;
        }
        kume.remove(liste.get(sira));
        liste.set(sira, yeni);
        kume.add(yeni);
        return true;
    }

    // Kopyasini verir, liste disaridan bozulmasin.
    public List<T> tumunuGetir() {
        return new ArrayList<>(liste);
    }

    // Listeyi numarali yazar (generic metot).
    public static <E> void listele(List<E> liste) {
        if (liste.isEmpty()) {
            System.out.println("(kayit yok)");
            return;
        }
        int sira = 1;
        for (E eleman : liste) {
            System.out.println(sira + ") " + eleman);
            sira++;
        }
    }

    // Dizi icin ayni isimde metot (overload).
    public static <E> void listele(E[] dizi) {
        for (int i = 0; i < dizi.length; i++) {
            System.out.println((i + 1) + ") " + dizi[i]);
        }
    }

    // TibbiIslem'den turemis herhangi bir listenin toplam ucreti (wildcard).
    public static double toplamUcret(List<? extends TibbiIslem> liste) {
        double toplam = 0;
        for (TibbiIslem islem : liste) {
            toplam += islem.ucretHesapla();
        }
        return toplam;
    }
}
