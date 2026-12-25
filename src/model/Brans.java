package model;

// Doktor bransi, sabit liste oldugu icin enum.
public enum Brans {
    DAHILIYE("Dahiliye"),
    CERRAHI("Cerrahi"),
    ORTOPEDI("Ortopedi"),
    KARDIYOLOJI("Kardiyoloji");

    private final String gorunenAd;

    Brans(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    // Ekranda okunakli ad cikar.
    @Override
    public String toString() {
        return gorunenAd;
    }
}
