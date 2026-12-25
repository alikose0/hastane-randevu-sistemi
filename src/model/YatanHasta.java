package model;

import exception.GecersizVeriException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Serviste yatan hasta.
public class YatanHasta extends Hasta {

    public static final double GUNLUK_YATAK_UCRETI = 750.0;

    private int servisNo;
    private short yatakNo;
    private LocalDate yatisTarihi;
    private LocalDate taburcuTarihi; // taburcu olmadiysa null

    // Yeni yatis kaydi.
    public YatanHasta(long tcNo, String ad, String soyad, int yas, char cinsiyet,
                      int servisNo, short yatakNo) {
        this(tcNo, ad, soyad, yas, cinsiyet, LocalDate.now(), 0,
             servisNo, yatakNo, LocalDate.now(), null);
    }

    // Dosyadan okurken kullanilan yapici.
    public YatanHasta(long tcNo, String ad, String soyad, int yas, char cinsiyet,
                      LocalDate kayitTarihi, double odenenTutar,
                      int servisNo, short yatakNo, LocalDate yatisTarihi, LocalDate taburcuTarihi) {
        super(tcNo, ad, soyad, yas, cinsiyet, kayitTarihi, odenenTutar);
        setServisNo(servisNo);
        setYatakNo(yatakNo);
        setYatisTarihi(yatisTarihi);
        this.taburcuTarihi = taburcuTarihi;
    }

    @Override
    public String kisiTuru() {
        return "Yatan Hasta";
    }

    // Ust sinifin ozetine yatak bilgisini ekler.
    @Override
    public String ozetBilgi() {
        String durum = taburcuMu() ? "Taburcu: " + taburcuTarihi : "Serviste";
        return super.ozetBilgi() + " | Servis: " + servisNo + ", Yatak: " + yatakNo + " | " + durum;
    }

    public boolean taburcuMu() {
        return taburcuTarihi != null;
    }

    // Yatilan gun sayisi, en az 1.
    public int yatilanGunSayisi() {
        LocalDate bitis = taburcuMu() ? taburcuTarihi : LocalDate.now();
        long gun = ChronoUnit.DAYS.between(yatisTarihi, bitis);
        return gun < 1 ? 1 : (int) gun;
    }

    // Islem ucretlerine yatak ucretini ekler.
    @Override
    public double faturaTutariHesapla() {
        return super.faturaTutariHesapla() + yatilanGunSayisi() * GUNLUK_YATAK_UCRETI;
    }

    @Override
    public String faturaYazdir() {
        return super.faturaYazdir() + "\n(Toplama " + yatilanGunSayisi() + " gunluk yatak ucreti dahildir)";
    }

    public int getServisNo() {
        return servisNo;
    }

    public void setServisNo(int servisNo) {
        if (servisNo < 1) {
            throw new GecersizVeriException("Servis no 1'den kucuk olamaz");
        }
        this.servisNo = servisNo;
    }

    public short getYatakNo() {
        return yatakNo;
    }

    public void setYatakNo(short yatakNo) {
        if (yatakNo < 1) {
            throw new GecersizVeriException("Yatak no 1'den kucuk olamaz");
        }
        this.yatakNo = yatakNo;
    }

    public LocalDate getYatisTarihi() {
        return yatisTarihi;
    }

    public void setYatisTarihi(LocalDate yatisTarihi) {
        if (yatisTarihi == null) {
            throw new GecersizVeriException("Yatis tarihi bos olamaz");
        }
        this.yatisTarihi = yatisTarihi;
    }

    public LocalDate getTaburcuTarihi() {
        return taburcuTarihi;
    }

    // Taburcu tarihi yatistan once olamaz.
    public void setTaburcuTarihi(LocalDate taburcuTarihi) {
        if (taburcuTarihi != null && taburcuTarihi.isBefore(yatisTarihi)) {
            throw new GecersizVeriException("Taburcu tarihi yatistan once olamaz");
        }
        this.taburcuTarihi = taburcuTarihi;
    }

    @Override
    public String toString() {
        return super.toString() + " | Servis " + servisNo + " Yatak " + yatakNo;
    }
}
