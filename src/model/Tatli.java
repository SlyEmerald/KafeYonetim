package model;

/**
 * 3 Seviyeli Kalıtım: MenuUrunu -> Yiyecek -> Tatli.
 */
public class Tatli extends Yiyecek {
    private boolean dondurmaliMi;
    private String serbetTuru;
    private float sekerOraniYuzde; // float primitive kullanımı
    private byte dilimSayisi;      // byte primitive kullanımı

    public Tatli(String ad, double temelFiyat, int kalori, int gramaj, boolean dondurmaliMi, String serbetTuru) {
        super(ad, temelFiyat, kalori, gramaj, 10);
        this.dondurmaliMi = dondurmaliMi;
        setSerbetTuru(serbetTuru);
        this.sekerOraniYuzde = 35.5f;
        this.dilimSayisi = 2;
        setMutfakBolumu("Pastane Bölümü");
    }

    public void setSerbetTuru(String serbetTuru) {
        if (serbetTuru == null || serbetTuru.isEmpty()) {
            throw new IllegalArgumentException("Şerbet/Sos türü boş olamaz!");
        }
        this.serbetTuru = serbetTuru;
    }

    public boolean isDondurmaliMi() { return dondurmaliMi; }
    public void setDondurmaliMi(boolean dondurmaliMi) { this.dondurmaliMi = dondurmaliMi; }
    public String getSerbetTuru() { return serbetTuru; }
    public float getSekerOraniYuzde() { return sekerOraniYuzde; }
    public void setSekerOraniYuzde(float sekerOraniYuzde) { this.sekerOraniYuzde = sekerOraniYuzde; }
    public byte getDilimSayisi() { return dilimSayisi; }
    public void setDilimSayisi(byte dilimSayisi) { this.dilimSayisi = dilimSayisi; }

    @Override
    public String kategoriGetir() {
        return "Tatlı";
    }

    @Override
    public double ozelServisUcretiHesapla() {
        return dondurmaliMi ? 25.0 : 0.0;
    }

    @Override
    public double kdvliFiyatHesapla() {
        return kdvEkle(0.10) + ozelServisUcretiHesapla();
    }

    @Override
    public String toString() {
        return super.toString() + " [Sos: " + serbetTuru + (dondurmaliMi ? " + Dondurmalı" : "") + "]";
    }
}
