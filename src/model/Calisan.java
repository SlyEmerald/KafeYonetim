package model;

import exception.GecersizFiyatException;
import exception.GecersizVeriException;

/**
 * Restoran personelinin ortak ozelliklerini tutan soyut ust sinif.
 */
public abstract class Calisan implements Raporlanabilir {
    private static int calisanSayaci = 1;
    public static final double ASGARI_TABAN_MAAS = 22000.0;

    private final int sicilNo;
    private String adSoyad;
    private double maas;
    private long tcKimlikNo;

    // tum bilgilerle yeni bir calisan olusturur
    public Calisan(String adSoyad, double maas, long tcKimlikNo) {
        this.sicilNo = calisanSayaci++;
        setAdSoyad(adSoyad);
        setMaas(maas);
        setTcKimlikNo(tcKimlikNo);
    }

    // maas verilmezse stajyer/taban maasla baslatir
    public Calisan(String adSoyad, long tcKimlikNo) {
        this(adSoyad, ASGARI_TABAN_MAAS, tcKimlikNo);
    }

    // kac calisan tanimlandigini doner
    public static int getToplamCalisanSayisi() {
        return calisanSayaci - 1;
    }

    // her personelin gorev tanimi kendi sinifinda yazilir
    public abstract String gorevTanimiGetir();

    // prim hesabi personelin rolune gore degisir
    public abstract double primHesapla();

    // kart basim formati alt siniflarda degistirilmesin diye final yaptik
    public final String kimlikKartBilgisi() {
        return "Sicil: #" + sicilNo + " | " + adSoyad + " (" + gorevTanimiGetir() + ")";
    }

    // alt siniflarin prim katsayisini gorebilmesi icin protected yardimci metot
    protected double performansKatsayisiGetir() {
        return maas >= 26000 ? 1.15 : 1.0;
    }

    // taban maasla primi toplayip toplam aylik geliri hesaplar
    public double toplamGelirHesapla() {
        return maas + primHesapla();
    }

    // ad soyad uzunlugunu kontrol edip kaydeder
    public void setAdSoyad(String adSoyad) {
        if (adSoyad == null || adSoyad.trim().length() < 3) {
            throw new GecersizVeriException("Calisan adi en az 3 karakter olmalidir!");
        }
        this.adSoyad = adSoyad.trim();
    }

    // maasin asgari taban ucretten dusuk olmasini engeller
    public void setMaas(double maas) {
        if (maas < ASGARI_TABAN_MAAS) {
            throw new GecersizFiyatException("Maas taban ucretten (" + ASGARI_TABAN_MAAS + " TL) dusuk olamaz!");
        }
        this.maas = maas;
    }

    // tc kimlik numarasini 11 hane olacak sekilde kontrol eder
    public void setTcKimlikNo(long tcKimlikNo) {
        if (tcKimlikNo < 10000000000L || tcKimlikNo > 99999999999L) {
            throw new GecersizVeriException("TC Kimlik No 11 haneli olmalidir!");
        }
        this.tcKimlikNo = tcKimlikNo;
    }

    // sicil numarasini doner
    public int getSicilNo() {
        return sicilNo;
    }

    // ad soyadi doner
    public String getAdSoyad() {
        return adSoyad;
    }

    // taban maasi doner
    public double getMaas() {
        return maas;
    }

    // tc kimlik numarasini doner
    public long getTcKimlikNo() {
        return tcKimlikNo;
    }

    // rapor basligini doner
    @Override
    public String raporBasligiGetir() {
        return "Personel Maas ve Prim Raporu";
    }

    // rapor satirini olusturur
    @Override
    public String raporSatiriOlustur() {
        return kimlikKartBilgisi() + " -> Toplam: " + String.format("%.2f TL", toplamGelirHesapla());
    }

    // ozet bilgi doner
    @Override
    public String ozetBilgiGetir() {
        return adSoyad + " [" + gorevTanimiGetir() + "]";
    }

    // calisan bilgisini yazdirir
    @Override
    public String toString() {
        return kimlikKartBilgisi() + " | Toplam Maas: " + String.format("%.2f TL", toplamGelirHesapla());
    }
}