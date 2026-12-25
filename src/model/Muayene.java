package model;

import exception.GecersizVeriException;
import java.time.LocalDate;

// Muayene islemi.
public class Muayene extends TibbiIslem {

    private String sikayet;
    private String tani;
    private String ilac;
    private double ucret;

    public Muayene(long hastaTc, int doktorSicil, LocalDate tarih,
                   String sikayet, String tani, String ilac, double ucret) {
        super(hastaTc, doktorSicil, tarih);
        setSikayet(sikayet);
        setTani(tani);
        setIlac(ilac);
        setUcret(ucret);
    }

    // Ucret doktorun muayene ucretidir.
    @Override
    public double ucretHesapla() {
        return ucret;
    }

    @Override
    public String islemTuru() {
        return "Muayene";
    }

    public String getSikayet() {
        return sikayet;
    }

    public void setSikayet(String sikayet) {
        if (sikayet == null || sikayet.trim().isEmpty()) {
            throw new GecersizVeriException("Sikayet bos olamaz");
        }
        this.sikayet = sikayet.trim();
    }

    public String getTani() {
        return tani;
    }

    public void setTani(String tani) {
        if (tani == null || tani.trim().isEmpty()) {
            throw new GecersizVeriException("Tani bos olamaz");
        }
        this.tani = tani.trim();
    }

    public String getIlac() {
        return ilac;
    }

    public void setIlac(String ilac) {
        if (ilac == null || ilac.trim().isEmpty()) {
            throw new GecersizVeriException("Ilac bos olamaz");
        }
        this.ilac = ilac.trim();
    }

    public double getUcret() {
        return ucret;
    }

    public void setUcret(double ucret) {
        if (ucret <= 0) {
            throw new GecersizVeriException("Muayene ucreti 0'dan buyuk olmali");
        }
        this.ucret = ucret;
    }

    @Override
    public String toString() {
        return super.toString() + " | Sikayet: " + sikayet + " | Tani: " + tani + " | Ilac: " + ilac;
    }
}
