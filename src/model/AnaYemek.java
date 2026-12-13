package model;

import exception.GecersizFiyatException;
import exception.GecersizVeriException;
import java.util.Locale;

/**
 * Yiyecek sinifindan tureyen ana yemekleri temsil eder, indirim ve raporlama destekler.
 */
public class AnaYemek extends Yiyecek implements IndirimUygulanabilir, Raporlanabilir {
    private boolean aciliMi;
    private String garnitur;
    private double uygulananIndirimOrani;
    private char porsiyonTipi;

    // ana yemek nesnesini aci ve garnitur bilgileriyle kurar
    public AnaYemek(String ad, double temelFiyat, int kalori, int porsiyonGramaj, int sureDk, boolean aciliMi, String garnitur) {
        super(ad, temelFiyat, kalori, porsiyonGramaj, sureDk);
        this.aciliMi = aciliMi;
        setGarnitur(garnitur);
        this.uygulananIndirimOrani = 0.0;
        this.porsiyonTipi = 'T';
    }

    // garnituru bos gecilmeyecek sekilde ayarlar
    public void setGarnitur(String garnitur) {
        if (garnitur == null || garnitur.trim().isEmpty()) {
            throw new GecersizVeriException("Garnitur bilgisi bos birakilamaz!");
        }
        this.garnitur = garnitur.trim().replace(";", ",");
    }

    // acili olup olmadigini ayarlar
    public void setAciliMi(boolean aciliMi) {
        this.aciliMi = aciliMi;
    }

    // acili mi bilgisini doner
    public boolean isAciliMi() {
        return aciliMi;
    }

    // garnituru doner
    public String getGarnitur() {
        return garnitur;
    }

    // aktif indirim oranini doner
    public double getUygulananIndirimOrani() {
        return uygulananIndirimOrani;
    }

    // porsiyon tipini doner (T: Tam, B: Bucuk)
    public char getPorsiyonTipi() {
        return porsiyonTipi;
    }

    // porsiyon tipini buyuk harfe cevirip gecerli mi diye bakar
    public void setPorsiyonTipi(char porsiyonTipi) {
        char buyuk = Character.toUpperCase(porsiyonTipi);
        if (buyuk != 'T' && buyuk != 'B') {
            throw new GecersizVeriException("Porsiyon tipi sadece 'T' (Tam) veya 'B' (Bucuk) olabilir!");
        }
        this.porsiyonTipi = buyuk;
    }

    // kategori adini doner
    @Override
    public String kategoriGetir() {
        return "Ana Yemek";
    }

    // acili yemeklerde ekstra servis/meze ucreti 10 TL, digerlerinde 5 TL
    @Override
    public double ozelServisUcretiHesapla() {
        return aciliMi ? 10.0 : 5.0;
    }

    // pisirme yontemini doner
    @Override
    public String pisirmeYontemiGetir() {
        return "Izgara / Ocakbasi";
    }

    // et yemekleri agirlikli oldugu icin false doner
    @Override
    public boolean vejetaryenMi() {
        return false;
    }

    // kdv, servis ucreti ve varsa kupon indirimini hesaplayip son fiyati verir
    @Override
    public double kdvliFiyatHesapla() {
        double kdvli = kdvEkle(VARSAYILAN_KDV) + ozelServisUcretiHesapla();
        return kdvli * (1.0 - uygulananIndirimOrani);
    }

    // dosyaya kaydedilecek formatli satiri uretir
    @Override
    public String dosyaSatirinaCevir() {
        return String.format(Locale.US, "ANAYEMEK;%s;%.2f;%d;%d;%d;%b;%s",
                getAd(), getTemelFiyat(), getKalori(), getPorsiyonGramaj(),
                getHazirlanmaSuresiDk(), aciliMi, garnitur);
    }

    // ondalik oran alarak (orn 0.15) indirim uygular
    @Override
    public void indirimUygula(double oran) {
        if (oran < 0.0 || oran > 0.80) {
            throw new GecersizFiyatException("Indirim orani %0 ile %80 arasinda olmalidir!");
        }
        this.uygulananIndirimOrani = oran;
    }

    // yuzde tam sayi alarak (orn 15) indirim uygular
    public void indirimUygula(int yuzde) {
        indirimUygula(yuzde / 100.0);
    }

    // indirim uygulanmis mi doner
    @Override
    public boolean indirimliMi() {
        return uygulananIndirimOrani > 0;
    }

    // indirimli fiyati doner
    @Override
    public double indirimliFiyatGetir() {
        return kdvliFiyatHesapla();
    }

    // rapor basligi doner
    @Override
    public String raporBasligiGetir() {
        return "Ana Yemek Satis Ozeti";
    }

    // rapor satiri hazirlar
    @Override
    public String raporSatiriOlustur() {
        return getUrunKodu() + " | " + getAd() + " -> " + String.format("%.2f TL", kdvliFiyatHesapla());
    }

    // kisa ozet doner
    @Override
    public String ozetBilgiGetir() {
        return getAd() + " (" + garnitur + ")";
    }

    // ana yemek detaylarini ust sinifin ciktisina ekler
    @Override
    public String toString() {
        String aciBilgisi = aciliMi ? "Acili" : "Acisiz";
        return super.toString() + " [" + aciBilgisi + ", Porsiyon: " + porsiyonTipi + ", Garnitur: " + garnitur + "]";
    }
}