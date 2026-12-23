package app;

import exception.GecersizFiyatException;
import exception.MasaDoluException;
import model.*;
import service.EsZamanliRezervasyon;
import service.MutfakZamanlayiciThread;
import service.RestoranYonetimi;
import util.DosyaIslemleri;
import util.HesaplayiciUtil;
import util.MenuDeposu;

import java.io.IOException;
import java.util.*;

/**
 * Projeyi başlatan, en az 8 maddeli konsol menüsünü ve tüm OOP senaryolarını
 * çalıştıran Ana Sınıf (Bölüm 1.1 & Bölüm 12).
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final RestoranYonetimi restoran = RestoranYonetimi.getInstance();

    public static void main(String[] args) {
        // Bölüm 2.1: Wrapper sınıflarından en az 3 tanesinin kullanımı (Integer, Double, Boolean, Character)
        Integer aktifVersiyon = Integer.valueOf(2026);
        Double baslangicKasa = Double.valueOf(1500.0);
        Boolean sistemAcikMi = Boolean.TRUE;
        Character paraSembolu = Character.valueOf('₺');

        int dosyadakiUrunSayisi = DosyaIslemleri.menuyuDosyadanOkuVeSay();
        System.out.println("\u001B[36m================================================================");
        System.out.println("   RESTORAN ADİSYON, MASA VE MUTFAK TAKİP SİSTEMİ v" + aktifVersiyon);
        System.out.println("   Başlangıç Kasası: " + baslangicKasa + paraSembolu + " | Kayıtlı Dosya Ürünü: " + dosyadakiUrunSayisi);
        System.out.println("================================================================\u001B[0m");

        // Bölüm 3: do-while döngüsü ile konsol menüsü
        int secim = -1;
        do {
            menuyuYazdir();
            secim = guvenliTamSayiAl("Lütfen işleminizi seçin (0-9): ");

            // Bölüm 3: switch-case (en az 4 case)
            switch (secim) {
                case 1:
                    restoran.salonPlaniniGoster();
                    break;
                case 2:
                    masaAcVeEsZamanliTestYap();
                    break;
                case 3:
                    masayaSiparisEkle();
                    break;
                case 4:
                    mutfakDurumuVeAdisyonGoruntule();
                    break;
                case 5:
                    menuyuSiralaVeListele();
                    break;
                case 6:
                    yeniUrunEkleSilGuncelle();
                    break;
                case 7:
                    hesapKesVeOdemeAl();
                    break;
                case 8:
                    gunSonuRaporuVePolimorfizmGoster();
                    break;
                case 9:
                    DosyaIslemleri.gecmisRaporlariOku();
                    break;
                case 0:
                    sistemAcikMi = false;
                    verileriKaydetVeCik();
                    break;
                default:
                    System.out.println("\u001B[31mUyarı: Lütfen 0 ile 9 arasında geçerli bir seçim yapınız!\u001B[0m");
            }
        } while (sistemAcikMi);
    }

    private static void menuyuYazdir() {
        System.out.println("\n\u001B[34m------------------ ANA MENÜ ------------------\u001B[0m");
        System.out.println("1. Salon ve Bahçe Masa Planını Görüntüle ");
        System.out.println("2. Masa Aç / Eş Zamanlı Rezervasyon Simülasyonu ");
        System.out.println("3. Masaya Sipariş Ekle ");
        System.out.println("4. Masa Adisyon Detayı ve Mutfak Durumu Sorgula");
        System.out.println("5. Menü Ürünlerini Listele ve Sırala ");
        System.out.println("6. Menü Yönetimi: Ürün Ekle / Sil / Fiyat Güncelle ");
        System.out.println("7. Hesap Kes, İndirim Kuponu Uygula ve Ödeme Al");
        System.out.println("8. Gün Sonu Z Raporu, Çalışanlar ve Polimorfizm Özeti");
        System.out.println("9. Dosyadan Geçmiş Adisyon Fişlerini Oku ");
        System.out.println("0. Verileri Kaydet ve Çıkış");
    }

    // Bölüm 2.3 & Bölüm 9: Hatalı klavye girişlerinde programı sonlandırmayan while + try-catch-finally yapısı
    private static int guvenliTamSayiAl(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            try {
                String girdi = scanner.nextLine().trim();
                return Integer.parseInt(girdi);
            } catch (NumberFormatException e) {
                System.out.println("\u001B[31mHatalı Giriş! Lütfen harf değil, tam sayı giriniz.\u001B[0m");
            } finally {
                // Bölüm 9: finally bloğu kullanımı
            }
        }
    }

    // Menü 2: Masa Açma ve Bölüm 10 Synchronized Thread Simülasyonu
    private static void masaAcVeEsZamanliTestYap() {
        restoran.salonPlaniniGoster();
        System.out.println("1 - Normal Masa Aç | 2 - İki Garsonun Aynı Masayı Açma denemesi (Thread Testi)");
        int altSecim = guvenliTamSayiAl("Seçiminiz: ");
        int masaNo = guvenliTamSayiAl("Masa Numarası (1-10): ");

        if (altSecim == 2) {
            // Bölüm 10: Runnable ile iki ayrı thread'in aynı masaya eş zamanlı erişimi ve join()
            Thread t1 = new Thread(new EsZamanliRezervasyon("Garson Ali", masaNo));
            Thread t2 = new Thread(new EsZamanliRezervasyon("Garson ayşe", masaNo));
            t1.start();
            t2.start();
            try {
                t1.join();
                t2.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        } else {
            // Bölüm 9: Çoklu catch yapısı (Önce özel MasaDoluException, sonra genel Exception)
            try {
                restoran.senkronizeMasaAc(masaNo, "Garson Ali");
            } catch (MasaDoluException e) {
                System.out.println("\u001B[31m" + e.getMessage() + " (Masa: " + e.getMasaNo() + ")\u001B[0m");
            } catch (ArrayIndexOutOfBoundsException e) {
                System.out.println("\u001B[31m" + e.getMessage() + "\u001B[0m");
            } catch (Exception e) {
                System.out.println("Beklenmeyen hata: " + e.getMessage());
            }
        }
    }

    // Menü 3: Masaya Sipariş Ekleme + Mutfak Thread'i + break/continue kullanımı
    private static void masayaSiparisEkle() {
        int masaNo = guvenliTamSayiAl("Sipariş eklenecek Masa No (1-10): ");
        if (masaNo < 1 || masaNo > 10) {
            System.out.println("Geçersiz masa numarası!");
            return;
        }
        Masa masa = restoran.getMasa(masaNo);

        if (masa.getDurum() == MasaDurumu.BOS) {
            System.out.println("Masa boş! Otomatik olarak müşteriye açılıyor...");
            try {
                restoran.senkronizeMasaAc(masaNo, "Garson Ali");
            } catch (MasaDoluException ignored) {}
        }

        List<MenuUrunu> urunler = restoran.getMenuDeposu().tumunuGetir();
        for (int i = 0; i < urunler.size(); i++) {
            MenuUrunu u = urunler.get(i);
            // Bölüm 3: continue kullanımı (Stokta olmayan ürünleri atla)
            if (!u.isStoktaVarMi()) {
                continue;
            }
            System.out.println((i + 1) + ". " + u);
        }

        while (true) {
            int urunNo = guvenliTamSayiAl("Ürün sıra no seçin (Bitirmek için 0): ");
            // Bölüm 3: break kullanımı
            if (urunNo == 0) {
                break;
            }
            if (urunNo < 1 || urunNo > urunler.size()) {
                System.out.println("Geçersiz ürün numarası!");
                continue;
            }

            MenuUrunu secilenUrun = urunler.get(urunNo - 1);
            int adet = guvenliTamSayiAl("Adet: ");
            System.out.print("Özel Not (Boş bırakmak için Enter): ");
            String not = scanner.nextLine().trim();

            if (not.isEmpty()) {
                masa.siparisEkle(secilenUrun, adet); // Overloaded metot 1
            } else {
                masa.siparisEkle(secilenUrun, adet, not); // Overloaded metot 2
            }

            restoran.garsonKaydiEkle("Ali Yıldırım", adet + "x " + secilenUrun.getAd());
            System.out.println("\u001B[32mEklendi: " + adet + "x " + secilenUrun.getAd() + "\u001B[0m");
        }

        if (!masa.getAdisyonListesi().isEmpty()) {
            // Bölüm 10: Thread sınıfını kalıtan MutfakZamanlayiciThread başlatılır
            MutfakZamanlayiciThread mutfakThread = new MutfakZamanlayiciThread(masa);
            mutfakThread.start();
            try {
                mutfakThread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // Menü 4: Masa Adisyon Detayı
    private static void mutfakDurumuVeAdisyonGoruntule() {
        int masaNo = guvenliTamSayiAl("Sorgulanacak Masa No (1-10): ");
        if (masaNo < 1 || masaNo > 10) return;

        Masa masa = restoran.getMasa(masaNo);
        System.out.println("\n--- " + masa + " | Mutfak Durumu: " + masa.getMutfakDurumu() + " ---");
        if (masa.getAdisyonListesi().isEmpty()) {
            System.out.println("Bu masada henüz sipariş bulunmuyor.");
        } else {
            // Bölüm 3: for-each döngüsü
            for (Masa.SiparisKalemi kalem : masa.getAdisyonListesi()) {
                System.out.println(kalem);
            }
        }
    }

    // Menü 5: Comparable, Comparator, Anonim Sınıf ve Lambda ile Sıralama (Bölüm 6.5, 8.2, 13)
    private static void menuyuSiralaVeListele() {
        List<MenuUrunu> kopyaListe = new ArrayList<>(restoran.getMenuDeposu().tumunuGetir());
        System.out.println("Sıralama Ölçütü Seçin:");
        System.out.println("1 - Fiyata Göre Artan ");
        System.out.println("2 - Hazırlanma Süresine Göre ");
        System.out.println("3 - Kaloriye Göre Azalan ");
        int siralamaSecimi = guvenliTamSayiAl("Seçiminiz: ");

        if (siralamaSecimi == 1) {
            Collections.sort(kopyaListe); // Comparable<MenuUrunu>
        } else if (siralamaSecimi == 2) {
            // Bölüm 8.2 & Bölüm 13: Comparator 1 (Lambda ifadesi)
            kopyaListe.sort((u1, u2) -> Integer.compare(u1.hazirlanmaSuresiGetir(), u2.hazirlanmaSuresiGetir()));
        } else if (siralamaSecimi == 3) {
            // Bölüm 6.5 & Bölüm 8.2: Comparator 2 (Anonim sınıf / Anonymous Inner Class)
            Collections.sort(kopyaListe, new Comparator<MenuUrunu>() {
                @Override
                public int compare(MenuUrunu o1, MenuUrunu o2) {
                    return Integer.compare(o2.getKalori(), o1.getKalori());
                }
            });
        }

        System.out.println("\n--- SIRALANMIŞ MENÜ LİSTESİ ---");
        for (MenuUrunu u : kopyaListe) {
            // Bölüm 6.3: Interface türünden referans kullanımı
            SiparisEdilebilir siparisRef = u;
            System.out.println(u + " -> Mutfak: " + siparisRef.mutfakBilgisiGetir());
        }
    }

    // Menü 6: Koleksiyonlarda Ekleme, Silme, Güncelleme, Arama (Bölüm 7)
    private static void yeniUrunEkleSilGuncelle() {
        System.out.println("1 - Yeni Ana Yemek Ekle | 2 - Ürün Fiyatı Güncelle | 3 - Ürün Sil");
        int islem = guvenliTamSayiAl("İşlem: ");
        List<MenuUrunu> liste = restoran.getMenuDeposu().tumunuGetir();

        // Bölüm 9: Çoklu catch bloğu 2 (GecersizFiyatException ve IllegalArgumentException)
        try {
            if (islem == 1) {
                System.out.print("Yemek Adı: ");
                String ad = scanner.nextLine();
                double fiyat = guvenliTamSayiAl("Temel Fiyat (TL): ");
                int kalori = guvenliTamSayiAl("Kalori (kcal): ");
                AnaYemek yeni = new AnaYemek(ad, fiyat, kalori, 300, 15, false, "Pilav & Salata");
                restoran.menuUrunuEkle(yeni);
                System.out.println("\u001B[32mYeni ürün başarıyla eklendi: " + yeni.kisaBilgiVer() + "\u001B[0m");
            } else if (islem == 2) {
                for (int i = 0; i < liste.size(); i++) {
                    System.out.println((i + 1) + ". " + liste.get(i).kisaBilgiVer());
                }
                int idx = guvenliTamSayiAl("Güncellenecek ürün no: ") - 1;
                if (idx >= 0 && idx < liste.size()) {
                    double yeniFiyat = guvenliTamSayiAl("Yeni Temel Fiyat: ");
                    MenuUrunu guncellenecek = liste.get(idx);
                    guncellenecek.setTemelFiyat(yeniFiyat);
                    restoran.getMenuDeposu().guncelle(idx, guncellenecek);
                    System.out.println("\u001B[32mFiyat güncellendi!\u001B[0m");
                }
            } else if (islem == 3) {
                System.out.print("Silinecek ürünün adını yazın: ");
                String aranan = scanner.nextLine().trim();
                MenuUrunu bulunan = null;
                for (MenuUrunu u : liste) {
                    // Bölüm 2.2: String karşılaştırmasında equalsIgnoreCase kullanımı
                    if (u.getAd().equalsIgnoreCase(aranan)) {
                        bulunan = u;
                        break;
                    }
                }
                if (bulunan != null && liste.contains(bulunan)) {
                    restoran.getMenuDeposu().sil(bulunan);
                    System.out.println("\u001B[32mÜrün silindi: " + bulunan.getAd() + "\u001B[0m");
                } else {
                    System.out.println("Ürün bulunamadı.");
                }
            }
        } catch (GecersizFiyatException e) {
            System.out.println("\u001B[31m " + e.getMessage() + "\u001B[0m");
        } catch (IllegalArgumentException e) {
            System.out.println("\u001B[31m " + e.getMessage() + "\u001B[0m");
        } catch (Exception e) {
            System.out.println("Genel hata: " + e.getMessage());
        }
    }

    // Menü 7: Hesap Kesme, instanceof ile Downcasting (Bölüm 6.4) ve Kupon Doğrulama
    private static void hesapKesVeOdemeAl() {
        int masaNo = guvenliTamSayiAl("Hesabı kesilecek Masa No (1-10): ");
        if (masaNo < 1 || masaNo > 10) return;

        Masa masa = restoran.getMasa(masaNo);
        if (masa.getDurum() == MasaDurumu.BOS) {
            System.out.println("Bu masa zaten boş!");
            return;
        }

        System.out.print("İndirim kuponunuz varsa girin (Örn: REST-2026 veya Enter): ");
        String kupon = scanner.nextLine();
        String kuponSonuc = HesaplayiciUtil.kuponKoduDogrulaVeFormatla(kupon);

        if (!kuponSonuc.equals("STANDART") && !kuponSonuc.equals("GECERSIZ")) {
            System.out.println("\u001B[32mKupon Geçerli (" + kuponSonuc + ")! Ana yemeklere %15 indirim uygulanıyor...\u001B[0m");
            for (Masa.SiparisKalemi kalem : masa.getAdisyonListesi()) {
                MenuUrunu urun = kalem.getUrun();
                // Bölüm 6.4: instanceof ile tür denetimi ve güvenli downcasting
                if (urun instanceof AnaYemek) {
                    AnaYemek anaYemek = (AnaYemek) urun;
                    anaYemek.indirimUygula(0.15);
                }
            }
        }

        double toplamTutar = masa.toplamAdisyonTutariHesapla();
        double onerilenBahsis = HesaplayiciUtil.bahsisHesapla(toplamTutar);
        System.out.printf("Adisyon Toplamı: %.2f TL (Önerilen %%10 Bahşiş: %.2f TL)\n", toplamTutar, onerilenBahsis);

        DosyaIslemleri.adisyonFisiYazdir(masa, toplamTutar);
        restoran.masaKapat(masaNo, toplamTutar);
        System.out.println("\u001B[32mÖdeme alındı, fiş dosyaya kaydedildi ve Masa-" + masaNo + " boşaltıldı.\u001B[0m");
    }

    // Menü 8: Polimorfizm, Dinamik Bağlama, Wildcard ve Rapor
    private static void gunSonuRaporuVePolimorfizmGoster() {
        System.out.println("\n================ GÜN SONU Z RAPORU ================");
        System.out.printf("Günlük Toplam Ciro       : %.2f TL\n", restoran.getGunlukToplamCiro());
        System.out.println("Toplam Tanımlı Ürün Türü : " + MenuUrunu.getToplamUrunSayisi());

        try {
            double ortalama = HesaplayiciUtil.masaBasiOrtalamaVeKalanHesapla(restoran.getGunlukToplamCiro(), 10);
            System.out.printf("Masa Başı Ortalama Ciro  : %.2f TL\n", ortalama);
        } catch (ArithmeticException e) {
            System.out.println(e.getMessage());
        }

        // Bölüm 6.4: Dinamik çok biçimlilik (Üst sınıf referansı -> Alt sınıf nesnesi)
        System.out.println("\n--- ÇALIŞANLAR VE POLİMORFİK PRİM HESAPLARI ---");
        Calisan dinamikRef = new Garson("Nisa Aydın (Stajyer)", 12345678999L);
        System.out.println("Dinamik Bağlama Örneği: " + dinamikRef.kimlikKartBilgisi());

        List<Double> maasListesi = new ArrayList<>();
        for (Calisan c : restoran.getCalisanlar()) {
            System.out.println(c);
            maasListesi.add(c.toplamGelirHesapla());
        }

        // Bölüm 8.1: Wildcard (List<? extends Number>) kullanımı
        double toplamPersonelMaliyeti = MenuDeposu.sayisalListeyiTopla(maasListesi);
        System.out.printf("Toplam Personel Maliyeti : %.2f TL\n", toplamPersonelMaliyeti);

        restoran.garsonPerformansRaporuYazdir();
    }

    private static void verileriKaydetVeCik() {
        try {
            DosyaIslemleri.menuyuDosyayaKaydet(restoran.getMenuDeposu().tumunuGetir());
            System.out.println("\u001B[32mTüm menü ve adisyon verileri 'veri/' klasörüne kaydedildi. İyi günler!\u001B[0m");
        } catch (IOException e) {
            System.err.println("Dosya kaydetme hatası: " + e.getMessage());
        }
    }
}
