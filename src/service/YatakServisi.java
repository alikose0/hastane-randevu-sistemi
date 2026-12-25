package service;

import exception.GecersizVeriException;
import exception.YatakDoluException;

// Servislerdeki yatak doluluk plani (true dolu, false bos).
public class YatakServisi {

    public static final int VARSAYILAN_YATAK_SAYISI = 10;

    // Servis adlari, static blokta doldurulur.
    public static final String[] SERVIS_ADLARI;

    static {
        SERVIS_ADLARI = new String[]{"Dahiliye", "Cerrahi", "Ortopedi"};
    }

    // Satir servis, sutun yatak (iki boyutlu dizi).
    private boolean[][] yatakPlani;

    // 3 servis, her birinde 10 yatak.
    public YatakServisi() {
        this(SERVIS_ADLARI.length, VARSAYILAN_YATAK_SAYISI);
    }

    // Simulasyon icin farkli boyutta plan.
    public YatakServisi(int servisSayisi, int yatakSayisi) {
        yatakPlani = new boolean[servisSayisi][yatakSayisi];
    }

    // Ilk bos yatagi ayirir. synchronized: iki thread ayni yatagi almasin.
    public synchronized short yatakAyir(int servisNo) throws YatakDoluException {
        boolean[] servis = yatakPlani[servisNo - 1];
        for (int i = 0; i < servis.length; i++) {
            if (!servis[i]) {
                islemSuresiBekle();
                servis[i] = true;
                return (short) (i + 1);
            }
        }
        throw new YatakDoluException(servisNo + ". serviste bos yatak yok!");
    }

    // Dosyadan okurken dolu yatagi isaretler.
    public synchronized void yatakDoldur(int servisNo, short yatakNo) {
        try {
            yatakPlani[servisNo - 1][yatakNo - 1] = true;
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new GecersizVeriException("Gecersiz servis veya yatak no: " + servisNo + "/" + yatakNo);
        }
    }

    // Yatagi bosaltir.
    public synchronized void yatakBosalt(int servisNo, short yatakNo) {
        try {
            yatakPlani[servisNo - 1][yatakNo - 1] = false;
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new GecersizVeriException("Gecersiz servis veya yatak no: " + servisNo + "/" + yatakNo);
        }
    }

    // Doluluk planini yazar, [X] dolu.
    public synchronized void doluluguGoster() {
        for (int i = 0; i < yatakPlani.length; i++) {
            String ad = i < SERVIS_ADLARI.length ? SERVIS_ADLARI[i] : "Servis " + (i + 1);
            System.out.print((i + 1) + "- " + ad + " : ");
            for (int j = 0; j < yatakPlani[i].length; j++) {
                System.out.print(yatakPlani[i][j] ? "[X]" : "[ ]");
            }
            System.out.println();
        }
    }

    // Islem suresini taklit eden kisa bekleme.
    private void islemSuresiBekle() {
        try {
            Thread.sleep(20);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
