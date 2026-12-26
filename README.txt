BMT-209 Nesne Yonelimli Programlama - Donem Projesi
Proje: Hastane Randevu ve Hasta Takip Sistemi

Ogrenci: Muhammed Ali Kose - 25181617024 (1. sube)

YouTube video: https://youtu.be/gVNgmXsRu1o?si=QNmvE1-deo-ZoZ6h
GitHub: https://github.com/alikose0/hastane-randevu-sistemi

Java surumu: Java 21 ile yazildi ve denendi. Java 8 ve ustunde de calisir.

Derleme ve calistirma
Komutlar src ve veri klasorlerinin oldugu ana klasorden calistirilir.

Windows:
  mkdir out
  javac -encoding UTF-8 -d out src\exception\*.java src\arayuz\*.java src\model\*.java src\util\*.java src\service\*.java src\app\*.java
  java -cp out app.Main

Linux / macOS:
  mkdir -p out
  javac -encoding UTF-8 -d out src/exception/*.java src/arayuz/*.java src/model/*.java src/util/*.java src/service/*.java src/app/*.java
  java -cp out app.Main

Paketler
app       : Main (ana menu)
model     : Kisi, Hasta, YatanHasta, AyaktaHasta, Doktor, TibbiIslem, Muayene, Ameliyat, Randevu, Brans
arayuz    : RandevuAlinabilir, Faturalandirilabilir
service   : HastaneDeposu, HastaneServisi, YatakServisi, OtomatikKayitThread, YatakTahsisGorevi
util      : Girdi, DosyaIslemleri, Depo, Formatlayici, KonsolRenkleri
exception : YatakDoluException, GecersizVeriException

Notlar
- Veriler veri/kayitlar.txt dosyasinda tutulur. Program acilirken okunur, menuden 9 ile cikarken ve 30 saniyede bir yazilir.
- TC kimlik no 11 haneli olmali ve son hanesi cift olmali (ornek: 12345678902).
- Tarih bicimi: gg.aa.yyyy ss:dd (ornek: 05.01.2027 10:00)
