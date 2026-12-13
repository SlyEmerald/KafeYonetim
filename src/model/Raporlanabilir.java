package model;

/**
 * Gun sonu raporlarinda ozeti cikarilabilen siniflar icin arayuz.
 */
public interface Raporlanabilir {
    // rapor basligini doner
    String raporBasligiGetir();

    // rapor icinde gorunecek tek satirlik veriyi hazirlar
    String raporSatiriOlustur();

    // kisa ozet bilgisini dondurur
    String ozetBilgiGetir();
}