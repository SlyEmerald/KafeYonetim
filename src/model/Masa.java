package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Restorandaki her bir masayı ve içindeki adisyon kalemlerini temsil eden sınıf.
 * Bölüm 6.5: İç Sınıf (Inner Class) barındırır.
 */
public class Masa {
    private final int masaNo;
    private int kapasite;
    private MasaDurumu durum;
    private SiparisDurumu mutfakDurumu;
    private LocalDateTime acilisZamani;
    private List<SiparisKalemi> adisyonListesi;

    // Bölüm 6.5: İç Sınıf (Inner Class) - Masadaki her bir sipariş satırını temsil eder
    public class SiparisKalemi {
        private MenuUrunu urun;
        private int adet;
        private String ozelNot;

        public SiparisKalemi(MenuUrunu urun, int adet, String ozelNot) {
            this.urun = urun;
            this.adet = adet;
            this.ozelNot = ozelNot;
        }

        public double araToplamGetir() {
            return urun.kdvliFiyatHesapla() * adet;
        }

        public MenuUrunu getUrun() { return urun; }
        public int getAdet() { return adet; }
        public void setAdet(int adet) { this.adet = adet; }
        public String getOzelNot() { return ozelNot; }

        @Override
        public String toString() {
            return String.format("  -> %dx %-18s | Birim: %6.2f TL | Ara Toplam: %7.2f TL (%s)",
                    adet, urun.getAd(), urun.kdvliFiyatHesapla(), araToplamGetir(), ozelNot);
        }
    }

    public Masa(int masaNo, int kapasite) {
        this.masaNo = masaNo;
        this.kapasite = kapasite;
        this.durum = MasaDurumu.BOS;
        this.mutfakDurumu = SiparisDurumu.ALINDI;
        this.adisyonListesi = new ArrayList<>();
    }

    // Bölüm 6.4: Method Overloading (1. versiyon - notsuz sipariş ekleme)
    public void siparisEkle(MenuUrunu urun, int adet) {
        siparisEkle(urun, adet, "Standart");
    }

    // Bölüm 6.4: Method Overloading (2. versiyon - özel notlu sipariş ekleme)
    public void siparisEkle(MenuUrunu urun, int adet, String ozelNot) {
        this.adisyonListesi.add(new SiparisKalemi(urun, adet, ozelNot));
        this.mutfakDurumu = SiparisDurumu.HAZIRLANIYOR;
    }

    public double toplamAdisyonTutariHesapla() {
        double toplam = 0.0;
        for (SiparisKalemi kalem : adisyonListesi) {
            toplam += kalem.araToplamGetir();
        }
        return toplam;
    }

    public void masayiTemizle() {
        this.durum = MasaDurumu.BOS;
        this.acilisZamani = null;
        this.adisyonListesi.clear();
        this.mutfakDurumu = SiparisDurumu.ODENDI;
    }

    public int getMasaNo() { return masaNo; }
    public int getKapasite() { return kapasite; }
    public void setKapasite(int kapasite) { this.kapasite = kapasite; }
    public MasaDurumu getDurum() { return durum; }
    public void setDurum(MasaDurumu durum) { this.durum = durum; }
    public SiparisDurumu getMutfakDurumu() { return mutfakDurumu; }
    public void setMutfakDurumu(SiparisDurumu mutfakDurumu) { this.mutfakDurumu = mutfakDurumu; }
    public LocalDateTime getAcilisZamani() { return acilisZamani; }
    public void setAcilisZamani(LocalDateTime acilisZamani) { this.acilisZamani = acilisZamani; }
    public List<SiparisKalemi> getAdisyonListesi() { return adisyonListesi; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Masa)) return false;
        Masa masa = (Masa) o;
        return masaNo == masa.masaNo;
    }

    @Override
    public int hashCode() {
        return Objects.hash(masaNo);
    }

    @Override
    public String toString() {
        return String.format("Masa-%02d (%d Kişilik) - Durum: %-7s | Tutar: %.2f TL",
                masaNo, kapasite, durum.name(), toplamAdisyonTutariHesapla());
    }
}
