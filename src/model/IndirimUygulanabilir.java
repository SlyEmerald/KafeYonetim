package model;

/**
 * Kampanya veya kuponla indirim yapilabilen urunler icin arayuz.
 */
public interface IndirimUygulanabilir {
    // 0 ile 1 arasinda indirim orani uygular
    void indirimUygula(double oran);

    // urunde su an aktif indirim var mi kontrol eder
    boolean indirimliMi();

    // indirim dusulmus son fiyati doner
    double indirimliFiyatGetir();
}