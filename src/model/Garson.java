package model;

import exception.GecersizVeriException;

/**
 * Calisan sinifindan tureyen ve salon/bahce servisinden sorumlu garson sinifi.
 */
public class Garson extends Calisan {
    private String sorumluBolge;
    private int hizmetEdilenMasaSayisi;
    private double toplananBahsis;
    private boolean deneyimliMi;

    // maas ve bolge bilgisiyle deneyimli garson olusturur
    public Garson(String adSoyad, double maas, long tcKimlikNo, String sorumluBolge) {
        super(adSoyad, maas, tcKimlikNo);
        setSorumluBolge(sorumluBolge);
        this.hizmetEdilenMasaSayisi = 0;
        this.toplananBahsis = 0.0;
        this.deneyimliMi = true;
    }

    // taban maasla calisacak stajyer garson olusturur
    public Garson(String adSoyad, long tcKimlikNo) {
        super(adSoyad, tcKimlikNo);
        this.sorumluBolge = "Genel Salon";
        this.hizmetEdilenMasaSayisi = 0;
        this.toplananBahsis = 0.0;
        this.deneyimliMi = false;
    }

    // tek masa kapatildiginda masa sayisini artirir ve bahsisi ekler
    public void masaHizmetiEkle(double bahsis) {
        masaHizmetiEkle(bahsis, 1);
    }

    // toplu masa hizmeti ve bahsis girmek icin overload edildi
    public void masaHizmetiEkle(double bahsis, int masaAdedi) {
        if (masaAdedi > 0) {
            this.hizmetEdilenMasaSayisi += masaAdedi;
        }
        if (bahsis > 0) {
            this.toplananBahsis += bahsis;
        }
    }

    // sorumlu olunan bolgeyi doner
    public String getSorumluBolge() {
        return sorumluBolge;
    }

    // sorumlu bolge adini bos olmayacak sekilde atar
    public void setSorumluBolge(String sorumluBolge) {
        if (sorumluBolge == null || sorumluBolge.trim().isEmpty()) {
            throw new GecersizVeriException("Sorumlu bolge bos birakilamaz!");
        }
        this.sorumluBolge = sorumluBolge.trim();
    }

    // bakilan toplam masa sayisini doner
    public int getHizmetEdilenMasaSayisi() {
        return hizmetEdilenMasaSayisi;
    }

    // bakilan masa sayisini gunceller
    public void setHizmetEdilenMasaSayisi(int hizmetEdilenMasaSayisi) {
        this.hizmetEdilenMasaSayisi = hizmetEdilenMasaSayisi;
    }

    // biriken bahsisi doner
    public double getToplananBahsis() {
        return toplananBahsis;
    }

    // bahsis tutarini gunceller
    public void setToplananBahsis(double toplananBahsis) {
        this.toplananBahsis = toplananBahsis;
    }

    // deneyimli mi bilgisini doner
    public boolean isDeneyimliMi() {
        return deneyimliMi;
    }

    // deneyim durumunu gunceller
    public void setDeneyimliMi(boolean deneyimliMi) {
        this.deneyimliMi = deneyimliMi;
    }

    // gorev tanimini bolgeyle birlikte doner
    @Override
    public String gorevTanimiGetir() {
        return "Garson (" + sorumluBolge + ")";
    }

    // baktigi masa basi 50 TL prim + bahsis ve katsayi hesabini doner
    @Override
    public double primHesapla() {
        return ((hizmetEdilenMasaSayisi * 50.0) + toplananBahsis) * performansKatsayisiGetir();
    }

    // ust sinif bilgisinin yanina baktigi masa ve bahsis bilgisini ekler
    @Override
    public String toString() {
        return super.toString() + String.format(" | Bakilan Masa: %d | Bahsis: %.2f TL",
                hizmetEdilenMasaSayisi, toplananBahsis);
    }
}