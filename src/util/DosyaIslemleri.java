package util;

import exception.GecersizVeriException;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Scanner;
import model.Ameliyat;
import model.AyaktaHasta;
import model.Brans;
import model.Doktor;
import model.Hasta;
import model.Muayene;
import model.Randevu;
import model.TibbiIslem;
import model.YatanHasta;
import service.HastaneDeposu;

// Veriler veri/kayitlar.txt dosyasinda tutulur, her satir bir kayittir (alanlar ; ile ayrilir).
public class DosyaIslemleri {

    // Dosya yolu goreli, File.separator kullanildi.
    private static final String KLASOR = "veri";
    private static final String DOSYA = KLASOR + File.separator + "kayitlar.txt";

    // Tum verileri dosyaya yazar.
    public static void kaydet(HastaneDeposu depo) throws IOException {
        File klasor = new File(KLASOR);
        if (!klasor.exists()) {
            klasor.mkdirs();
        }
        // try-with-resources dosyayi kendisi kapatir.
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(DOSYA))) {
            for (Doktor d : depo.doktorlar().tumunuGetir()) {
                satirYaz(yazici, "DOKTOR;" + d.getTcNo() + ";" + temiz(d.getAd()) + ";" + temiz(d.getSoyad())
                        + ";" + d.getYas() + ";" + d.getCinsiyet() + ";" + d.getBrans().name()
                        + ";" + d.getPuan() + ";" + d.getMuayeneUcreti());
            }
            for (Hasta h : depo.hastalar().tumunuGetir()) {
                String ortak = h.getTcNo() + ";" + temiz(h.getAd()) + ";" + temiz(h.getSoyad()) + ";"
                        + h.getYas() + ";" + h.getCinsiyet() + ";" + h.getKayitTarihi() + ";" + h.getOdenenTutar();
                if (h instanceof YatanHasta) {
                    YatanHasta y = (YatanHasta) h;
                    String taburcu = y.taburcuMu() ? y.getTaburcuTarihi().toString() : "-";
                    satirYaz(yazici, "YATAN;" + ortak + ";" + y.getServisNo() + ";" + y.getYatakNo()
                            + ";" + y.getYatisTarihi() + ";" + taburcu);
                } else if (h instanceof AyaktaHasta) {
                    AyaktaHasta a = (AyaktaHasta) h;
                    satirYaz(yazici, "AYAKTA;" + ortak + ";" + temiz(a.getSikayet()) + ";" + a.getTelefon()
                            + ";" + a.getKontrolTarihi() + ";" + a.isIlacKullaniyor());
                }
            }
            for (Hasta h : depo.hastalar().tumunuGetir()) {
                for (TibbiIslem islem : h.getIslemler()) {
                    String ortak = islem.getHastaTc() + ";" + islem.getDoktorSicil() + ";" + islem.getTarih();
                    if (islem instanceof Muayene) {
                        Muayene m = (Muayene) islem;
                        satirYaz(yazici, "MUAYENE;" + ortak + ";" + temiz(m.getSikayet()) + ";" + temiz(m.getTani())
                                + ";" + temiz(m.getIlac()) + ";" + m.getUcret());
                    } else if (islem instanceof Ameliyat) {
                        Ameliyat a = (Ameliyat) islem;
                        satirYaz(yazici, "AMELIYAT;" + ortak + ";" + temiz(a.getAmeliyatAdi()) + ";"
                                + a.getSureDakika() + ";" + a.getRiskSeviyesi() + ";" + temiz(a.getAnesteziTuru()));
                    }
                }
            }
            for (Randevu r : depo.tumRandevular()) {
                satirYaz(yazici, "RANDEVU;" + r.getHastaTc() + ";" + r.getDoktorSicil() + ";"
                        + r.getTarihSaat() + ";" + r.isIptal());
            }
        }
    }

    // Acilista dosyadaki kayitlari okur, dosya yoksa bir sey yapmaz.
    public static void yukle(HastaneDeposu depo) throws IOException {
        File dosya = new File(DOSYA);
        if (!dosya.exists()) {
            return;
        }
        try (Scanner okuyucu = new Scanner(dosya)) {
            // hasNextLine ile dosya sonu kontrol edilir.
            while (okuyucu.hasNextLine()) {
                String satir = okuyucu.nextLine().trim();
                if (satir.isEmpty()) {
                    continue;
                }
                try {
                    satirIsle(depo, satir.split(";"));
                } catch (GecersizVeriException e) {
                    System.out.println("Satir atlandi: " + e.getMessage());
                } catch (Exception e) {
                    System.out.println("Satir okunamadi: " + satir);
                }
            }
        }
    }

    // Bir satirdaki kaydi nesneye cevirir.
    private static void satirIsle(HastaneDeposu depo, String[] p) {
        switch (p[0]) {
            case "DOKTOR":
                depo.doktorlar().ekle(new Doktor(Long.parseLong(p[1]), p[2], p[3], Integer.parseInt(p[4]),
                        p[5].charAt(0), Brans.valueOf(p[6]), Double.parseDouble(p[8]), Float.parseFloat(p[7])));
                break;
            case "AYAKTA":
                depo.hastalar().ekle(new AyaktaHasta(Long.parseLong(p[1]), p[2], p[3], Integer.parseInt(p[4]),
                        p[5].charAt(0), LocalDate.parse(p[6]), Double.parseDouble(p[7]),
                        p[8], p[9], LocalDate.parse(p[10]), Boolean.parseBoolean(p[11])));
                break;
            case "YATAN":
                int servisNo = Integer.parseInt(p[8]);
                short yatakNo = Short.parseShort(p[9]);
                LocalDate taburcu = p[11].equals("-") ? null : LocalDate.parse(p[11]);
                depo.hastalar().ekle(new YatanHasta(Long.parseLong(p[1]), p[2], p[3], Integer.parseInt(p[4]),
                        p[5].charAt(0), LocalDate.parse(p[6]), Double.parseDouble(p[7]),
                        servisNo, yatakNo, LocalDate.parse(p[10]), taburcu));
                if (taburcu == null) {
                    depo.getYatakServisi().yatakDoldur(servisNo, yatakNo);
                }
                break;
            case "MUAYENE":
                Hasta h1 = depo.hastalar().bul(Long.parseLong(p[1]));
                if (h1 != null) {
                    h1.islemEkle(new Muayene(Long.parseLong(p[1]), Integer.parseInt(p[2]), LocalDate.parse(p[3]),
                            p[4], p[5], p[6], Double.parseDouble(p[7])));
                }
                break;
            case "AMELIYAT":
                Hasta h2 = depo.hastalar().bul(Long.parseLong(p[1]));
                if (h2 != null) {
                    h2.islemEkle(new Ameliyat(Long.parseLong(p[1]), Integer.parseInt(p[2]), LocalDate.parse(p[3]),
                            p[4], Integer.parseInt(p[5]), Integer.parseInt(p[6]), p[7]));
                }
                break;
            case "RANDEVU":
                long tc = Long.parseLong(p[1]);
                int sicil = Integer.parseInt(p[2]);
                LocalDateTime tarihSaat = LocalDateTime.parse(p[3]);
                boolean iptal = Boolean.parseBoolean(p[4]);
                depo.randevuEkle(new Randevu(tc, sicil, tarihSaat, iptal));
                // Aktif randevuysa hasta ve doktorun takvimini doldurur.
                if (!iptal) {
                    Hasta hasta = depo.hastalar().bul(tc);
                    Doktor doktor = depo.doktorBulSicil(sicil);
                    if (hasta != null) {
                        hasta.randevuAl(tarihSaat);
                    }
                    if (doktor != null) {
                        doktor.randevuAl(tarihSaat);
                    }
                }
                break;
            default:
                throw new GecersizVeriException("Bilinmeyen kayit turu: " + p[0]);
        }
    }

    private static void satirYaz(BufferedWriter yazici, String satir) throws IOException {
        yazici.write(satir);
        yazici.newLine();
    }

    // Alan ayirici ; oldugu icin metindeki ; degistirilir.
    private static String temiz(String metin) {
        return Formatlayici.ayiriciTemizle(metin);
    }
}
