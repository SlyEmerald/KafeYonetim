package model;

/**
 * Calisan soyut sınıfından türeyen Garson alt sınıfı.
 */
public class Garson extends Calisan {
    private String sorumluBolge;
    private int hizmetEdilenMasaSayisi;
    private double toplananBahsis;
    private boolean deneyimliMi;

    // 1. Constructor (4 parametreli)
    public Garson(String adSoyad, double maas, long tcKimlikNo, String sorumluBolge) {
        super(adSoyad, maas, tcKimlikNo);
        this.sorumluBolge = sorumluBolge;
        this.hizmetEdilenMasaSayisi = 0;
        this.toplananBahsis = 0.0;
        this.deneyimliMi = true;
    }

    // 2. Constructor (2 parametreli - Overloading)
    public Garson(String adSoyad, long tcKimlikNo) {
        super(adSoyad, tcKimlikNo);
        this.sorumluBolge = "Genel Salon";
        this.hizmetEdilenMasaSayisi = 0;
        this.toplananBahsis = 0.0;
        this.deneyimliMi = false;
    }


    public void masaHizmetiEkle(double bahsis) {
        this.hizmetEdilenMasaSayisi++;
        if (bahsis > 0) {
            this.toplananBahsis += bahsis;
        }
    }

    public String getSorumluBolge() { return sorumluBolge; }
    public void setSorumluBolge(String sorumluBolge) { this.sorumluBolge = sorumluBolge; }
    public int getHizmetEdilenMasaSayisi() { return hizmetEdilenMasaSayisi; }
    public void setHizmetEdilenMasaSayisi(int s) { this.hizmetEdilenMasaSayisi = s; }
    public double getToplananBahsis() { return toplananBahsis; }
    public void setToplananBahsis(double b) { this.toplananBahsis = b; }
    public boolean isDeneyimliMi() { return deneyimliMi; }
    public void setDeneyimliMi(boolean d) { this.deneyimliMi = d; }

    @Override
    public String gorevTanimiGetir() {
        return "Garson (" + sorumluBolge + ")";
    }

    @Override
    public double primHesapla() {
        return (hizmetEdilenMasaSayisi * 50.0) + toplananBahsis;
    }
}
