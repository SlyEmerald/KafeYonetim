package model;

import exception.GecersizFiyatException;

/**
 * 3 Seviyeli Kalıtım Zincirinin 3. Basamağı: MenuUrunu -> Yiyecek -> AnaYemek.
 * Aynı zamanda birden fazla interface'i (SiparisEdilebilir ve IndirimUygulanabilir) implemente eder (Bölüm 6.3).
 */
public class AnaYemek extends Yiyecek implements IndirimUygulanabilir {
    private boolean aciliMi;
    private String garnitur;
    private double uygulananIndirimOrani;
    private char porsiyonTipi; // 'T': Tam, 'B': Buçuk (char primitive kullanımı)

    public AnaYemek(String ad, double temelFiyat, int kalori, int porsiyonGramaj, int sureDk, boolean aciliMi, String garnitur) {
        super(ad, temelFiyat, kalori, porsiyonGramaj, sureDk);
        this.aciliMi = aciliMi;
        setGarnitur(garnitur);
        this.uygulananIndirimOrani = 0.0;
        this.porsiyonTipi = 'T';
    }

    public void setGarnitur(String garnitur) {
        if (garnitur == null || garnitur.trim().isEmpty()) {
            throw new IllegalArgumentException("Garnitür bilgisi boş bırakılamaz!");
        }
        this.garnitur = garnitur;
    }

    public void setAciliMi(boolean aciliMi) { this.aciliMi = aciliMi; }
    public boolean isAciliMi() { return aciliMi; }
    public String getGarnitur() { return garnitur; }
    public double getUygulananIndirimOrani() { return uygulananIndirimOrani; }
    public char getPorsiyonTipi() { return porsiyonTipi; }
    public void setPorsiyonTipi(char porsiyonTipi) { this.porsiyonTipi = porsiyonTipi; }

    @Override
    public String kategoriGetir() {
        return "Ana Yemek";
    }

    @Override
    public double ozelServisUcretiHesapla() {
        return aciliMi ? 10.0 : 5.0; // Bölüm 3: Koşullu işleç (?:)
    }

    @Override
    public double kdvliFiyatHesapla() {
        // Bölüm 1.2: Üst sınıftaki protected kdvEkle metodunun kullanımı
        double kdvli = kdvEkle(VARSAYILAN_KDV) + ozelServisUcretiHesapla();
        return kdvli * (1.0 - uygulananIndirimOrani);
    }

    @Override
    public void indirimUygula(double oran) {
        if (oran < 0.0 || oran > 0.80) {
            throw new GecersizFiyatException("İndirim oranı %0 ile %80 (0.0 - 0.80) arasında olmalıdır!");
        }
        this.uygulananIndirimOrani = oran;
    }

    @Override
    public boolean indirimliMi() {
        return uygulananIndirimOrani > 0;
    }

    @Override
    public double indirimliFiyatGetir() {
        return kdvliFiyatHesapla();
    }

    @Override
    public String toString() {
        String aciBilgisi = aciliMi ? "Acılı" : "Acısız";
        return super.toString() + " [" + aciBilgisi + ", Garnitür: " + garnitur + "]";
    }
}
