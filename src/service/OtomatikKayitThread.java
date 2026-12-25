package service;

import java.io.IOException;
import util.DosyaIslemleri;
import util.KonsolRenkleri;

// Verileri belli araliklarla dosyaya kaydeden thread (Thread'den turer).
public class OtomatikKayitThread extends Thread {

    private final HastaneDeposu depo;
    private final long beklemeMs;
    // volatile: durdur() cagrisi hemen gorulsun.
    private volatile boolean calisiyor = true;

    public OtomatikKayitThread(HastaneDeposu depo, long beklemeMs) {
        this.depo = depo;
        this.beklemeMs = beklemeMs;
        setDaemon(true); // program kapaninca bu thread de kapansin
    }

    @Override
    public void run() {
        while (calisiyor) {
            try {
                Thread.sleep(beklemeMs);
            } catch (InterruptedException e) {
                break; // durdur() cagrildi
            }
            // Menu ile ayni kilidi kullanir, kayit sirasinda veri degismez.
            synchronized (depo) {
                try {
                    DosyaIslemleri.kaydet(depo);
                    KonsolRenkleri.basari("\n[Otomatik kayit yapildi]");
                } catch (IOException e) {
                    KonsolRenkleri.hata("Otomatik kayit basarisiz: " + e.getMessage());
                }
            }
        }
    }

    public void durdur() {
        calisiyor = false;
        interrupt();
    }
}
