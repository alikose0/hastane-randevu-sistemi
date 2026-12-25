package model;

import exception.GecersizVeriException;
import java.time.LocalDate;

// Ameliyat islemi.
public class Ameliyat extends TibbiIslem {

    public static final double TEMEL_UCRET = 3000.0;
    public static final double SAATLIK_UCRET = 1000.0;

    private String ameliyatAdi;
    private int sureDakika;
    private int riskSeviyesi;
    private String anesteziTuru;

    public Ameliyat(long hastaTc, int doktorSicil, LocalDate tarih,
                    String ameliyatAdi, int sureDakika, int riskSeviyesi, String anesteziTuru) {
        super(hastaTc, doktorSicil, tarih);
        setAmeliyatAdi(ameliyatAdi);
        setSureDakika(sureDakika);
        setRiskSeviyesi(riskSeviyesi);
        setAnesteziTuru(anesteziTuru);
    }

    // Ucret: taban ucret + baslanan her saat + risk payi.
    @Override
    public double ucretHesapla() {
        int saat = sureDakika / 60 + 1;
        return TEMEL_UCRET + saat * SAATLIK_UCRET + riskSeviyesi * 500;
    }

    @Override
    public String islemTuru() {
        return "Ameliyat";
    }

    public String getAmeliyatAdi() {
        return ameliyatAdi;
    }

    public void setAmeliyatAdi(String ameliyatAdi) {
        if (ameliyatAdi == null || ameliyatAdi.trim().isEmpty()) {
            throw new GecersizVeriException("Ameliyat adi bos olamaz");
        }
        this.ameliyatAdi = ameliyatAdi.trim();
    }

    public int getSureDakika() {
        return sureDakika;
    }

    public void setSureDakika(int sureDakika) {
        if (sureDakika <= 0 || sureDakika > 720) {
            throw new GecersizVeriException("Sure 1-720 dakika arasinda olmali");
        }
        this.sureDakika = sureDakika;
    }

    public int getRiskSeviyesi() {
        return riskSeviyesi;
    }

    // Risk 1 ile 5 arasinda olmali.
    public void setRiskSeviyesi(int riskSeviyesi) {
        if (riskSeviyesi < 1 || riskSeviyesi > 5) {
            throw new GecersizVeriException("Risk seviyesi 1 ile 5 arasinda olmali");
        }
        this.riskSeviyesi = riskSeviyesi;
    }

    public String getAnesteziTuru() {
        return anesteziTuru;
    }

    public void setAnesteziTuru(String anesteziTuru) {
        if (anesteziTuru == null || anesteziTuru.trim().isEmpty()) {
            throw new GecersizVeriException("Anestezi turu bos olamaz");
        }
        this.anesteziTuru = anesteziTuru.trim();
    }

    @Override
    public String toString() {
        return super.toString() + " | " + ameliyatAdi + " | " + sureDakika + " dk | Risk: " + riskSeviyesi;
    }
}
