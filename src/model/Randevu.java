package model;

import exception.GecersizVeriException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Hastanin bir doktordan aldigi randevu, tarihe gore siralanabilir (Comparable).
public class Randevu implements Comparable<Randevu> {

    // Tarihin yazilis bicimi.
    public static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    // Randevulara sirayla numara verir.
    private static int sonrakiId = 1;

    private final int id;
    private long hastaTc;
    private int doktorSicil;
    private LocalDateTime tarihSaat;
    private boolean iptal;

    // Yeni randevu iptal degildir.
    public Randevu(long hastaTc, int doktorSicil, LocalDateTime tarihSaat) {
        this(hastaTc, doktorSicil, tarihSaat, false);
    }

    // Dosyadan okurken iptal bilgisi de gelir.
    public Randevu(long hastaTc, int doktorSicil, LocalDateTime tarihSaat, boolean iptal) {
        this.id = sonrakiId;
        sonrakiId++;
        setHastaTc(hastaTc);
        setDoktorSicil(doktorSicil);
        setTarihSaat(tarihSaat);
        this.iptal = iptal;
    }

    // Once tarihe, ayni saatteyse numaraya gore siralar.
    @Override
    public int compareTo(Randevu diger) {
        int sonuc = tarihSaat.compareTo(diger.tarihSaat);
        return sonuc != 0 ? sonuc : Integer.compare(id, diger.id);
    }

    public String tarihSaatYaz() {
        return tarihSaat.format(FORMAT);
    }

    public int getId() {
        return id;
    }

    public long getHastaTc() {
        return hastaTc;
    }

    public void setHastaTc(long hastaTc) {
        if (!Kisi.tcGecerliMi(hastaTc)) {
            throw new GecersizVeriException("Randevu icin gecersiz hasta TC");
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

    public LocalDateTime getTarihSaat() {
        return tarihSaat;
    }

    public void setTarihSaat(LocalDateTime tarihSaat) {
        if (tarihSaat == null) {
            throw new GecersizVeriException("Randevu tarihi bos olamaz");
        }
        this.tarihSaat = tarihSaat;
    }

    public boolean isIptal() {
        return iptal;
    }

    public void setIptal(boolean iptal) {
        this.iptal = iptal;
    }

    @Override
    public String toString() {
        return "Randevu #" + id + " | " + tarihSaatYaz() + " | Hasta TC: " + hastaTc
                + " | Doktor sicil: " + doktorSicil + " | " + (iptal ? "IPTAL" : "AKTIF");
    }
}
