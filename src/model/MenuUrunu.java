package model;

import exception.GecersizFiyatException;
import exception.GecersizVeriException;
import java.util.Locale;
import java.util.Objects;

/**
 * Menudeki tum yiyecek ve iceceklerin ortak ozelliklerini tutan soyut ust sinif.
 */
public abstract class MenuUrunu implements SiparisEdilebilir, Comparable<MenuUrunu> {
    private static int urunSayaci = 100;
    public static final double VARSAYILAN_KDV = 0.10;

    // final yaptik cunku urun kodu olusturulduktan sonra degismesin
    private final String urunKodu;
    private String ad;
    private double temelFiyat;
    private int kalori;
    private boolean stoktaVarMi;

    // urunun tum temel bilgilerini alarak nesne olusturur
    public MenuUrunu(String ad, double temelFiyat, int kalori) {
        this.urunKodu = "URN-" + (++urunSayaci);
        setAd(ad);
        setTemelFiyat(temelFiyat);
        setKalori(kalori);
        this.stoktaVarMi = true;
    }

    // kalori verilmezse varsayilan 250 kcal ile urunu olusturur
    public MenuUrunu(String ad, double temelFiyat) {
        this(ad, temelFiyat, 250);
    }

    // sistemde o ana kadar kac tane urun olusturuldugunu doner
    public static int getToplamUrunSayisi() {
        return urunSayaci - 100;
    }

    // urunun kategorisini alt siniflar belirler
    public abstract String kategoriGetir();

    // servise ozel ek ucret varsa alt siniflar hesaplar
    public abstract double ozelServisUcretiHesapla();

    // dosyaya yazarken her alt sinif kendi formatini uretsin diye soyut yaptik
    public abstract String dosyaSatirinaCevir();

    // sadece alt siniflar fiyatin ustune kdv ekleyebilsin diye protected biraktik
    protected double kdvEkle(double kdvOrani) {
        return this.temelFiyat * (1.0 + kdvOrani);
    }

    // listelerde hizli gostermek icin kisa ozet stringi doner
    public String kisaBilgiVer() {
        return urunKodu + " - " + ad + " (" + String.format("%.2f", kdvliFiyatHesapla()) + " TL)";
    }

    // urun adini bos veya noktali virgul iceriyorsa duzelterek kaydeder
    public void setAd(String ad) {
        if (ad == null || ad.trim().isEmpty()) {
            throw new GecersizVeriException("Urun adi bos birakilamaz!");
        }
        // dosya ayiraci olan ';' karakteri bozulmasin diye temizliyoruz
        this.ad = ad.trim().replace(";", ",");
    }

    // fiyatin sifirdan buyuk ve mantikli aralikta olmasini kontrol eder
    public void setTemelFiyat(double temelFiyat) {
        if (temelFiyat <= 0 || temelFiyat > 50000) {
            throw new GecersizFiyatException("Fiyat 0 ile 50.000 TL arasinda olmali! Girilen: " + temelFiyat);
        }
        this.temelFiyat = temelFiyat;
    }

    // kalori degerini 0-5000 araliginda kontrol eder
    public void setKalori(int kalori) {
        if (kalori < 0 || kalori > 5000) {
            throw new GecersizVeriException("Kalori degeri 0 ile 5000 arasinda olmalidir!");
        }
        this.kalori = kalori;
    }

    // stok durumunu gunceller
    public void setStoktaVarMi(boolean stoktaVarMi) {
        this.stoktaVarMi = stoktaVarMi;
    }

    // urun kodunu doner (final oldugu icin setter koymadik)
    public String getUrunKodu() {
        return urunKodu;
    }

    // urun adini doner
    public String getAd() {
        return ad;
    }

    // kdv haric temel fiyati doner
    public double getTemelFiyat() {
        return temelFiyat;
    }

    // kalori bilgisini doner
    public int getKalori() {
        return kalori;
    }

    // urunun stokta olup olmadigini doner
    public boolean isStoktaVarMi() {
        return stoktaVarMi;
    }

    // fiyata gore kucukten buyuge dogal siralama yapar
    @Override
    public int compareTo(MenuUrunu diger) {
        int fiyatFarki = Double.compare(this.kdvliFiyatHesapla(), diger.kdvliFiyatHesapla());
        if (fiyatFarki != 0) {
            return fiyatFarki;
        }
        return this.ad.compareToIgnoreCase(diger.ad);
    }

    // ayni isimde urunler HashSet'e iki kez eklenmesin diye equals'i ezdik
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MenuUrunu)) return false;
        MenuUrunu menuUrunu = (MenuUrunu) o;
        Locale tr = Locale.forLanguageTag("tr-TR");
        String ad1 = this.ad == null ? "" : this.ad.toLowerCase(tr);
        String ad2 = menuUrunu.ad == null ? "" : menuUrunu.ad.toLowerCase(tr);
        return Objects.equals(ad1, ad2);
    }

    // equals ile uyumlu calissin diye Turkce kucuk harfe cevirip hash uretiyoruz
    @Override
    public int hashCode() {
        Locale tr = Locale.forLanguageTag("tr-TR");
        return Objects.hash(ad == null ? "" : ad.toLowerCase(tr));
    }

    // urunun temel bilgilerini duzenli sekilde yazdirir
    @Override
    public String toString() {
        return String.format("[%s] %-18s | Kategori: %-9s | Fiyat: %7.2f TL | %4d kcal",
                urunKodu, ad, kategoriGetir(), kdvliFiyatHesapla(), kalori);
    }
}