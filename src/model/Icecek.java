package model;

import exception.GecersizVeriException;
import java.util.Locale;

/**
 * Menudeki sicak ve soguk icecekleri temsil eden sinif.
 */
public class Icecek extends MenuUrunu {
    private boolean sogukMu;
    private short hacimMl;
    private boolean asitliMi;
    private char boy;

    // icecek nesnesini hacim ve boy bilgisiyle olusturur
    public Icecek(String ad, double temelFiyat, int kalori, boolean sogukMu, short hacimMl, char boy) {
        super(ad, temelFiyat, kalori);
        this.sogukMu = sogukMu;
        setHacimMl(hacimMl);
        this.asitliMi = false;
        setBoy(boy);
    }

    // mililitre degerini sinirlar icinde kontrol eder
    public void setHacimMl(short hacimMl) {
        if (hacimMl < 50 || hacimMl > 2500) {
            throw new GecersizVeriException("Icecek hacmi 50ml ile 2500ml arasinda olmalidir!");
        }
        this.hacimMl = hacimMl;
    }

    // soguk mu bilgisini doner
    public boolean isSogukMu() {
        return sogukMu;
    }

    // soguk mu bilgisini gunceller
    public void setSogukMu(boolean sogukMu) {
        this.sogukMu = sogukMu;
    }

    // hacmi doner
    public short getHacimMl() {
        return hacimMl;
    }

    // asitli mi bilgisini doner
    public boolean isAsitliMi() {
        return asitliMi;
    }

    // asitli mi bilgisini ayarlar
    public void setAsitliMi(boolean asitliMi) {
        this.asitliMi = asitliMi;
    }

    // icecek boyunu doner
    public char getBoy() {
        return boy;
    }

    // boy secimini K, O veya B olarak dogrular
    public void setBoy(char boy) {
        char duzeltilmis = Character.toUpperCase(boy);
        if (duzeltilmis != 'K' && duzeltilmis != 'O' && duzeltilmis != 'B') {
            throw new GecersizVeriException("Icecek boyu K (Kucuk), O (Orta) veya B (Buyuk) olmalidir!");
        }
        this.boy = duzeltilmis;
    }

    // kategori adini doner
    @Override
    public String kategoriGetir() {
        return "Icecek";
    }

    // buyuk boyda 15 TL, orta boyda 7.5 TL boy farki ekler
    @Override
    public double ozelServisUcretiHesapla() {
        return boy == 'B' ? 15.0 : (boy == 'O' ? 7.5 : 0.0);
    }

    // kdv ve boy farkini ekleyip son fiyati hesaplar
    @Override
    public double kdvliFiyatHesapla() {
        return kdvEkle(VARSAYILAN_KDV) + ozelServisUcretiHesapla();
    }

    // icecekler hizli hazirlandigi icin sabit 3 dk doner
    @Override
    public int hazirlanmaSuresiGetir() {
        return 3;
    }

    // bar bolumu icin hazirlama bilgisi doner
    @Override
    public String mutfakBilgisiGetir() {
        return "Bar Bolumu (" + hacimMl + "ml, " + (sogukMu ? "Soguk" : "Sicak") + ")";
    }

    // dosyaya yazilacak formatli satiri olusturur
    @Override
    public String dosyaSatirinaCevir() {
        return String.format(Locale.US, "ICECEK;%s;%.2f;%d;%b;%d;%c",
                getAd(), getTemelFiyat(), getKalori(), sogukMu, hacimMl, boy);
    }

    // icecek ozelliklerini toString ciktisina ekler
    @Override
    public String toString() {
        return super.toString() + " [" + hacimMl + "ml, Boy: " + boy + "]";
    }
}