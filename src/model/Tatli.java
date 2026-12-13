package model;

import exception.GecersizVeriException;
import java.util.Locale;

/**
 * Yiyecek sinifindan tureyen tatli urunlerini temsil eder.
 */
public class Tatli extends Yiyecek {
    private boolean dondurmaliMi;
    private String serbetTuru;
    private float sekerOraniYuzde;
    private byte dilimSayisi;

    // tatli urunu olusturur ve varsayilan pastane degerlerini atar
    public Tatli(String ad, double temelFiyat, int kalori, int gramaj, boolean dondurmaliMi, String serbetTuru) {
        super(ad, temelFiyat, kalori, gramaj, 10);
        this.dondurmaliMi = dondurmaliMi;
        setSerbetTuru(serbetTuru);
        this.sekerOraniYuzde = 35.5f;
        this.dilimSayisi = 2;
        setMutfakBolumu("Pastane Bolumu");
    }

    // serbet veya sos bilgisini kontrol ederek atar
    public void setSerbetTuru(String serbetTuru) {
        if (serbetTuru == null || serbetTuru.trim().isEmpty()) {
            throw new GecersizVeriException("Serbet/Sos turu bos olamaz!");
        }
        this.serbetTuru = serbetTuru.trim().replace(";", ",");
    }

    // dondurma secenegini gunceller
    public void setDondurmaliMi(boolean dondurmaliMi) {
        this.dondurmaliMi = dondurmaliMi;
    }

    // dondurmali mi doner
    public boolean isDondurmaliMi() {
        return dondurmaliMi;
    }

    // serbet/sos turunu doner
    public String getSerbetTuru() {
        return serbetTuru;
    }

    // seker oranini doner
    public float getSekerOraniYuzde() {
        return sekerOraniYuzde;
    }

    // seker yuzdesini 0-100 arasinda kontrol eder
    public void setSekerOraniYuzde(float sekerOraniYuzde) {
        if (sekerOraniYuzde < 0.0f || sekerOraniYuzde > 100.0f) {
            throw new GecersizVeriException("Seker orani %0 ile %100 arasinda olmalidir!");
        }
        this.sekerOraniYuzde = sekerOraniYuzde;
    }

    // dilim sayisini doner
    public byte getDilimSayisi() {
        return dilimSayisi;
    }

    // dilim sayisini kontrol ederek atar
    public void setDilimSayisi(byte dilimSayisi) {
        if (dilimSayisi < 1 || dilimSayisi > 24) {
            throw new GecersizVeriException("Dilim sayisi 1 ile 24 arasinda olmalidir!");
        }
        this.dilimSayisi = dilimSayisi;
    }

    // kategori adini doner
    @Override
    public String kategoriGetir() {
        return "Tatli";
    }

    // dondurmali servis edilirse 25 TL ek ucret ekler
    @Override
    public double ozelServisUcretiHesapla() {
        return dondurmaliMi ? 25.0 : 0.0;
    }

    // pisirme yontemini doner
    @Override
    public String pisirmeYontemiGetir() {
        return "Pastane Firini";
    }

    // tatlilar et urunu icermedigi icin true doner
    @Override
    public boolean vejetaryenMi() {
        return true;
    }

    // kdv ve dondurma farkini ekleyerek son fiyati hesaplar
    @Override
    public double kdvliFiyatHesapla() {
        return kdvEkle(VARSAYILAN_KDV) + ozelServisUcretiHesapla();
    }

    // dosyaya kaydetmek icin satir olusturur
    @Override
    public String dosyaSatirinaCevir() {
        return String.format(Locale.US, "TATLI;%s;%.2f;%d;%d;%b;%s",
                getAd(), getTemelFiyat(), getKalori(), getPorsiyonGramaj(),
                dondurmaliMi, serbetTuru);
    }

    // tatli detaylarini okunakli sekilde doner
    @Override
    public String toString() {
        return super.toString() + String.format(" [Sos: %s%s, %d dilim, %%%.1f seker]",
                serbetTuru, (dondurmaliMi ? " + Dondurma" : ""), dilimSayisi, sekerOraniYuzde);
    }
}