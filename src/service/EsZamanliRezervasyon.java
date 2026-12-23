package service;

import exception.MasaDoluException;

/**
 * Bölüm 10: Runnable arayüzünü implemente ederek eş zamanlı masa açma/rezervasyon denemesi yapan sınıf.
 */
public class EsZamanliRezervasyon implements Runnable {
    private final String garsonAdi;
    private final int hedefMasaNo;

    public EsZamanliRezervasyon(String garsonAdi, int hedefMasaNo) {
        this.garsonAdi = garsonAdi;
        this.hedefMasaNo = hedefMasaNo;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(100);
            RestoranYonetimi.getInstance().senkronizeMasaAc(hedefMasaNo, garsonAdi);
        } catch (MasaDoluException e) {
            System.out.println("\u001B[31m[ÇAKIŞMA ÖNLENDİ - " + garsonAdi + "] " + e.getMessage() + "\u001B[0m");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
