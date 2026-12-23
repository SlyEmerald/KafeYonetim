package model;

/**
 * Calisan soyut sınıfından türeyen Kasiyer alt sınıfı.
 */
public class Kasiyer extends Calisan {
    private int kasaNo;
    private int alinanOdemeSayisi;
    private String vardiya;
    private boolean yabanciDilBiliyorMu;

    public Kasiyer(String adSoyad, double maas, long tcKimlikNo, int kasaNo, String vardiya) {
        super(adSoyad, maas, tcKimlikNo);
        this.kasaNo = kasaNo;
        this.vardiya = vardiya;
        this.alinanOdemeSayisi = 0;
        this.yabanciDilBiliyorMu = true;
    }

    public void islemSayisiArtir() {
        this.alinanOdemeSayisi++;
    }

    public int getKasaNo() { return kasaNo; }
    public void setKasaNo(int kasaNo) { this.kasaNo = kasaNo; }
    public int getAlinanOdemeSayisi() { return alinanOdemeSayisi; }
    public void setAlinanOdemeSayisi(int s) { this.alinanOdemeSayisi = s; }
    public String getVardiya() { return vardiya; }
    public void setVardiya(String vardiya) { this.vardiya = vardiya; }
    public boolean isYabanciDilBiliyorMu() { return yabanciDilBiliyorMu; }
    public void setYabanciDilBiliyorMu(boolean y) { this.yabanciDilBiliyorMu = y; }

    @Override
    public String gorevTanimiGetir() {
        return "Kasiyer (Kasa #" + kasaNo + " - " + vardiya + ")";
    }

    @Override
    public double primHesapla() {
        return alinanOdemeSayisi * 30.0;
    }
}
