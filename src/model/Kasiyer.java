package model;

import exception.GecersizVeriException;

/**
 * Calisan sinifindan tureyen ve kasa odemelerinden sorumlu kasiyer sinifi.
 */
public class Kasiyer extends Calisan {
    private int kasaNo;
    private int alinanOdemeSayisi;
    private String vardiya;
    private boolean yabanciDilBiliyorMu;

    // kasiyer nesnesini kasa no ve vardiya bilgisiyle olusturur
    public Kasiyer(String adSoyad, double maas, long tcKimlikNo, int kasaNo, String vardiya) {
        super(adSoyad, maas, tcKimlikNo);
        setKasaNo(kasaNo);
        setVardiya(vardiya);
        this.alinanOdemeSayisi = 0;
        this.yabanciDilBiliyorMu = true;
    }

    // her odeme alindiginda sayaci bir artirir
    public void islemSayisiArtir() {
        this.alinanOdemeSayisi++;
    }

    // kasa numarasini doner
    public int getKasaNo() {
        return kasaNo;
    }

    // kasa numarasini 1-10 araliginda kontrol eder
    public void setKasaNo(int kasaNo) {
        if (kasaNo < 1 || kasaNo > 10) {
            throw new GecersizVeriException("Kasa numarasi 1 ile 10 arasinda olmalidir!");
        }
        this.kasaNo = kasaNo;
    }

    // alinan odeme sayisini doner
    public int getAlinanOdemeSayisi() {
        return alinanOdemeSayisi;
    }

    // alinan odeme sayisini gunceller
    public void setAlinanOdemeSayisi(int alinanOdemeSayisi) {
        this.alinanOdemeSayisi = alinanOdemeSayisi;
    }

    // vardiya bilgisini doner
    public String getVardiya() {
        return vardiya;
    }

    // vardiya bilgisini kontrol edip atar
    public void setVardiya(String vardiya) {
        if (vardiya == null || vardiya.trim().isEmpty()) {
            throw new GecersizVeriException("Vardiya bilgisi bos olamaz!");
        }
        this.vardiya = vardiya.trim();
    }

    // yabanci dil bilip bilmedigini doner
    public boolean isYabanciDilBiliyorMu() {
        return yabanciDilBiliyorMu;
    }

    // yabanci dil durumunu gunceller
    public void setYabanciDilBiliyorMu(boolean yabanciDilBiliyorMu) {
        this.yabanciDilBiliyorMu = yabanciDilBiliyorMu;
    }

    // gorev tanimini kasa ve vardiya bilgisiyle doner
    @Override
    public String gorevTanimiGetir() {
        return "Kasiyer (Kasa #" + kasaNo + " - " + vardiya + ")";
    }

    // islem sayisi basina 30 TL prim hesaplar
    @Override
    public double primHesapla() {
        return (alinanOdemeSayisi * 30.0) * performansKatsayisiGetir();
    }

    // ust sinif bilgisine kesilen hesap sayisini ekler
    @Override
    public String toString() {
        return super.toString() + " | Kesilen Hesap: " + alinanOdemeSayisi;
    }
}