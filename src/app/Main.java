package app;

import exception.GecersizVeriException;
import exception.YatakDoluException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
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
import service.HastaneServisi;
import service.OtomatikKayitThread;
import service.YatakServisi;
import service.YatakTahsisGorevi;
import util.Depo;
import util.DosyaIslemleri;
import util.Girdi;
import util.KonsolRenkleri;

// Programin baslangici, ana menu.
public class Main {

    private static final HastaneDeposu DEPO = HastaneDeposu.getInstance();
    private static final HastaneServisi servis = new HastaneServisi();

    public static void main(String[] args) {
        // Acilista kayitlari yukler.
        try {
            DosyaIslemleri.yukle(DEPO);
            System.out.println("Kayitlar dosyadan yuklendi.");
        } catch (IOException e) {
            KonsolRenkleri.hata("Dosya okunamadi: " + e.getMessage());
        }

        // 30 saniyede bir otomatik kayit yapan thread.
        OtomatikKayitThread kayitThread = new OtomatikKayitThread(DEPO, 30000);
        kayitThread.start();

        int secim;
        do {
            menuYazdir();
            secim = Girdi.intOku("Seciminiz: ");
            try {
                // Otomatik kayitla ayni anda veri degismesin diye kilit.
                synchronized (DEPO) {
                    switch (secim) {
                        case 1:
                            hastaMenusu();
                            break;
                        case 2:
                            doktorMenusu();
                            break;
                        case 3:
                            randevuMenusu();
                            break;
                        case 4:
                            yatakMenusu();
                            break;
                        case 5:
                            islemMenusu();
                            break;
                        case 6:
                            gecmisSorgula();
                            break;
                        case 7:
                            siralamaMenusu();
                            break;
                        case 8:
                            faturaMenusu();
                            break;
                        case 9:
                            kaydet();
                            break;
                        default:
                            KonsolRenkleri.hata("Gecersiz secim! 1-9 arasi bir sayi giriniz.");
                    }
                }
            } catch (GecersizVeriException e) {
                KonsolRenkleri.hata(e.getMessage());
            } catch (YatakDoluException e) {
                KonsolRenkleri.hata("Yatak ayrilamadi: " + e.getMessage());
            } catch (Exception e) {
                KonsolRenkleri.hata("Beklenmeyen hata: " + e.getMessage());
            }
        } while (secim != 9);

        // Cikista thread'in bitmesi beklenir.
        kayitThread.durdur();
        try {
            kayitThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("Program kapatildi.");
    }

    private static void menuYazdir() {
        System.out.println();
        KonsolRenkleri.baslik("===== HASTANE RANDEVU VE HASTA TAKIP SISTEMI =====");
        System.out.println("1- Hasta ekle / sil / guncelle / listele");
        System.out.println("2- Doktor ekle / brans listele");
        System.out.println("3- Randevu olustur / iptal");
        System.out.println("4- Servis yatak doluluk, yatis / taburcu");
        System.out.println("5- Muayene / ameliyat ekle");
        System.out.println("6- Hasta gecmisi ve randevu sorgula");
        System.out.println("7- Siralama");
        System.out.println("8- Fatura ve odeme");
        System.out.println("9- Kaydet ve cik");
    }

    private static void hastaMenusu() throws YatakDoluException {
        System.out.println("1- Ekle  2- Sil  3- Guncelle  4- Listele");
        int secim = Girdi.intOku("Secim: ", 1, 4);
        switch (secim) {
            case 1:
                hastaKaydet(Girdi.intOku("Hasta turu (1- Ayakta, 2- Yatan): ", 1, 2));
                break;
            case 2:
                if (servis.hastaSil(Girdi.longOku("Silinecek hastanin TC no: "))) {
                    KonsolRenkleri.basari("Hasta silindi.");
                } else {
                    KonsolRenkleri.hata("Bu TC ile hasta bulunamadi.");
                }
                break;
            case 3:
                hastaGuncelle();
                break;
            default:
                // Her hasta kendi turune gore ozetBilgi yazar.
                List<Hasta> hastalar = servis.tumHastalar();
                for (Hasta h : hastalar) {
                    System.out.println(h.ozetBilgi());
                }
                if (hastalar.isEmpty()) {
                    System.out.println("(kayitli hasta yok)");
                }
        }
    }

    // Ortak bilgiler okunur, sonra hasta turune gore kayit yapilir.
    private static void hastaKaydet(int tur) throws YatakDoluException {
        long tc = Girdi.longOku("TC kimlik no: ");
        String ad = Girdi.adOku("Ad: ");
        String soyad = Girdi.adOku("Soyad: ");
        int yas = Girdi.intOku("Yas: ", 0, 120);
        char cinsiyet = Girdi.cinsiyetOku();

        if (tur == 1) {
            String sikayet = Girdi.metinOku("Sikayet: ");
            String telefon = Girdi.telefonOku("Telefon: ");
            AyaktaHasta hasta = new AyaktaHasta(tc, ad, soyad, yas, cinsiyet, sikayet, telefon);
            servis.hastaEkle(hasta);
            KonsolRenkleri.basari("Ayakta hasta kaydedildi: " + hasta.tamAdGetir());
        } else {
            Depo.listele(YatakServisi.SERVIS_ADLARI);
            int servisNo = Girdi.intOku("Servis no: ", 1, YatakServisi.SERVIS_ADLARI.length);
            YatanHasta hasta = servis.yatanHastaKaydet(tc, ad, soyad, yas, cinsiyet, servisNo);
            KonsolRenkleri.basari(hasta.tamAdGetir() + " yatirildi. Servis: " + servisNo
                    + ", Yatak: " + hasta.getYatakNo());
        }
    }

    private static void hastaGuncelle() {
        Hasta hasta = servis.hastaBul(Girdi.longOku("Guncellenecek hastanin TC no: "));
        if (hasta == null) {
            KonsolRenkleri.hata("Bu TC ile hasta bulunamadi.");
            return;
        }
        System.out.println("Mevcut: " + hasta.ozetBilgi());
        hasta.setAd(Girdi.adOku("Yeni ad: "));
        hasta.setSoyad(Girdi.adOku("Yeni soyad: "));
        hasta.setYas(Girdi.intOku("Yeni yas: ", 0, 120));
        servis.hastaGuncelle(hasta);
        KonsolRenkleri.basari("Hasta guncellendi.");
    }

    private static void doktorMenusu() {
        System.out.println("1- Doktor ekle  2- Tum doktorlar  3- Brans gore listele");
        int secim = Girdi.intOku("Secim: ", 1, 3);
        if (secim == 1) {
            long tc = Girdi.longOku("TC kimlik no: ");
            String ad = Girdi.adOku("Ad: ");
            String soyad = Girdi.adOku("Soyad: ");
            int yas = Girdi.intOku("Yas: ", 25, 80);
            char cinsiyet = Girdi.cinsiyetOku();
            Brans brans = bransSec();
            double ucret = Girdi.doubleOku("Muayene ucreti (TL): ");
            Doktor doktor = new Doktor(tc, ad, soyad, yas, cinsiyet, brans, ucret, 4.0f);
            servis.doktorEkle(doktor);
            KonsolRenkleri.basari("Doktor eklendi. Sicil no: " + doktor.getSicilNo());
        } else if (secim == 2) {
            doktorlariYazdir(servis.tumDoktorlar());
        } else {
            doktorlariYazdir(servis.bransaGoreListele(bransSec()));
        }
    }

    private static Brans bransSec() {
        Brans[] bransler = Brans.values();
        Depo.listele(bransler);
        return bransler[Girdi.intOku("Brans no: ", 1, bransler.length) - 1];
    }

    private static void doktorlariYazdir(List<Doktor> doktorlar) {
        if (doktorlar.isEmpty()) {
            System.out.println("(doktor yok)");
        }
        doktorlar.forEach(d -> System.out.println(d.ozetBilgi()));
    }

    private static void randevuMenusu() {
        System.out.println("1- Randevu olustur  2- Randevu iptal et  3- Randevulari listele");
        int secim = Girdi.intOku("Secim: ", 1, 3);
        switch (secim) {
            case 1:
                doktorlariYazdir(servis.tumDoktorlar());
                long tc = Girdi.longOku("Hasta TC no: ");
                int sicil = Girdi.intOku("Doktor sicil no: ");
                LocalDateTime tarihSaat = Girdi.tarihSaatOku("Tarih ve saat (gg.aa.yyyy ss:dd): ");
                Randevu randevu = servis.randevuOlustur(tc, sicil, tarihSaat);
                KonsolRenkleri.basari("Randevu olusturuldu: " + servis.randevuBilgisi(randevu));
                break;
            case 2:
                servis.randevuIptal(Girdi.intOku("Iptal edilecek randevu no: "));
                KonsolRenkleri.basari("Randevu iptal edildi.");
                break;
            default:
                // Map uzerinde entrySet ile dolasir.
                for (Map.Entry<Long, List<Randevu>> kayit : DEPO.randevuHaritasi().entrySet()) {
                    System.out.println("Hasta " + kayit.getKey() + " (" + kayit.getValue().size() + " randevu):");
                    for (Randevu r : kayit.getValue()) {
                        System.out.println("   " + servis.randevuBilgisi(r));
                    }
                }
        }
    }

    private static void yatakMenusu() throws YatakDoluException {
        System.out.println("1- Doluluk plani  2- Yeni yatan hasta  3- Taburcu et  4- Es zamanli yatis simulasyonu");
        int secim = Girdi.intOku("Secim: ", 1, 4);
        switch (secim) {
            case 1:
                DEPO.getYatakServisi().doluluguGoster();
                break;
            case 2:
                hastaKaydet(2);
                break;
            case 3:
                Hasta hasta = servis.hastaBul(Girdi.longOku("Taburcu edilecek hastanin TC no: "));
                if (hasta instanceof YatanHasta) {
                    YatanHasta yatan = (YatanHasta) hasta; // instanceof ile guvenli donusum
                    servis.taburcuEt(yatan);
                    KonsolRenkleri.basari(yatan.tamAdGetir() + " taburcu edildi, yatak bosaldi.");
                } else {
                    KonsolRenkleri.hata("Bu TC ile yatan hasta bulunamadi.");
                }
                break;
            default:
                yatisSimulasyonu();
        }
    }

    // 3 yataklik serviste 5 hasta ayni anda yatak ister, her biri ayri thread.
    private static void yatisSimulasyonu() {
        YatakServisi deneme = new YatakServisi(1, 3);
        Thread[] threadler = new Thread[5];
        for (int i = 0; i < threadler.length; i++) {
            threadler[i] = new Thread(new YatakTahsisGorevi(deneme, "Hasta" + (i + 1)));
            threadler[i].start();
        }
        // Thread'lerin bitmesi beklenir.
        for (Thread t : threadler) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println("Simulasyon sonu doluluk:");
        deneme.doluluguGoster();
    }

    private static void islemMenusu() {
        System.out.println("1- Muayene ekle  2- Ameliyat ekle");
        int secim = Girdi.intOku("Secim: ", 1, 2);
        long tc = Girdi.longOku("Hasta TC no: ");
        doktorlariYazdir(servis.tumDoktorlar());
        int sicil = Girdi.intOku("Doktor sicil no: ");
        if (secim == 1) {
            String sikayet = Girdi.metinOku("Sikayet: ");
            String tani = Girdi.metinOku("Tani: ");
            String ilac = Girdi.metinOku("Ilac: ");
            Muayene m = servis.muayeneEkle(tc, sicil, sikayet, tani, ilac);
            KonsolRenkleri.basari("Muayene eklendi. Ucret: " + m.ucretHesapla() + " TL");
        } else {
            String ad = Girdi.metinOku("Ameliyat adi: ");
            int sure = Girdi.intOku("Sure (dakika): ");
            int risk = Girdi.intOku("Risk seviyesi (1-5): ");
            String anestezi = Girdi.metinOku("Anestezi turu: ");
            Ameliyat a = servis.ameliyatEkle(tc, sicil, ad, sure, risk, anestezi);
            KonsolRenkleri.basari("Ameliyat eklendi. Ucret: " + a.ucretHesapla() + " TL");
        }
    }

    private static void gecmisSorgula() {
        long tc = Girdi.longOku("Hasta TC no: ");
        Hasta hasta = servis.hastaBul(tc);
        if (hasta == null) {
            KonsolRenkleri.hata("Hasta bulunamadi.");
            return;
        }
        System.out.println(hasta.ozetBilgi());
        System.out.println("--- Islem gecmisi ---");
        for (TibbiIslem islem : hasta.getIslemler()) {
            if (islem instanceof Ameliyat) {
                Ameliyat a = (Ameliyat) islem;
                System.out.println(a + " | Anestezi: " + a.getAnesteziTuru());
            } else {
                System.out.println(islem);
            }
        }
        System.out.println("--- Randevular ---");
        for (Randevu r : servis.hastaRandevulari(tc)) {
            System.out.println(servis.randevuBilgisi(r));
        }
    }

    private static void siralamaMenusu() {
        System.out.println("1- Randevulari tarihe gore  2- Doktorlari ada gore  3- Islemleri ucrete gore");
        int secim = Girdi.intOku("Secim: ", 1, 3);
        switch (secim) {
            case 1:
                for (Randevu r : servis.randevulariTariheGoreSirala()) {
                    System.out.println(servis.randevuBilgisi(r));
                }
                break;
            case 2:
                doktorlariYazdir(servis.doktorlariAdaGoreSirala());
                break;
            default:
                List<TibbiIslem> islemler = servis.islemleriUcreteGoreSirala();
                Depo.listele(islemler);
                System.out.println("Toplam: " + Depo.toplamUcret(islemler) + " TL");
        }
    }

    private static void faturaMenusu() {
        System.out.println("1- Fatura goster  2- Odeme al");
        int secim = Girdi.intOku("Secim: ", 1, 2);
        long tc = Girdi.longOku("Hasta TC no: ");
        if (secim == 1) {
            System.out.println(servis.faturaYazdir(tc));
        } else {
            double kalan = servis.odemeAl(tc, Girdi.doubleOku("Odeme tutari (TL): "));
            KonsolRenkleri.basari("Odeme alindi. Kalan borc: " + kalan + " TL");
        }
    }

    private static void kaydet() {
        try {
            DosyaIslemleri.kaydet(DEPO);
            KonsolRenkleri.basari("Veriler dosyaya kaydedildi.");
        } catch (IOException e) {
            KonsolRenkleri.hata("Kaydetme hatasi: " + e.getMessage());
        } finally {
            System.out.println("(Kaydetme islemi tamamlandi)");
        }
    }
}
