package model;

import exception.GecersizFiyatException;
import java.util.Objects;

/**
 * Tüm menü ürünlerinin soyut üst sınıfı (Bölüm 6.2 & Bölüm 8.2 Comparable).
 */
public abstract class MenuUrunu implements SiparisEdilebilir, Comparable<MenuUrunu> {
    // Bölüm 5: static alan ve static final sabit
    private static int urunSayaci = 100;
    public static final double VARSAYILAN_KDV = 0.10;

    // Bölüm 4: En az 4 private alan ve final kayıt numarası
    private final String urunKodu;
    private String ad;
    private double temelFiyat;
    private int kalori;
    private boolean stoktaVarMi;

    // Constructor 1
    public MenuUrunu(String ad, double temelFiyat, int kalori) {
        this.urunKodu = "URN-" + (++urunSayaci);
        setAd(ad);
        setTemelFiyat(temelFiyat);
        setKalori(kalori);
        this.stoktaVarMi = true;
    }

    // Constructor 2 (Constructor Overloading & this(...) çağrısı - Bölüm 4)
    public MenuUrunu(String ad, double temelFiyat) {
        this(ad, temelFiyat, 250);
    }

    // Bölüm 5: static metot
    public static int getToplamUrunSayisi() {
        return urunSayaci - 100;
    }

    // Bölüm 6.2: En az 2 abstract metot
    public abstract String kategoriGetir();
    public abstract double ozelServisUcretiHesapla();

    // Bölüm 6.2: Somut metot ve Bölüm 1.2: protected metot (sadece alt sınıflar kullanır)
    protected double kdvEkle(double kdvOrani) {
        return this.temelFiyat * (1.0 + kdvOrani);
    }

    public String kisaBilgiVer() {
        return urunKodu + " - " + ad + " (" + String.format("%.2f", kdvliFiyatHesapla()) + " TL)";
    }

    // Bölüm 4: Setter'larda null, aralık kontrolü ve Exception fırlatma
    public void setAd(String ad) {
        if (ad == null || ad.trim().isEmpty()) {
            throw new IllegalArgumentException("Ürün adı boş veya null olamaz!");
        }
        this.ad = ad.trim();
    }

    public void setTemelFiyat(double temelFiyat) {
        if (temelFiyat <= 0 || temelFiyat > 50000) {
            throw new GecersizFiyatException("Ürün fiyatı 0 ile 50.000 TL arasında olmalıdır! Girilen: " + temelFiyat);
        }
        this.temelFiyat = temelFiyat;
    }

    public void setKalori(int kalori) {
        if (kalori < 0 || kalori > 5000) {
            throw new IllegalArgumentException("Kalori değeri 0-5000 aralığında olmalıdır!");
        }
        this.kalori = kalori;
    }

    public void setStoktaVarMi(boolean stoktaVarMi) {
        this.stoktaVarMi = stoktaVarMi;
    }

    // Getter metotları (urunKodu final olduğu için setter'ı yoktur - Bölüm 4)
    public String getUrunKodu() { return urunKodu; }
    public String getAd() { return ad; }
    public double getTemelFiyat() { return temelFiyat; }
    public int getKalori() { return kalori; }
    public boolean isStoktaVarMi() { return stoktaVarMi; }

    // Bölüm 8.2: Doğal sıralama (Fiyata göre artan)
    @Override
    public int compareTo(MenuUrunu diger) {
        return Double.compare(this.kdvliFiyatHesapla(), diger.kdvliFiyatHesapla());
    }

    // Bölüm 4: equals ve hashCode override (HashSet/HashMap kullanımı için)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MenuUrunu)) return false;
        MenuUrunu menuUrunu = (MenuUrunu) o;
        return Objects.equals(ad.toLowerCase(), menuUrunu.ad.toLowerCase());
    }

    @Override
    public int hashCode() {
        return Objects.hash(ad.toLowerCase());
    }

    @Override
    public String toString() {
        return String.format("[%s] %-18s | Kategori: %-10s | Fiyat: %7.2f TL | %4d kcal",
                urunKodu, ad, kategoriGetir(), kdvliFiyatHesapla(), kalori);
    }
}
