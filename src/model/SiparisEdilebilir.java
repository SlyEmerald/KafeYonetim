package model;

/**
 * Sipariş edilebilen menü öğeleri için temel sözleşme (En az 3 metot - Bölüm 6.3).
 */
public interface SiparisEdilebilir {
    double kdvliFiyatHesapla();
    int hazirlanmaSuresiGetir();
    String mutfakBilgisiGetir();
}
