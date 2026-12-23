package model;

/**
 * 2. Kalıtım Hiyerarşisi İçin Soyut Üst Sınıf: Calisan -> Garson / Kasiyer
 */
public abstract class Calisan {
    private static int calisanSayaci = 1;
    public static final double ASGARI_TABAN_MAAS = 22000.0;

    private final int sicilNo; // Bölüm 5: final alan
    private String adSoyad;
    private double maas;
    private long tcKimlikNo;   // long primitive kullanımı

    // Constructor 1
    public Calisan(String adSoyad, double maas, long tcKimlikNo) {
        this.sicilNo = calisanSayaci++;
        setAdSoyad(adSoyad);
        setMaas(maas);
        this.tcKimlikNo = tcKimlikNo;
    }

    // Constructor 2 (Overloading & this(...) çağrısı - Bölüm 4)
    public Calisan(String adSoyad, long tcKimlikNo) {
        this(adSoyad, ASGARI_TABAN_MAAS, tcKimlikNo);
    }

    public static int getToplamCalisanSayisi() {
        return calisanSayaci - 1;
    }

    // Bölüm 6.2: En az 2 abstract metot
    public abstract String gorevTanimiGetir();
    public abstract double primHesapla();

    // Bölüm 6.2: En az 2 somut metot + Bölüm 5: final metot (Alt sınıflar ezemez)
    public final String kimlikKartBilgisi() {
        return "Sicil: #" + sicilNo + " | " + adSoyad + " (" + gorevTanimiGetir() + ")";
    }

    public double toplamGelirHesapla() {
        return maas + primHesapla();
    }

    public void setAdSoyad(String adSoyad) {
        if (adSoyad == null || adSoyad.trim().length() < 3) {
            throw new IllegalArgumentException("Çalışan adı en az 3 karakter olmalıdır!");
        }
        this.adSoyad = adSoyad.trim();
    }

    public void setMaas(double maas) {
        if (maas < ASGARI_TABAN_MAAS) {
            throw new IllegalArgumentException("Maaş taban ücretten düşük olamaz!");
        }
        this.maas = maas;
    }

    public int getSicilNo() { return sicilNo; }
    public String getAdSoyad() { return adSoyad; }
    public double getMaas() { return maas; }
    public long getTcKimlikNo() { return tcKimlikNo; }
    public void setTcKimlikNo(long tcKimlikNo) { this.tcKimlikNo = tcKimlikNo; }

    @Override
    public String toString() {
        return kimlikKartBilgisi() + " | Toplam Maaş: " + String.format("%.2f TL", toplamGelirHesapla());
    }
}
