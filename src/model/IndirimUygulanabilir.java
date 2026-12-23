package model;

/**
 * İndirim yapılabilen ürünler için arayüz (En az 3 metot - Bölüm 6.3).
 */
public interface IndirimUygulanabilir {
    void indirimUygula(double oran);
    boolean indirimliMi();
    double indirimliFiyatGetir();
}
