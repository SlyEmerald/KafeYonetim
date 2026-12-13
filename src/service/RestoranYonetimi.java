package service;

import exception.MasaDoluException;
import model.*;
import util.DosyaIslemleri;
import util.MenuDeposu;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Restorandaki masalari, menuyu, calisanlari ve ciroyu tek merkezden yoneten Singleton sinif.
 */
public class RestoranYonetimi {
    private static RestoranYonetimi instance;
    public static final int BOLGE_SAYISI = 2; // 0: Ic Salon, 1: Bahce Teras
    public static final int BOLGE_MASA_SAYISI = 5;
    private static final String[] BOLGE_ISIMLERI;

    private boolean[][] salonPlaniMatrisi;
    private Masa[] masalarDizisi;

    private MenuDeposu<MenuUrunu> menuDeposu;
    private Set<MenuUrunu> benzersizUrunSeti;
    private Queue<String> mutfakBildirimKuyrugu;
    private Map<String, List<String>> garsonSiparisGecmisi;
    private List<Calisan> calisanlar;
    private double gunlukToplamCiro;
    private int kapatilanMasaSayisi;

    // bolge isimleri sabit oldugu icin static blokla bir kez hazirliyoruz
    static {
        BOLGE_ISIMLERI = new String[]{"Ic Salon", "Bahce Teras"};
    }

    // disaridan ikinci bir yonetim nesnesi olusturulmasin diye private yaptik
    private RestoranYonetimi() {
        this.salonPlaniMatrisi = new boolean[BOLGE_SAYISI][BOLGE_MASA_SAYISI];
        this.masalarDizisi = new Masa[BOLGE_SAYISI * BOLGE_MASA_SAYISI];
        this.menuDeposu = new MenuDeposu<>();
        this.benzersizUrunSeti = new HashSet<>();
        this.mutfakBildirimKuyrugu = new LinkedList<>();
        this.garsonSiparisGecmisi = new HashMap<>();
        this.calisanlar = new ArrayList<>();
        this.gunlukToplamCiro = 0.0;
        this.kapatilanMasaSayisi = 0;

        baslangicVerileriniYukle();
    }

    // program genelinde tek bir yonetim ornegi doner
    public static synchronized RestoranYonetimi getInstance() {
        if (instance == null) {
            instance = new RestoranYonetimi();
        }
        return instance;
    }

    // masalari, calisanlari ve dosyadaki kayitli menuyu baslangicta yukler
    private void baslangicVerileriniYukle() {
        for (int i = 0; i < masalarDizisi.length; i++) {
            int kapasite = (i % 2 == 0) ? 4 : 6;
            masalarDizisi[i] = new Masa(i + 1, kapasite);
        }

        // once dosyada kayitli menu varsa onu yuklemeyi deniyoruz
        List<MenuUrunu> dosyadanGelen = DosyaIslemleri.menuyuDosyadanYukle();
        if (!dosyadanGelen.isEmpty()) {
            for (MenuUrunu u : dosyadanGelen) {
                menuUrunuEkle(u);
            }
        } else {
            // dosya yoksa varsayilan menuyu kurup dosyaya yaziyoruz
            menuUrunuEkle(new AnaYemek("Iskender Kebap", 320.0, 750, 350, 20, false, "Kozlenmis Biber & Domates"));
            menuUrunuEkle(new AnaYemek("Adana Kebap", 290.0, 680, 300, 18, true, "Ezme & Lavas"));
            menuUrunuEkle(new AnaYemek("Izgara Somon", 380.0, 520, 280, 22, false, "Roka Salatasi"));
            menuUrunuEkle(new Tatli("Fistikli Kunefe", 180.0, 620, 200, true, "Dogal Serbet"));
            menuUrunuEkle(new Tatli("Firin Sutlac", 120.0, 340, 220, false, "Findik Parcali"));
            menuUrunuEkle(new Icecek("Yayik Ayran", 45.0, 95, true, (short) 300, 'B'));
            menuUrunuEkle(new Icecek("Turk Kahvesi", 60.0, 15, false, (short) 80, 'K'));
            try {
                DosyaIslemleri.menuyuDosyayaKaydet(menuDeposu.tumunuGetir());
            } catch (IOException e) {
                System.err.println("Baslangic menusu dosyaya yazilamadi: " + e.getMessage());
            }
        }

        Garson g1 = new Garson("Ahmet Yilmaz", 25000, 12345678901L, "Ic Salon");
        Garson g2 = new Garson("Elif Kaya", 26500, 12345678902L, "Bahce Teras");
        Kasiyer k1 = new Kasiyer("Mehmet Demir", 27000, 12345678903L, 1, "Gunduz");
        calisanlar.add(g1);
        calisanlar.add(g2);
        calisanlar.add(k1);

        garsonSiparisGecmisi.put(g1.getAdSoyad(), new ArrayList<>());
        garsonSiparisGecmisi.put(g2.getAdSoyad(), new ArrayList<>());
    }

    // ayni isimde urun yoksa menuye ekler ve true doner
    public boolean menuUrunuEkle(MenuUrunu urun) {
        if (benzersizUrunSeti.add(urun)) {
            menuDeposu.ekle(urun);
            return true;
        }
        return false;
    }

    // urunu hem listeden hem de tekil setten kaldirir
    public boolean menuUrunuSil(MenuUrunu urun) {
        benzersizUrunSeti.remove(urun);
        return menuDeposu.sil(urun);
    }

    // urun adina gore arama yapar (stream ile filtreleme)
    public List<MenuUrunu> menuUrunuAra(String arananKelime) {
        String aranan = arananKelime == null ? "" : arananKelime.trim().toLowerCase();
        return menuDeposu.tumunuGetir().stream()
                .filter(u -> u.getAd().toLowerCase().contains(aranan))
                .collect(Collectors.toList());
    }

    // girilen maksimum fiyat butcesine uygun urunleri bulur
    public List<MenuUrunu> menuUrunuAra(double maxFiyat) {
        return menuDeposu.tumunuGetir().stream()
                .filter(u -> u.kdvliFiyatHesapla() <= maxFiyat)
                .collect(Collectors.toList());
    }

    // ayni anda iki garson ayni masayi acmaya calisirsa cakisma olmasin diye synchronized yaptik
    public synchronized void senkronizeMasaAc(int masaNo, String islemYapanGarson) throws MasaDoluException {
        if (masaNo < 1 || masaNo > masalarDizisi.length) {
            throw new ArrayIndexOutOfBoundsException("Gecersiz masa numarasi: " + masaNo);
        }
        Masa masa = masalarDizisi[masaNo - 1];
        int satir = (masaNo - 1) / BOLGE_MASA_SAYISI;
        int sutun = (masaNo - 1) % BOLGE_MASA_SAYISI;

        if (masa.getDurum() != MasaDurumu.BOS || salonPlaniMatrisi[satir][sutun]) {
            throw new MasaDoluException("Masa-" + masaNo + " su anda DOLU! Baska musteri alinamaz.", masaNo);
        }

        masa.setDurum(MasaDurumu.DOLU);
        masa.setAcilisZamani(LocalDateTime.now());
        salonPlaniMatrisi[satir][sutun] = true;

        System.out.println("\u001B[32m[BASARILI - " + islemYapanGarson + "] Masa-" + masaNo + " musterilere acildi.\u001B[0m");
    }

    // salon ve bahcedeki tum masalarin doluluk matrisini ekrana basar
    public void salonPlaniniGoster() {
        System.out.println("\n================ RESTORAN SALON & BAHCE PLANI ================");
        for (int b = 0; b < salonPlaniMatrisi.length; b++) {
            System.out.printf("%-12s: ", BOLGE_ISIMLERI[b]);
            for (int m = 0; m < salonPlaniMatrisi[b].length; m++) {
                int gercekMasaNo = (b * BOLGE_MASA_SAYISI) + m + 1;
                boolean doluMu = salonPlaniMatrisi[b][m];
                if (doluMu) {
                    System.out.printf("\u001B[31m[Masa-%02d: DOLU]\u001B[0m ", gercekMasaNo);
                } else {
                    System.out.printf("\u001B[32m[Masa-%02d: BOS ]\u001B[0m ", gercekMasaNo);
                }
            }
            System.out.println();
        }
        System.out.println("--- Masa Kapasite ve Anlik Tutar Ozeti ---");
        for (int i = 0; i < masalarDizisi.length; i++) {
            System.out.println("  " + masalarDizisi[i]);
        }
        System.out.println("==============================================================");
    }

    // masanin bolgesine gore ilgili garsonun adini dondurur
    public String bolgeGarsonunuBul(int masaNo) {
        return (masaNo <= BOLGE_MASA_SAYISI) ? "Ahmet Yilmaz" : "Elif Kaya";
    }

    // odeme sonrasi masayi bosaltir, ciroyu ve ilgili personelin prim sayacini gunceller
    public void masaKapat(int masaNo, double odenenTutar, double bahsis) {
        Masa masa = masalarDizisi[masaNo - 1];
        int satir = (masaNo - 1) / BOLGE_MASA_SAYISI;
        int sutun = (masaNo - 1) % BOLGE_MASA_SAYISI;

        salonPlaniMatrisi[satir][sutun] = false;
        gunlukToplamCiro += odenenTutar;
        kapatilanMasaSayisi++;

        String sorumluGarson = bolgeGarsonunuBul(masaNo);
        for (Calisan c : calisanlar) {
            if (c instanceof Garson) {
                Garson garson = (Garson) c;
                if (garson.getAdSoyad().equals(sorumluGarson)) {
                    garson.masaHizmetiEkle(bahsis);
                }
            } else if (c instanceof Kasiyer) {
                Kasiyer kasiyer = (Kasiyer) c;
                kasiyer.islemSayisiArtir();
            }
        }

        masa.masayiTemizle();
    }

    // mutfak kuyruguna es zamanli bildirim ekler
    public synchronized void mutfakBildirimiEkle(String bildirim) {
        mutfakBildirimKuyrugu.offer(bildirim);
    }

    // siradaki mutfak bildirimini kuyruktan ceker
    public synchronized String mutfakBildirimiAl() {
        return mutfakBildirimKuyrugu.poll();
    }

    // garsonlarin aldigi tum siparisleri map uzerinden entrySet ile yazdirir
    public void garsonPerformansRaporuYazdir() {
        System.out.println("\n--- GARSON SIPARIS GECMISI ---");
        for (Map.Entry<String, List<String>> entry : garsonSiparisGecmisi.entrySet()) {
            System.out.println("Garson: " + entry.getKey() + " -> Aldigi Siparisler: " + entry.getValue());
        }
    }

    // garsona ait siparis gecmisi listesine yeni kayit ekler
    public void garsonKaydiEkle(String garsonAdi, String siparisOzeti) {
        garsonSiparisGecmisi.computeIfAbsent(garsonAdi, k -> new ArrayList<>()).add(siparisOzeti);
    }

    // bolge isimleri dizisini doner
    public static String[] getBolgeIsimleri() {
        return BOLGE_ISIMLERI;
    }

    // numarasina gore masa nesnesini doner
    public Masa getMasa(int masaNo) {
        return masalarDizisi[masaNo - 1];
    }

    // tum masalari dizi olarak doner
    public Masa[] getMasalarDizisi() {
        return masalarDizisi;
    }

    // menu deposunu doner
    public MenuDeposu<MenuUrunu> getMenuDeposu() {
        return menuDeposu;
    }

    // calisan listesini doner
    public List<Calisan> getCalisanlar() {
        return calisanlar;
    }

    // gunluk toplam ciroyu doner
    public double getGunlukToplamCiro() {
        return gunlukToplamCiro;
    }

    // gun icinde hesap kesilen masa sayisini doner
    public int getKapatilanMasaSayisi() {
        return kapatilanMasaSayisi;
    }

    // mutfak bildirim kuyrugunu doner
    public Queue<String> getMutfakBildirimKuyrugu() {
        return mutfakBildirimKuyrugu;
    }
}