package model;

import exception.GecersizVeriException;

// Hasta ve doktorun ortak soyut ust sinifi.
public abstract class Kisi {

    // Olusturulan kisi sayisi.
    private static int toplamKisi = 0;

    private final long tcNo; // degismeyecegi icin final, setter'i yok
    private String ad;
    private String soyad;
    private byte yas;
    private char cinsiyet;

    public Kisi(long tcNo, String ad, String soyad, int yas, char cinsiyet) {
        if (!tcGecerliMi(tcNo)) {
            throw new GecersizVeriException("Gecersiz TC kimlik no: " + tcNo);
        }
        this.tcNo = tcNo;
        setAd(ad);
        setSoyad(soyad);
        setYas(yas);
        setCinsiyet(cinsiyet);
        toplamKisi++;
    }

    // TC 11 haneli olmali ve son hane cift olmali.
    public static boolean tcGecerliMi(long tc) {
        boolean onbirHane = tc >= 10000000000L && tc <= 99999999999L;
        return onbirHane && tc % 2 == 0;
    }

    public static int getToplamKisi() {
        return toplamKisi;
    }

    // Her alt sinif kendi turunu yazar.
    public abstract String kisiTuru();

    // Her alt sinif kendi ozetini olusturur.
    public abstract String ozetBilgi();

    // Alt siniflar degistirmesin diye final.
    public final String tamAdGetir() {
        return ad + " " + soyad;
    }

    // Sadece alt siniflar kullansin diye protected.
    protected String temelBilgi() {
        return tcNo + " - " + tamAdGetir() + " (" + yas + " yas)";
    }

    public long getTcNo() {
        return tcNo;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        if (ad == null || ad.trim().isEmpty()) {
            throw new GecersizVeriException("Ad bos olamaz");
        }
        this.ad = ad.trim();
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        if (soyad == null || soyad.trim().isEmpty()) {
            throw new GecersizVeriException("Soyad bos olamaz");
        }
        this.soyad = soyad.trim();
    }

    public int getYas() {
        return yas;
    }

    // Yas 0-120 arasi, byte'a cevrilerek saklanir.
    public void setYas(int yas) {
        if (yas < 0 || yas > 120) {
            throw new GecersizVeriException("Yas 0 ile 120 arasinda olmali");
        }
        this.yas = (byte) yas;
    }

    public char getCinsiyet() {
        return cinsiyet;
    }

    public void setCinsiyet(char cinsiyet) {
        char c = Character.toUpperCase(cinsiyet);
        if (c != 'E' && c != 'K') {
            throw new GecersizVeriException("Cinsiyet E veya K olmali");
        }
        this.cinsiyet = c;
    }

    // Ayni TC'ye sahip kisiler ayni kisidir.
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Kisi)) {
            return false;
        }
        Kisi diger = (Kisi) o;
        return tcNo == diger.tcNo;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(tcNo);
    }

    @Override
    public String toString() {
        return kisiTuru() + ": " + temelBilgi();
    }
}
