package arayuz;

// Fatura kesilebilen siniflar icin.
public interface Faturalandirilabilir {

    // Toplam fatura tutari.
    double faturaTutariHesapla();

    // Kalan borc.
    double kalanBorcHesapla();

    // Odemeyi kaydeder.
    void odemeAl(double tutar);

    // Faturayi yazi olarak verir.
    String faturaYazdir();
}
