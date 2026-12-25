package service;

import arayuz.Faturalandirilabilir;
import arayuz.RandevuAlinabilir;
import exception.GecersizVeriException;
import exception.YatakDoluException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import model.Ameliyat;
import model.Brans;
import model.Doktor;
import model.Hasta;
import model.Muayene;
import model.Randevu;
import model.TibbiIslem;
import model.YatanHasta;

// Hasta, doktor, randevu, islem ve fatura islemleri.
public class HastaneServisi {

    private HastaneDeposu depo = HastaneDeposu.getInstance();

    // Hastayi ekler, ayni TC varsa hata verir.
    public void hastaEkle(Hasta hasta) {
        if (!depo.hastalar().ekle(hasta)) {
            throw new GecersizVeriException("Bu TC ile kayitli hasta zaten var: " + hasta.getTcNo());
        }
    }

    // Yatak ayirip hastayi kaydeder, kayit olmazsa yatagi birakir.
    public YatanHasta yatanHastaKaydet(long tc, String ad, String soyad, int yas, char cinsiyet,
                                       int servisNo) throws YatakDoluException {
        if (depo.hastalar().bul(tc) != null) {
            throw new GecersizVeriException("Bu TC ile kayitli hasta zaten var: " + tc);
        }
        YatakServisi yatakServisi = depo.getYatakServisi();
        short yatakNo = yatakServisi.yatakAyir(servisNo);
        try {
            YatanHasta hasta = new YatanHasta(tc, ad, soyad, yas, cinsiyet, servisNo, yatakNo);
            hastaEkle(hasta);
            return hasta;
        } catch (GecersizVeriException e) {
            yatakServisi.yatakBosalt(servisNo, yatakNo);
            throw e;
        }
    }

    // Hastayi siler, yatagini ve randevularini bosaltir.
    public boolean hastaSil(long tc) {
        Hasta hasta = depo.hastalar().bul(tc);
        if (hasta == null) {
            return false;
        }
        if (hasta instanceof YatanHasta) {
            YatanHasta yatan = (YatanHasta) hasta;
            if (!yatan.taburcuMu()) {
                depo.getYatakServisi().yatakBosalt(yatan.getServisNo(), yatan.getYatakNo());
            }
        }
        for (Randevu r : depo.hastaRandevulari(tc)) {
            Doktor doktor = depo.doktorBulSicil(r.getDoktorSicil());
            if (!r.isIptal() && doktor != null) {
                doktor.randevuIptal(r.getTarihSaat());
            }
        }
        depo.randevulariSil(tc);
        return depo.hastalar().sil(tc);
    }

    // Hastayi listede yeniler.
    public void hastaGuncelle(Hasta hasta) {
        depo.hastalar().guncelle(hasta.getTcNo(), hasta);
    }

    // Taburcu eder ve yatagi bosaltir.
    public void taburcuEt(YatanHasta hasta) {
        if (hasta.taburcuMu()) {
            throw new GecersizVeriException("Hasta zaten taburcu edilmis");
        }
        hasta.setTaburcuTarihi(LocalDate.now());
        depo.getYatakServisi().yatakBosalt(hasta.getServisNo(), hasta.getYatakNo());
    }

    public Hasta hastaBul(long tc) {
        return depo.hastalar().bul(tc);
    }

    public List<Hasta> tumHastalar() {
        return depo.hastalar().tumunuGetir();
    }

    public void doktorEkle(Doktor doktor) {
        if (!depo.doktorlar().ekle(doktor)) {
            throw new GecersizVeriException("Bu TC ile kayitli doktor zaten var: " + doktor.getTcNo());
        }
    }

    public List<Doktor> tumDoktorlar() {
        return depo.doktorlar().tumunuGetir();
    }

    // Bransa gore doktorlari Stream ile filtreler.
    public List<Doktor> bransaGoreListele(Brans brans) {
        return depo.doktorlar().tumunuGetir().stream()
                .filter(d -> d.getBrans() == brans)
                .collect(Collectors.toList());
    }

    // Doktorlari ada gore siralar (anonim Comparator).
    public List<Doktor> doktorlariAdaGoreSirala() {
        List<Doktor> liste = depo.doktorlar().tumunuGetir();
        Collections.sort(liste, new Comparator<Doktor>() {
            @Override
            public int compare(Doktor d1, Doktor d2) {
                return d1.getAd().compareTo(d2.getAd());
            }
        });
        return liste;
    }

    // Randevu olusturur, kurala uymazsa hata verir.
    public Randevu randevuOlustur(long hastaTc, int doktorSicil, LocalDateTime tarihSaat) {
        Hasta hasta = depo.hastalar().bul(hastaTc);
        if (hasta == null) {
            throw new GecersizVeriException("Hasta bulunamadi: " + hastaTc);
        }
        Doktor doktor = depo.doktorBulSicil(doktorSicil);
        if (doktor == null) {
            throw new GecersizVeriException("Doktor bulunamadi: " + doktorSicil);
        }
        if (tarihSaat.isBefore(LocalDateTime.now())) {
            throw new GecersizVeriException("Gecmis bir tarihe randevu verilemez");
        }

        // Interface referanslari.
        RandevuAlinabilir doktorTakvimi = doktor;
        RandevuAlinabilir hastaTakvimi = hasta;

        if (!doktorTakvimi.randevuAl(tarihSaat)) {
            throw new GecersizVeriException("Doktor bu saatte dolu");
        }
        if (!hastaTakvimi.randevuAl(tarihSaat)) {
            doktorTakvimi.randevuIptal(tarihSaat); // doktor tarafini geri al
            throw new GecersizVeriException("Hastanin bu saatte baska randevusu var");
        }
        Randevu randevu = new Randevu(hastaTc, doktorSicil, tarihSaat);
        depo.randevuEkle(randevu);
        return randevu;
    }

    // Randevuyu numarasina gore iptal eder.
    public void randevuIptal(int randevuId) {
        for (Randevu r : depo.tumRandevular()) {
            if (r.getId() != randevuId) {
                continue;
            }
            if (r.isIptal()) {
                throw new GecersizVeriException("Randevu zaten iptal edilmis");
            }
            r.setIptal(true);
            Doktor doktor = depo.doktorBulSicil(r.getDoktorSicil());
            Hasta hasta = depo.hastalar().bul(r.getHastaTc());
            if (doktor != null) {
                doktor.randevuIptal(r.getTarihSaat());
            }
            if (hasta != null) {
                hasta.randevuIptal(r.getTarihSaat());
            }
            return;
        }
        throw new GecersizVeriException("Bu numarada randevu yok: " + randevuId);
    }

    public List<Randevu> hastaRandevulari(long tc) {
        return depo.hastaRandevulari(tc);
    }

    // Randevu Comparable oldugu icin dogrudan siralanir.
    public List<Randevu> randevulariTariheGoreSirala() {
        List<Randevu> liste = depo.tumRandevular();
        Collections.sort(liste);
        return liste;
    }

    // Randevuyu hasta ve doktor adiyla yazar.
    public String randevuBilgisi(Randevu r) {
        Hasta hasta = depo.hastalar().bul(r.getHastaTc());
        Doktor doktor = depo.doktorBulSicil(r.getDoktorSicil());
        String hastaAdi = hasta != null ? hasta.tamAdGetir() : "?";
        String doktorAdi = doktor != null ? "Dr. " + doktor.tamAdGetir() : "?";
        return "#" + r.getId() + " | " + r.tarihSaatYaz() + " | " + hastaAdi + " -> "
                + doktorAdi + " | " + (r.isIptal() ? "IPTAL" : "AKTIF");
    }

    // Bugunun tarihiyle muayene ekler.
    public Muayene muayeneEkle(long hastaTc, int doktorSicil, String sikayet, String tani, String ilac) {
        Hasta hasta = hastaGetir(hastaTc);
        Doktor doktor = doktorGetir(doktorSicil);
        Muayene muayene = new Muayene(hastaTc, doktorSicil, LocalDate.now(),
                sikayet, tani, ilac, doktor.getMuayeneUcreti());
        hasta.islemEkle(muayene);
        return muayene;
    }

    public Ameliyat ameliyatEkle(long hastaTc, int doktorSicil, String ad, int sure, int risk, String anestezi) {
        Hasta hasta = hastaGetir(hastaTc);
        doktorGetir(doktorSicil);
        Ameliyat ameliyat = new Ameliyat(hastaTc, doktorSicil, LocalDate.now(), ad, sure, risk, anestezi);
        hasta.islemEkle(ameliyat);
        return ameliyat;
    }

    // Islemleri ucrete gore siralar (lambda Comparator).
    public List<TibbiIslem> islemleriUcreteGoreSirala() {
        List<TibbiIslem> hepsi = new ArrayList<>();
        for (Hasta h : depo.hastalar().tumunuGetir()) {
            hepsi.addAll(h.getIslemler());
        }
        Comparator<TibbiIslem> ucreteGore = (i1, i2) -> Double.compare(i1.ucretHesapla(), i2.ucretHesapla());
        Collections.sort(hepsi, ucreteGore);
        return hepsi;
    }

    // TC'ye gore fatura.
    public String faturaYazdir(long tc) {
        return faturaYazdir(hastaGetir(tc));
    }

    // Hasta nesnesine gore fatura (overload).
    public String faturaYazdir(Hasta hasta) {
        Faturalandirilabilir fatura = hasta;
        return fatura.faturaYazdir();
    }

    // Odeme alir, kalan borcu verir.
    public double odemeAl(long tc, double tutar) {
        Faturalandirilabilir fatura = hastaGetir(tc);
        fatura.odemeAl(tutar);
        return fatura.kalanBorcHesapla();
    }

    private Hasta hastaGetir(long tc) {
        Hasta hasta = depo.hastalar().bul(tc);
        if (hasta == null) {
            throw new GecersizVeriException("Hasta bulunamadi: " + tc);
        }
        return hasta;
    }

    private Doktor doktorGetir(int sicil) {
        Doktor doktor = depo.doktorBulSicil(sicil);
        if (doktor == null) {
            throw new GecersizVeriException("Doktor bulunamadi: " + sicil);
        }
        return doktor;
    }
}
