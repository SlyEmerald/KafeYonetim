package model;

import exception.GecersizVeriException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Restorandaki her bir masayi ve o masaya ait siparis kalemlerini tutar.
 */
public class Masa implements Raporlanabilir {
    private final int masaNo;
    private int kapasite;
    private MasaDurumu durum;
    private SiparisDurumu mutfakDurumu;
    private LocalDateTime acilisZamani;
    private List<SiparisKalemi> adisyonListesi;

    /**
     * Masadaki tek bir siparis satirini temsil eden ic sinif.
     */
    public class SiparisKalemi {
        private MenuUrunu urun;
        private int adet;
        private String ozelNot;
        private LocalDateTime eklenmeZamani;

        // siparis satirini adet kontrolu ile olusturur
        public SiparisKalemi(MenuUrunu urun, int adet, String ozelNot) {
            setUrun(urun);
            setAdet(adet);
            setOzelNot(ozelNot);
            this.eklenmeZamani = LocalDateTime.now();
        }

        // urun fiyati ile adedi carpip ara toplami doner
        public double araToplamGetir() {
            return urun.kdvliFiyatHesapla() * adet;
        }

        // siparis edilen urunu doner
        public MenuUrunu getUrun() {
            return urun;
        }

        // urunu null olmayacak sekilde atar
        public void setUrun(MenuUrunu urun) {
            if (urun == null) {
                throw new GecersizVeriException("Siparis urunu bos olamaz!");
            }
            this.urun = urun;
        }

        // siparis adedini doner
        public int getAdet() {
            return adet;
        }

        // siparis adedini 1-100 araliginda dogrular
        public void setAdet(int adet) {
            if (adet < 1 || adet > 100) {
                throw new GecersizVeriException("Siparis adedi 1 ile 100 arasinda olmalidir!");
            }
            this.adet = adet;
        }

        // ozel notu doner
        public String getOzelNot() {
            return ozelNot;
        }

        // ozel notu ayarlar
        public void setOzelNot(String ozelNot) {
            this.ozelNot = (ozelNot == null || ozelNot.trim().isEmpty()) ? "Standart" : ozelNot.trim();
        }

        // kalemin eklendigi saati doner
        public LocalDateTime getEklenmeZamani() {
            return eklenmeZamani;
        }

        // eklenme zamanini ayarlar
        public void setEklenmeZamani(LocalDateTime eklenmeZamani) {
            this.eklenmeZamani = eklenmeZamani;
        }

        // adisyon detayinda gorunecek satiri formatlar
        @Override
        public String toString() {
            String saat = eklenmeZamani.format(DateTimeFormatter.ofPattern("HH:mm"));
            return String.format("  -> [%s] %dx %-18s | Birim: %6.2f TL | Ara Toplam: %7.2f TL (%s)",
                    saat, adet, urun.getAd(), urun.kdvliFiyatHesapla(), araToplamGetir(), ozelNot);
        }
    }

    // masa numarasi ve kisi kapasitesi ile masa olusturur
    public Masa(int masaNo, int kapasite) {
        this.masaNo = masaNo;
        setKapasite(kapasite);
        this.durum = MasaDurumu.BOS;
        this.mutfakDurumu = SiparisDurumu.ALINDI;
        this.adisyonListesi = new ArrayList<>();
    }

    // kapasite verilmezse standart 4 kisilik masa acar
    public Masa(int masaNo) {
        this(masaNo, 4);
    }

    // notsuz hizli siparis ekler
    public synchronized void siparisEkle(MenuUrunu urun, int adet) {
        siparisEkle(urun, adet, "Standart");
    }

    // musteri notuyla birlikte masaya siparis ekler
    public synchronized void siparisEkle(MenuUrunu urun, int adet, String ozelNot) {
        this.adisyonListesi.add(new SiparisKalemi(urun, adet, ozelNot));
        this.mutfakDurumu = SiparisDurumu.HAZIRLANIYOR;
    }

    // masadaki tum siparislerin toplam tutarini hesaplar
    public double toplamAdisyonTutariHesapla() {
        double toplam = 0.0;
        for (SiparisKalemi kalem : adisyonListesi) {
            toplam += kalem.araToplamGetir();
        }
        return toplam;
    }

    // odeme alindiktan sonra masayi sifirlar
    public void masayiTemizle() {
        this.durum = MasaDurumu.BOS;
        this.acilisZamani = null;
        this.adisyonListesi.clear();
        this.mutfakDurumu = SiparisDurumu.ODENDI;
    }

    // masa numarasini doner (final alan oldugu icin setter yok)
    public int getMasaNo() {
        return masaNo;
    }

    // masa kapasitesini doner
    public int getKapasite() {
        return kapasite;
    }

    // kapasiteyi 1-20 kisi araliginda dogrular
    public void setKapasite(int kapasite) {
        if (kapasite < 1 || kapasite > 20) {
            throw new GecersizVeriException("Masa kapasitesi 1 ile 20 kisi arasinda olmalidir!");
        }
        this.kapasite = kapasite;
    }

    // masanin bos/dolu durumunu doner
    public MasaDurumu getDurum() {
        return durum;
    }

    // masa durumunu gunceller
    public void setDurum(MasaDurumu durum) {
        this.durum = durum;
    }

    // mutfaktaki hazirlanma durumunu doner
    public SiparisDurumu getMutfakDurumu() {
        return mutfakDurumu;
    }

    // mutfak durumunu gunceller
    public synchronized void setMutfakDurumu(SiparisDurumu mutfakDurumu) {
        this.mutfakDurumu = mutfakDurumu;
    }

    // masanin acilis saatini doner
    public LocalDateTime getAcilisZamani() {
        return acilisZamani;
    }

    // acilis saatini ayarlar
    public void setAcilisZamani(LocalDateTime acilisZamani) {
        this.acilisZamani = acilisZamani;
    }

    // siparis kalemleri listesini doner (ekleme/temizleme metotlari ile yonetilir)
    public List<SiparisKalemi> getAdisyonListesi() {
        return adisyonListesi;
    }

    // rapor basligini doner
    @Override
    public String raporBasligiGetir() {
        return "Masa Adisyon Ozeti";
    }

    // rapor satirini hazirlar
    @Override
    public String raporSatiriOlustur() {
        return toString() + " | Kalem Sayisi: " + adisyonListesi.size();
    }

    // kisa ozet doner
    @Override
    public String ozetBilgiGetir() {
        return "Masa-" + masaNo + " (" + durum.name() + ")";
    }

    // masa numarasina gore esitlik kontrolu yapar
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Masa)) return false;
        Masa masa = (Masa) o;
        return masaNo == masa.masaNo;
    }

    // masa numarasina gore hash kodu uretir
    @Override
    public int hashCode() {
        return Objects.hash(masaNo);
    }

    // masa durumunu ve mevcut tutari string olarak doner
    @Override
    public String toString() {
        return String.format("Masa-%02d (%d Kisilik) - Durum: %-7s | Tutar: %.2f TL",
                masaNo, kapasite, durum.name(), toplamAdisyonTutariHesapla());
    }
}