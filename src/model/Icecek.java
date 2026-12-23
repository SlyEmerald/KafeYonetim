package model;

/**
 * MenuUrunu -> Icecek alt sınıfı.
 */
public class Icecek extends MenuUrunu {
    private boolean sogukMu;
    private short hacimMl; // short primitive kullanımı
    private boolean asitliMi;
    private char boy;      // 'K', 'O', 'B'

    public Icecek(String ad, double temelFiyat, int kalori, boolean sogukMu, short hacimMl, char boy) {
        super(ad, temelFiyat, kalori);
        this.sogukMu = sogukMu;
        setHacimMl(hacimMl);
        this.asitliMi = false;
        this.boy = boy;
    }

    public void setHacimMl(short hacimMl) {
        if (hacimMl < 50 || hacimMl > 2500) {
            throw new IllegalArgumentException("İçecek hacmi 50ml ile 2500ml arasında olmalıdır!");
        }
        this.hacimMl = hacimMl;
    }

    public boolean isSogukMu() { return sogukMu; }
    public void setSogukMu(boolean sogukMu) { this.sogukMu = sogukMu; }
    public short getHacimMl() { return hacimMl; }
    public boolean isAsitliMi() { return asitliMi; }
    public void setAsitliMi(boolean asitliMi) { this.asitliMi = asitliMi; }
    public char getBoy() { return boy; }
    public void setBoy(char boy) { this.boy = boy; }

    @Override
    public String kategoriGetir() {
        return "İçecek";
    }

    @Override
    public double ozelServisUcretiHesapla() {
        return boy == 'B' ? 15.0 : (boy == 'O' ? 7.5 : 0.0);
    }

    @Override
    public double kdvliFiyatHesapla() {
        return kdvEkle(0.10) + ozelServisUcretiHesapla();
    }

    @Override
    public int hazirlanmaSuresiGetir() {
        return 3;
    }

    @Override
    public String mutfakBilgisiGetir() {
        return "Bar Bölümü (" + hacimMl + "ml, " + (sogukMu ? "Soğuk" : "Sıcak") + ")";
    }

    @Override
    public String toString() {
        return super.toString() + " [" + hacimMl + "ml, Boy: " + boy + "]";
    }
}
