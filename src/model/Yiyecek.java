package model;

import exception.GecersizVeriException;

/**
 * MenuUrunu sinifindan turetilen yemek ve tatlilarin soyut ara sinifi.
 */
public abstract class Yiyecek extends MenuUrunu {
    private int porsiyonGramaj;
    private boolean glutensizMi;
    private int hazirlanmaSuresiDk;
    private String mutfakBolumu;

    // yiyeceklerin ortak gramaj ve hazirlanma suresi alanlarini baslatir
    public Yiyecek(String ad, double temelFiyat, int kalori, int porsiyonGramaj, int hazirlanmaSuresiDk) {
        super(ad, temelFiyat, kalori);
        setPorsiyonGramaj(porsiyonGramaj);
        setHazirlanmaSuresiDk(hazirlanmaSuresiDk);
        this.glutensizMi = false;
        this.mutfakBolumu = "Ana Mutfak";
    }

    // yemegin nasil pisirildigini alt siniflar yazar
    public abstract String pisirmeYontemiGetir();

    // vejetaryen olup olmadigini alt siniflar belirler
    public abstract boolean vejetaryenMi();

    // gramaj bilgisini sinir kontroluyle atar
    public void setPorsiyonGramaj(int porsiyonGramaj) {
        if (porsiyonGramaj < 10 || porsiyonGramaj > 3000) {
            throw new GecersizVeriException("Gramaj 10g ile 3000g arasinda olmalidir!");
        }
        this.porsiyonGramaj = porsiyonGramaj;
    }

    // hazirlanma suresini dakika cinsinden kontrol edip atar
    public void setHazirlanmaSuresiDk(int hazirlanmaSuresiDk) {
        if (hazirlanmaSuresiDk <= 0 || hazirlanmaSuresiDk > 180) {
            throw new GecersizVeriException("Hazirlanma suresi 1-180 dk arasinda olmalidir!");
        }
        this.hazirlanmaSuresiDk = hazirlanmaSuresiDk;
    }

    // glutensiz bilgisini ayarlar
    public void setGlutensizMi(boolean glutensizMi) {
        this.glutensizMi = glutensizMi;
    }

    // yemegin cikacagi mutfak kismini dogrular
    public void setMutfakBolumu(String mutfakBolumu) {
        if (mutfakBolumu == null || mutfakBolumu.trim().isEmpty()) {
            throw new GecersizVeriException("Mutfak bolumu bos birakilamaz!");
        }
        this.mutfakBolumu = mutfakBolumu.trim();
    }

    // porsiyon gramajini doner
    public int getPorsiyonGramaj() {
        return porsiyonGramaj;
    }

    // glutensiz mi bilgisini doner
    public boolean isGlutensizMi() {
        return glutensizMi;
    }

    // hazirlanma suresini doner
    public int getHazirlanmaSuresiDk() {
        return hazirlanmaSuresiDk;
    }

    // mutfak bolumunu doner
    public String getMutfakBolumu() {
        return mutfakBolumu;
    }

    // SiparisEdilebilir arayuzunden gelen sure metodu
    @Override
    public int hazirlanmaSuresiGetir() {
        return hazirlanmaSuresiDk;
    }

    // SiparisEdilebilir arayuzunden gelen mutfak ozeti
    @Override
    public String mutfakBilgisiGetir() {
        return mutfakBolumu + " (" + porsiyonGramaj + "g, " + pisirmeYontemiGetir() + ", ~" + hazirlanmaSuresiDk + " dk)";
    }

    // ust siniftaki toString ciktisina gramaj ve sure bilgisini ekler
    @Override
    public String toString() {
        return super.toString() + String.format(" | %dg | %d dk", porsiyonGramaj, hazirlanmaSuresiDk);
    }
}