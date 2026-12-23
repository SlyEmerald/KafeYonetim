package model;

/**
 * 3 Seviyeli Kalıtım Zincirinin 2. Basamağı: MenuUrunu -> Yiyecek (Bölüm 6.1).
 */
public abstract class Yiyecek extends MenuUrunu {
    private int porsiyonGramaj;
    private boolean glutensizMi;
    private int hazirlanmaSuresiDk;
    private String mutfakBolumu;

    public Yiyecek(String ad, double temelFiyat, int kalori, int porsiyonGramaj, int hazirlanmaSuresiDk) {
        super(ad, temelFiyat, kalori);
        setPorsiyonGramaj(porsiyonGramaj);
        setHazirlanmaSuresiDk(hazirlanmaSuresiDk);
        this.glutensizMi = false;
        this.mutfakBolumu = "Ana Mutfak";
    }

    public void setPorsiyonGramaj(int porsiyonGramaj) {
        if (porsiyonGramaj < 10 || porsiyonGramaj > 3000) {
            throw new IllegalArgumentException("Gramaj 10g ile 3000g arasında olmalıdır!");
        }
        this.porsiyonGramaj = porsiyonGramaj;
    }

    public void setHazirlanmaSuresiDk(int hazirlanmaSuresiDk) {
        if (hazirlanmaSuresiDk <= 0 || hazirlanmaSuresiDk > 180) {
            throw new IllegalArgumentException("Hazırlanma süresi 1-180 dk arasında olmalıdır!");
        }
        this.hazirlanmaSuresiDk = hazirlanmaSuresiDk;
    }

    public void setGlutensizMi(boolean glutensizMi) {
        this.glutensizMi = glutensizMi;
    }

    public void setMutfakBolumu(String mutfakBolumu) {
        if (mutfakBolumu == null || mutfakBolumu.isEmpty()) {
            throw new IllegalArgumentException("Mutfak bölümü boş olamaz!");
        }
        this.mutfakBolumu = mutfakBolumu;
    }

    public int getPorsiyonGramaj() { return porsiyonGramaj; }
    public boolean isGlutensizMi() { return glutensizMi; }
    public int getHazirlanmaSuresiDk() { return hazirlanmaSuresiDk; }
    public String getMutfakBolumu() { return mutfakBolumu; }

    @Override
    public int hazirlanmaSuresiGetir() {
        return hazirlanmaSuresiDk;
    }

    @Override
    public String mutfakBilgisiGetir() {
        return mutfakBolumu + " (" + porsiyonGramaj + "g, ~" + hazirlanmaSuresiDk + " dk)";
    }

    @Override
    public String toString() {
        // Bölüm 6.1: super.metotAdi() çağrısı ile üst sınıf davranışını genişletme
        return super.toString() + String.format(" | %dg | %d dk", porsiyonGramaj, hazirlanmaSuresiDk);
    }
}
