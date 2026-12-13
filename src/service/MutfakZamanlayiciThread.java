package service;

import model.Masa;
import model.SiparisDurumu;

/**
 * Siparis geldikten sonra mutfakta hazirlanma surecini arka planda yoneten Thread sinifi.
 */
public class MutfakZamanlayiciThread extends Thread {
    private final Masa masa;

    // siparisi hazirlanacak masayi alir
    public MutfakZamanlayiciThread(Masa masa) {
        this.masa = masa;
    }

    // mutfak bildirim kuyruguna ekleme yapip hazirlama suresi kadar bekler
    @Override
    public void run() {
        try {
            RestoranYonetimi.getInstance().mutfakBildirimiEkle("Masa-" + masa.getMasaNo() + " siparisi alindi.");
            System.out.println("\u001B[33m[MUTFAK] Masa-" + masa.getMasaNo() + " siparisleri ocakta hazirlaniyor...\u001B[0m");
            Thread.sleep(600);
            masa.setMutfakDurumu(SiparisDurumu.SERVIS_EDILDI);
            RestoranYonetimi.getInstance().mutfakBildirimiEkle("Masa-" + masa.getMasaNo() + " servis edildi.");
            System.out.println("\u001B[32m[MUTFAK] Masa-" + masa.getMasaNo() + " siparisleri HAZIR! Masaya servis edildi.\u001B[0m");
        } catch (InterruptedException e) {
            System.err.println("Mutfak zamanlayicisi kesintiye ugradi: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
}