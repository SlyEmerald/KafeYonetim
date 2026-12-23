package service;

import model.Masa;
import model.SiparisDurumu;

/**
 * Bölüm 10: Thread sınıfını kalıtarak (extends Thread) arka planda mutfak siparişini hazırlayan Thread.
 */
public class MutfakZamanlayiciThread extends Thread {
    private final Masa masa;

    public MutfakZamanlayiciThread(Masa masa) {
        this.masa = masa;
    }

    @Override
    public void run() {
        try {
            System.out.println("\u001B[33m Masa-" + masa.getMasaNo() + " siparişleri hazırlanmaya başlandı...\u001B[0m");
            Thread.sleep(600); // Hazırlık simülasyonu (InterruptedException yönetilir)
            masa.setMutfakDurumu(SiparisDurumu.SERVIS_EDILDI);
            System.out.println("\u001B[32m Masa-" + masa.getMasaNo() + " siparişleri HAZIR! Garson servis etti.\u001B[0m");
        } catch (InterruptedException e) {
            System.err.println("Mutfak zamanlayıcısı kesintiye uğradı: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
}
