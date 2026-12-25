package arayuz;

import java.time.LocalDateTime;

// Randevu alabilen siniflar icin.
public interface RandevuAlinabilir {

    // Verilen saat bos mu?
    boolean musaitMi(LocalDateTime tarihSaat);

    // Bos ise randevuyu ekler.
    boolean randevuAl(LocalDateTime tarihSaat);

    // Randevuyu siler.
    boolean randevuIptal(LocalDateTime tarihSaat);
}
