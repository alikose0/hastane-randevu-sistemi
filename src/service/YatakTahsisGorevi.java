package service;

import exception.YatakDoluException;

// Bir hastanin yatak istegi (Runnable).
public class YatakTahsisGorevi implements Runnable {

    private final YatakServisi yatakServisi;
    private final String hastaAdi;

    public YatakTahsisGorevi(YatakServisi yatakServisi, String hastaAdi) {
        this.yatakServisi = yatakServisi;
        this.hastaAdi = hastaAdi;
    }

    @Override
    public void run() {
        try {
            short yatakNo = yatakServisi.yatakAyir(1);
            System.out.println(hastaAdi + " -> " + yatakNo + " numarali yatak verildi.");
        } catch (YatakDoluException e) {
            System.out.println(hastaAdi + " -> yatak verilemedi: " + e.getMessage());
        }
    }
}
