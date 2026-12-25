package model;

import exception.GecersizVeriException;
import java.time.LocalDate;

// Yatmadan tedavi goren hasta.
public class AyaktaHasta extends Hasta {

    private String sikayet;
    private String telefon;
    private LocalDate kontrolTarihi;
    private boolean ilacKullaniyor;

    // Yeni kayit, kontrol 10 gun sonra.
    public AyaktaHasta(long tcNo, String ad, String soyad, int yas, char cinsiyet,
                       String sikayet, String telefon) {
        this(tcNo, ad, soyad, yas, cinsiyet, LocalDate.now(), 0,
             sikayet, telefon, LocalDate.now().plusDays(10), false);
    }

    // Dosyadan okurken kullanilan yapici.
    public AyaktaHasta(long tcNo, String ad, String soyad, int yas, char cinsiyet,
                       LocalDate kayitTarihi, double odenenTutar,
                       String sikayet, String telefon, LocalDate kontrolTarihi, boolean ilacKullaniyor) {
        super(tcNo, ad, soyad, yas, cinsiyet, kayitTarihi, odenenTutar);
        setSikayet(sikayet);
        setTelefon(telefon);
        setKontrolTarihi(kontrolTarihi);
        this.ilacKullaniyor = ilacKullaniyor;
    }

    @Override
    public String kisiTuru() {
        return "Ayakta Hasta";
    }

    // Kontrol tarihi gectiyse uyari ekler.
    @Override
    public String ozetBilgi() {
        String uyari = LocalDate.now().isAfter(kontrolTarihi) ? " (KONTROL GECIKTI)" : "";
        return super.ozetBilgi() + " | Sikayet: " + sikayet + " | Kontrol: " + kontrolTarihi + uyari;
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

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        if (telefon == null || telefon.length() < 10) {
            throw new GecersizVeriException("Telefon en az 10 haneli olmali");
        }
        this.telefon = telefon;
    }

    public LocalDate getKontrolTarihi() {
        return kontrolTarihi;
    }

    public void setKontrolTarihi(LocalDate kontrolTarihi) {
        if (kontrolTarihi == null) {
            throw new GecersizVeriException("Kontrol tarihi bos olamaz");
        }
        this.kontrolTarihi = kontrolTarihi;
    }

    public boolean isIlacKullaniyor() {
        return ilacKullaniyor;
    }

    public void setIlacKullaniyor(boolean ilacKullaniyor) {
        this.ilacKullaniyor = ilacKullaniyor;
    }

    @Override
    public String toString() {
        return super.toString() + " | Tel: " + telefon;
    }
}
