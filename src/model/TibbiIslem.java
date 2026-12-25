package model;

import exception.GecersizVeriException;
import java.time.LocalDate;

// Muayene ve ameliyatin ortak ust sinifi.
public abstract class TibbiIslem {

    // Islem numarasi icin sayac.
    private static int sonrakiNo = 1;

    private final int islemNo;
    private long hastaTc;
    private int doktorSicil;
    private LocalDate tarih;

    public TibbiIslem(long hastaTc, int doktorSicil, LocalDate tarih) {
        this.islemNo = sonrakiNo;
        sonrakiNo++;
        setHastaTc(hastaTc);
        setDoktorSicil(doktorSicil);
        setTarih(tarih);
    }

    // Ucreti her islem kendi kuralina gore hesaplar.
    public abstract double ucretHesapla();

    // Islemin turu.
    public abstract String islemTuru();

    // Alt siniflar kullansin diye protected.
    protected String temelAciklama() {
        return islemTuru() + " #" + islemNo + " | Tarih: " + tarih
                + " | Hasta TC: " + hastaTc + " | Doktor sicil: " + doktorSicil;
    }

    public int getIslemNo() {
        return islemNo;
    }

    public long getHastaTc() {
        return hastaTc;
    }

    public void setHastaTc(long hastaTc) {
        if (!Kisi.tcGecerliMi(hastaTc)) {
            throw new GecersizVeriException("Islem icin gecersiz hasta TC");
        }
        this.hastaTc = hastaTc;
    }

    public int getDoktorSicil() {
        return doktorSicil;
    }

    public void setDoktorSicil(int doktorSicil) {
        if (doktorSicil < 1) {
            throw new GecersizVeriException("Doktor sicil no gecersiz");
        }
        this.doktorSicil = doktorSicil;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public void setTarih(LocalDate tarih) {
        if (tarih == null) {
            throw new GecersizVeriException("Islem tarihi bos olamaz");
        }
        this.tarih = tarih;
    }

    @Override
    public String toString() {
        return temelAciklama() + " | Ucret: " + ucretHesapla() + " TL";
    }
}
