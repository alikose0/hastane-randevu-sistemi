package util;

// Sadece util paketinde kullanilan metin islemleri (erisim belirleyicisi yok).
class Formatlayici {

    // Ilk harfleri buyutur.
    static String adDuzelt(String metin) {
        String[] kelimeler = metin.trim().split(" ");
        String sonuc = "";
        for (String kelime : kelimeler) {
            if (kelime.isEmpty()) {
                continue;
            }
            if (!sonuc.isEmpty()) {
                sonuc += " ";
            }
            sonuc += kelime.substring(0, 1).toUpperCase() + kelime.substring(1).toLowerCase();
        }
        return sonuc;
    }

    // Telefondaki bosluk ve tireleri siler.
    static String telefonTemizle(String telefon) {
        return telefon.replace(" ", "").replace("-", "");
    }

    // Dosya ayirici ; oldugu icin metindeki ; isaretini degistirir.
    static String ayiriciTemizle(String metin) {
        if (metin.contains(";")) {
            return metin.replace(";", ",");
        }
        return metin;
    }
}
