package model;

import arayuz.Faturalandirilabilir;
import arayuz.RandevuAlinabilir;
import exception.GecersizVeriException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Hasta: Kisi'den turer, iki interface'i uygular.
public class Hasta extends Kisi implements RandevuAlinabilir, Faturalandirilabilir {

    private LocalDate kayitTarihi;
    private double odenenTutar;
    private List<TibbiIslem> islemler = new ArrayList<>();
    private List<LocalDateTime> randevuSaatleri = new ArrayList<>();

    // Yeni hasta kaydi.
    public Hasta(long tcNo, String ad, String soyad, int yas, char cinsiyet) {
        this(tcNo, ad, soyad, yas, cinsiyet, LocalDate.now(), 0);
    }

    // Dosyadan okurken kullanilan yapici.
    public Hasta(long tcNo, String ad, String soyad, int yas, char cinsiyet,
                 LocalDate kayitTarihi, double odenenTutar) {
        super(tcNo, ad, soyad, yas, cinsiyet);
        setKayitTarihi(kayitTarihi);
        setOdenenTutar(odenenTutar);
    }

    @Override
    public String kisiTuru() {
        return "Hasta";
    }

    @Override
    public String ozetBilgi() {
        return temelBilgi() + " | Kayit: " + kayitTarihi;
    }

    // Hastanin dosyasina muayene veya ameliyat ekler.
    public void islemEkle(TibbiIslem islem) {
        if (islem == null) {
            throw new GecersizVeriException("Islem bos olamaz");
        }
        islemler.add(islem);
    }

    @Override
    public boolean musaitMi(LocalDateTime tarihSaat) {
        return !randevuSaatleri.contains(tarihSaat);
    }

    @Override
    public boolean randevuAl(LocalDateTime tarihSaat) {
        if (!musaitMi(tarihSaat)) {
            return false;
        }
        randevuSaatleri.add(tarihSaat);
        return true;
    }

    @Override
    public boolean randevuIptal(LocalDateTime tarihSaat) {
        return randevuSaatleri.remove(tarihSaat);
    }

    // Islem ucretlerini toplar.
    @Override
    public double faturaTutariHesapla() {
        double toplam = 0;
        for (TibbiIslem islem : islemler) {
            toplam += islem.ucretHesapla();
        }
        return toplam;
    }

    @Override
    public double kalanBorcHesapla() {
        return faturaTutariHesapla() - odenenTutar;
    }

    @Override
    public void odemeAl(double tutar) {
        if (tutar <= 0) {
            throw new GecersizVeriException("Odeme tutari 0'dan buyuk olmali");
        }
        if (tutar > kalanBorcHesapla()) {
            throw new GecersizVeriException("Odeme kalan borctan fazla olamaz");
        }
        odenenTutar += tutar;
    }

    @Override
    public String faturaYazdir() {
        String yazi = "------ FATURA ------\n";
        yazi += "Hasta: " + tamAdGetir() + " (TC: " + getTcNo() + ")\n";
        int sira = 1;
        for (TibbiIslem islem : islemler) {
            yazi += sira + ") " + islem.islemTuru() + " - " + islem.ucretHesapla() + " TL\n";
            sira++;
        }
        yazi += "Toplam: " + faturaTutariHesapla() + " TL\n";
        yazi += "Odenen: " + odenenTutar + " TL\n";
        yazi += "Kalan borc: " + kalanBorcHesapla() + " TL";
        return yazi;
    }

    public LocalDate getKayitTarihi() {
        return kayitTarihi;
    }

    public void setKayitTarihi(LocalDate kayitTarihi) {
        if (kayitTarihi == null) {
            throw new GecersizVeriException("Kayit tarihi bos olamaz");
        }
        this.kayitTarihi = kayitTarihi;
    }

    public double getOdenenTutar() {
        return odenenTutar;
    }

    public void setOdenenTutar(double odenenTutar) {
        if (odenenTutar < 0) {
            throw new GecersizVeriException("Odenen tutar negatif olamaz");
        }
        this.odenenTutar = odenenTutar;
    }

    // Listenin kopyasini verir.
    public List<TibbiIslem> getIslemler() {
        return new ArrayList<>(islemler);
    }

    public void setIslemler(List<TibbiIslem> islemler) {
        if (islemler == null) {
            throw new GecersizVeriException("Islem listesi null olamaz");
        }
        this.islemler = new ArrayList<>(islemler);
    }

    public List<LocalDateTime> getRandevuSaatleri() {
        return new ArrayList<>(randevuSaatleri);
    }

    public void setRandevuSaatleri(List<LocalDateTime> randevuSaatleri) {
        if (randevuSaatleri == null) {
            throw new GecersizVeriException("Randevu saatleri null olamaz");
        }
        this.randevuSaatleri = new ArrayList<>(randevuSaatleri);
    }

    @Override
    public String toString() {
        return super.toString() + " | Islem sayisi: " + islemler.size();
    }
}
