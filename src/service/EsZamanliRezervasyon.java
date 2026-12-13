package service;

import exception.MasaDoluException;

/**
 * Iki garsonun ayni anda ayni masayi acmaya calismasini simule eden Runnable sinifi.
 */
public class EsZamanliRezervasyon implements Runnable {
    private final String garsonAdi;
    private final int hedefMasaNo;

    // rezervasyonu yapacak garson adi ve masa numarasini alir
    public EsZamanliRezervasyon(String garsonAdi, int hedefMasaNo) {
        this.garsonAdi = garsonAdi;
        this.hedefMasaNo = hedefMasaNo;
    }

    // thread calisinca kisa bir gecikmeden sonra senkronize masa acmayi dener
    @Override
    public void run() {
        try {
            Thread.sleep(100);
            RestoranYonetimi.getInstance().senkronizeMasaAc(hedefMasaNo, garsonAdi);
        } catch (MasaDoluException e) {
            System.out.println("\u001B[31m[CAKISMA ONLENDI - " + garsonAdi + "] " + e.getMessage() + "\u001B[0m");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}