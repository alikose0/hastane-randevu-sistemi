package service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Doktor;
import model.Hasta;
import model.Randevu;
import util.Depo;

// Tum kayitlari tutan Singleton, programda tek nesne olur.
public class HastaneDeposu {

    private static HastaneDeposu instance;

    private Depo<Hasta> hastalar = new Depo<>();
    private Depo<Doktor> doktorlar = new Depo<>();
    // Hasta TC'sine gore randevu listesi (ic ice koleksiyon).
    private Map<Long, List<Randevu>> randevular = new HashMap<>();
    private YatakServisi yatakServisi = new YatakServisi();

    // Disaridan new ile olusturulamaz.
    private HastaneDeposu() {
    }

    // Nesne yoksa olusturur.
    public static synchronized HastaneDeposu getInstance() {
        if (instance == null) {
            instance = new HastaneDeposu();
        }
        return instance;
    }

    public Depo<Hasta> hastalar() {
        return hastalar;
    }

    public Depo<Doktor> doktorlar() {
        return doktorlar;
    }

    public YatakServisi getYatakServisi() {
        return yatakServisi;
    }

    // Sicil numarasina gore doktor bulur.
    public Doktor doktorBulSicil(int sicil) {
        for (Doktor d : doktorlar.tumunuGetir()) {
            if (d.getSicilNo() == sicil) {
                return d;
            }
        }
        return null;
    }

    // Randevuyu hastanin listesine ekler.
    public void randevuEkle(Randevu randevu) {
        List<Randevu> liste = randevular.get(randevu.getHastaTc());
        if (liste == null) {
            liste = new ArrayList<>();
            randevular.put(randevu.getHastaTc(), liste);
        }
        liste.add(randevu);
    }

    // Hastanin randevulari.
    public List<Randevu> hastaRandevulari(long tc) {
        List<Randevu> liste = randevular.get(tc);
        if (liste == null) {
            return new ArrayList<>();
        }
        return liste;
    }

    // Tum randevulari tek listede toplar.
    public List<Randevu> tumRandevular() {
        List<Randevu> hepsi = new ArrayList<>();
        for (List<Randevu> liste : randevular.values()) {
            hepsi.addAll(liste);
        }
        return hepsi;
    }

    public Map<Long, List<Randevu>> randevuHaritasi() {
        return randevular;
    }

    // Hastanin randevu kayitlarini siler.
    public void randevulariSil(long tc) {
        randevular.remove(tc);
    }
}
