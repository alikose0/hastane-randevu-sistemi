package model;

import arayuz.RandevuAlinabilir;
import exception.GecersizVeriException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Doktor: kendi randevu takvimi vardir.
public class Doktor extends Kisi implements RandevuAlinabilir {

    public static final double VARSAYILAN_UCRET = 500.0;
    public static final float MAKS_PUAN = 5.0f;

    // Sicil numarasi icin sayac.
    private static int sonrakiSicil = 1;

    private final int sicilNo; // bir kere verilir, setter'i yok
    private Brans brans;
    private float puan;
    private double muayeneUcreti;
    private List<LocalDateTime> doluSaatler = new ArrayList<>();

    // Ucret ve puan verilmezse varsayilan degerler kullanilir.
    public Doktor(long tcNo, String ad, String soyad, int yas, char cinsiyet, Brans brans) {
        this(tcNo, ad, soyad, yas, cinsiyet, brans, VARSAYILAN_UCRET, 4.0f);
    }

    public Doktor(long tcNo, String ad, String soyad, int yas, char cinsiyet,
                  Brans brans, double muayeneUcreti, float puan) {
        super(tcNo, ad, soyad, yas, cinsiyet);
        this.sicilNo = sonrakiSicil;
        sonrakiSicil++;
        setBrans(brans);
        setMuayeneUcreti(muayeneUcreti);
        setPuan(puan);
    }

    // Siradaki sicil numarasi.
    public static int getSonrakiSicil() {
        return sonrakiSicil;
    }

    @Override
    public String kisiTuru() {
        return "Doktor";
    }

    @Override
    public String ozetBilgi() {
        return "Sicil " + sicilNo + " | Dr. " + tamAdGetir() + " | " + brans
                + " | Puan: " + puan + " | Ucret: " + muayeneUcreti + " TL";
    }

    @Override
    public boolean musaitMi(LocalDateTime tarihSaat) {
        return !doluSaatler.contains(tarihSaat);
    }

    @Override
    public boolean randevuAl(LocalDateTime tarihSaat) {
        if (!musaitMi(tarihSaat)) {
            return false;
        }
        doluSaatler.add(tarihSaat);
        return true;
    }

    @Override
    public boolean randevuIptal(LocalDateTime tarihSaat) {
        return doluSaatler.remove(tarihSaat);
    }

    public int getSicilNo() {
        return sicilNo;
    }

    public Brans getBrans() {
        return brans;
    }

    public void setBrans(Brans brans) {
        if (brans == null) {
            throw new GecersizVeriException("Brans bos olamaz");
        }
        this.brans = brans;
    }

    public float getPuan() {
        return puan;
    }

    // Puan 0 ile 5 arasinda olmali.
    public void setPuan(float puan) {
        if (puan < 0 || puan > MAKS_PUAN) {
            throw new GecersizVeriException("Puan 0 ile 5 arasinda olmali");
        }
        this.puan = puan;
    }

    public double getMuayeneUcreti() {
        return muayeneUcreti;
    }

    public void setMuayeneUcreti(double muayeneUcreti) {
        if (muayeneUcreti <= 0) {
            throw new GecersizVeriException("Muayene ucreti 0'dan buyuk olmali");
        }
        this.muayeneUcreti = muayeneUcreti;
    }

    public List<LocalDateTime> getDoluSaatler() {
        return new ArrayList<>(doluSaatler);
    }

    public void setDoluSaatler(List<LocalDateTime> doluSaatler) {
        if (doluSaatler == null) {
            throw new GecersizVeriException("Dolu saat listesi null olamaz");
        }
        this.doluSaatler = new ArrayList<>(doluSaatler);
    }

    @Override
    public String toString() {
        return "Doktor: " + temelBilgi() + " | Sicil: " + sicilNo + " | " + brans;
    }
}
