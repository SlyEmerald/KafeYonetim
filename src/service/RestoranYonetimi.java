package service;

import exception.MasaDoluException;
import model.*;
import util.MenuDeposu;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Bölüm 5: Singleton Tasarım Deseni ile merkezi restoran yönetim sınıfı.
 * Bölüm 7: Koleksiyonlar (ArrayList, LinkedList, HashMap, HashSet, İç İçe Map).
 */
public class RestoranYonetimi {
    private static RestoranYonetimi instance;
    public static final int BÖLGE_SAYISI = 2; // 0: Salon, 1: Bahçe
    public static final int BOLGE_MASA_SAYISI = 5;
    private static final String[] BOLGE_ISIMLERI;

    // Bölüm 3: Tek boyutlu ve Çok boyutlu dizi (2B Salon/Bahçe masa planı)
    private boolean[][] salonPlaniMatrisi;
    private Masa[] masalarDizisi;

    // Bölüm 7: En az 3 farklı Collection (List, Set, Map) ve İç İçe Koleksiyon
    private MenuDeposu<MenuUrunu> menuDeposu;
    private Set<MenuUrunu> benzersizUrunSeti;
    private Queue<String> mutfakBildirimKuyrugu; // LinkedList
    private Map<String, List<String>> garsonSiparisGecmisi; // İç içe koleksiyon: Map<String, List<String>>
    private List<Calisan> calisanlar;
    private double gunlukToplamCiro;

    // Bölüm 5: Static blok (Sabit başlangıç verilerinin hazırlanması)
    static {
        BOLGE_ISIMLERI = new String[]{"İç Salon", "Bahçe Teras"};
    }

    // Bölüm 5: Singleton private yapıcı
    private RestoranYonetimi() {
        this.salonPlaniMatrisi = new boolean[BÖLGE_SAYISI][BOLGE_MASA_SAYISI];
        this.masalarDizisi = new Masa[BÖLGE_SAYISI * BOLGE_MASA_SAYISI];
        this.menuDeposu = new MenuDeposu<>();
        this.benzersizUrunSeti = new HashSet<>();
        this.mutfakBildirimKuyrugu = new LinkedList<>();
        this.garsonSiparisGecmisi = new HashMap<>();
        this.calisanlar = new ArrayList<>();
        this.gunlukToplamCiro = 0.0;

        baslangicVerileriniYukle();
    }

    public static synchronized RestoranYonetimi getInstance() {
        if (instance == null) {
            instance = new RestoranYonetimi();
        }
        return instance;
    }

    private void baslangicVerileriniYukle() {
        // Masaları başlat (for döngüsü - Bölüm 3)
        for (int i = 0; i < masalarDizisi.length; i++) {
            int kapasite = (i % 2 == 0) ? 4 : 6;
            masalarDizisi[i] = new Masa(i + 1, kapasite);
        }

        // Polimorfik Menü Ürünlerini Ekle
        menuUrunuEkle(new AnaYemek("İskender Kebap", 320.0, 750, 350, 20, false, "Közlenmiş Biber & Domates"));
        menuUrunuEkle(new AnaYemek("Adana Kebap", 290.0, 680, 300, 18, true, "Ezme & Lavaş"));
        menuUrunuEkle(new AnaYemek("Izgara Somon", 380.0, 520, 280, 22, false, "Roka Salatası"));
        menuUrunuEkle(new Tatli("Fıstıklı Künefe", 180.0, 620, 200, true, "Doğal Şerbet"));
        menuUrunuEkle(new Tatli("Fırın Sütlaç", 120.0, 340, 220, false, "Fındık Parçalı"));
        menuUrunuEkle(new Icecek("Yayık Ayran", 45.0, 95, true, (short) 300, 'B'));
        menuUrunuEkle(new Icecek("Türk Kahvesi", 60.0, 15, false, (short) 80, 'K'));

        // Çalışanları Ekle
        Garson g1 = new Garson("ali yıldırım", 25000, 12345678901L, "İç Salon");
        Garson g2 = new Garson("ayşe yılmaz", 26500, 12345678902L, "Bahçe Teras");
        Kasiyer k1 = new Kasiyer("Mehmet kaya", 27000, 12345678903L, 1, "Gündüz");
        calisanlar.add(g1);
        calisanlar.add(g2);
        calisanlar.add(k1);

        garsonSiparisGecmisi.put(g1.getAdSoyad(), new ArrayList<>());
        garsonSiparisGecmisi.put(g2.getAdSoyad(), new ArrayList<>());
    }

    public void menuUrunuEkle(MenuUrunu urun) {
        if (benzersizUrunSeti.add(urun)) {
            menuDeposu.ekle(urun);
        }
    }

    // Bölüm 10: Synchronized metot - Aynı masanın iki garson tarafından aynı anda açılmasını önler
    public synchronized void senkronizeMasaAc(int masaNo, String islemYapanGarson) throws MasaDoluException {
        if (masaNo < 1 || masaNo > masalarDizisi.length) {
            throw new ArrayIndexOutOfBoundsException("Geçersiz masa numarası: " + masaNo);
        }
        Masa masa = masalarDizisi[masaNo - 1];
        int satir = (masaNo - 1) / BOLGE_MASA_SAYISI;
        int sutun = (masaNo - 1) % BOLGE_MASA_SAYISI;

        if (masa.getDurum() != MasaDurumu.BOS || salonPlaniMatrisi[satir][sutun]) {
            throw new MasaDoluException("Masa-" + masaNo + " şu anda DOLU! Başka müşteri alınamaz.", masaNo);
        }

        masa.setDurum(MasaDurumu.DOLU);
        masa.setAcilisZamani(LocalDateTime.now());
        salonPlaniMatrisi[satir][sutun] = true;

        System.out.println("\u001B[32m[BAŞARILI - " + islemYapanGarson + "] Masa-" + masaNo + " müşteriye açıldı.\u001B[0m");
    }

    // Bölüm 3: Çok boyutlu dizinin döngüyle dolaşılması + Renkli konsol çıktıları (Bonus)
    public void salonPlaniniGoster() {
        System.out.println("\n================ RESTORAN SALON & BAHÇE PLANI ================");
        for (int b = 0; b < salonPlaniMatrisi.length; b++) {
            System.out.printf("%-12s: ", BOLGE_ISIMLERI[b]);
            for (int m = 0; m < salonPlaniMatrisi[b].length; m++) {
                int gercekMasaNo = (b * BOLGE_MASA_SAYISI) + m + 1;
                boolean doluMu = salonPlaniMatrisi[b][m];
                if (doluMu) {
                    System.out.printf("\u001B[31m[Masa-%02d: DOLU]\u001B[0m ", gercekMasaNo);
                } else {
                    System.out.printf("\u001B[32m[Masa-%02d: BOŞ ]\u001B[0m ", gercekMasaNo);
                }
            }
            System.out.println();
        }
        System.out.println("==============================================================");
    }

    public void masaKapat(int masaNo, double odenenTutar) {
        Masa masa = masalarDizisi[masaNo - 1];
        int satir = (masaNo - 1) / BOLGE_MASA_SAYISI;
        int sutun = (masaNo - 1) % BOLGE_MASA_SAYISI;

        salonPlaniMatrisi[satir][sutun] = false;
        gunlukToplamCiro += odenenTutar;
        masa.masayiTemizle();
    }

    // Bölüm 7: Map üzerinde entrySet() ile dolaşma
    public void garsonPerformansRaporuYazdir() {
        System.out.println("\n--- GARSON SİPARİŞ GEÇMİŞİ (İÇ İÇE MAP: Map<String, List<String>>) ---");
        for (Map.Entry<String, List<String>> entry : garsonSiparisGecmisi.entrySet()) {
            System.out.println("Garson: " + entry.getKey() + " -> Aldığı Siparişler: " + entry.getValue());
        }
    }

    public void garsonKaydiEkle(String garsonAdi, String siparisOzeti) {
        garsonSiparisGecmisi.computeIfAbsent(garsonAdi, k -> new ArrayList<>()).add(siparisOzeti);
    }

    public Masa getMasa(int masaNo) { return masalarDizisi[masaNo - 1]; }
    public Masa[] getMasalarDizisi() { return masalarDizisi; }
    public MenuDeposu<MenuUrunu> getMenuDeposu() { return menuDeposu; }
    public List<Calisan> getCalisanlar() { return calisanlar; }
    public double getGunlukToplamCiro() { return gunlukToplamCiro; }
    public Queue<String> getMutfakBildirimKuyrugu() { return mutfakBildirimKuyrugu; }
}
