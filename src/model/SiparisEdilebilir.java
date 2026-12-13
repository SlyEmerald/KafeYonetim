package model;

/**
 * Menuden siparis verilebilen her urunun uymasi gereken arayuz.
 */
public interface SiparisEdilebilir {
    // kdv dahil son satis fiyatini hesaplar
    double kdvliFiyatHesapla();

    // urunun tahmini hazirlanma suresini dakika olarak verir
    int hazirlanmaSuresiGetir();

    // mutfak veya bar icin hazirlama bilgisini doner
    String mutfakBilgisiGetir();
}