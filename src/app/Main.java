package app;

import exception.GecersizFiyatException;
import exception.GecersizVeriException;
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
 * Restoran adisyon ve masa takip uygulamasini baslatan, kullanici menusunu yoneten ana sinif.
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final RestoranYonetimi restoran = RestoranYonetimi.getInstance();

    // programi baslatir ve cikis secilene kadar menuyu dondurur
    public static void main(String[] args) {
        int kayitliUrunSayisi = MenuDeposu.koleksiyonBoyutuBul(restoran.getMenuDeposu().tumunuGetir());
        System.out.println("\u001B[36m================================================================");
        System.out.println("   RESTORAN ADISYON, MASA VE MUTFAK TAKIP SISTEMI");
        System.out.println("   Yuklenen Menu Urunu Sayisi: " + kayitliUrunSayisi + " | Toplam Masa: " + restoran.getMasalarDizisi().length);
        System.out.println("================================================================\u001B[0m");

        Boolean sistemAcikMi = true;
        int secim;
        do {
            menuyuYazdir();
            secim = guvenliTamSayiAl("Lutfen isleminizi secin (0-9): ");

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
                    System.out.println("\u001B[31mUyari: Lutfen 0 ile 9 arasinda gecerli bir secim yapiniz!\u001B[0m");
            }
        } while (sistemAcikMi);
    }

    // konsol ana menusunu ekrana basar
    private static void menuyuYazdir() {
        System.out.println("\n\u001B[34m------------------ ANA MENU ------------------\u001B[0m");
        System.out.println("1. Salon ve Bahce Masa Planini Goruntule");
        System.out.println("2. Masa Ac / Es Zamanli Rezervasyon Testi");
        System.out.println("3. Masaya Siparis Ekle (Adisyon & Mutfak)");
        System.out.println("4. Masa Adisyon Detayi ve Mutfak Bildirimleri");
        System.out.println("5. Menu Urunlerini Listele ve Sirala");
        System.out.println("6. Menu Yonetimi (Ekle / Guncelle / Sil / Ara)");
        System.out.println("7. Hesap Kes, Kupon Uygula ve Odeme Al");
        System.out.println("8. Gun Sonu Z Raporu ve Personel Ozeti");
        System.out.println("9. Dosyadan Gecmis Adisyon Fislerini Oku");
        System.out.println("0. Verileri Kaydet ve Cikis");
    }

    // kullanici harf girerse program cokmesin diye dogru tam sayi gelene kadar sorar
    private static int guvenliTamSayiAl(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            try {
                String girdi = scanner.nextLine().trim();
                return Integer.parseInt(girdi);
            } catch (NumberFormatException e) {
                System.out.println("\u001B[31mHatali Giris! Lutfen harf degil, tam sayi giriniz.\u001B[0m");
            }
        }
    }

    // kusuratli fiyat girisleri icin double degeri guvenle okur
    private static double guvenliOndalikSayiAl(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            try {
                String girdi = scanner.nextLine().trim().replace(",", ".");
                return Double.parseDouble(girdi);
            } catch (NumberFormatException e) {
                System.out.println("\u001B[31mHatali Giris! Lutfen gecerli bir sayi giriniz (orn: 145.50).\u001B[0m");
            }
        }
    }

    // normal masa acma veya iki garsonun ayni masayi acma yarisini calistirir
    private static void masaAcVeEsZamanliTestYap() {
        restoran.salonPlaniniGoster();
        System.out.println("1 - Normal Masa Ac | 2 - Iki Garsonun Ayni Masayi Acma Testi (Es Zamanli)");
        int altSecim = guvenliTamSayiAl("Seciminiz: ");
        int masaNo = guvenliTamSayiAl("Masa Numarasi (1-10): ");

        if (altSecim == 2) {
            Thread t1 = new Thread(new EsZamanliRezervasyon("Garson Ahmet", masaNo));
            Thread t2 = new Thread(new EsZamanliRezervasyon("Garson Elif", masaNo));
            t1.start();
            t2.start();
            try {
                t1.join();
                t2.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        } else {
            try {
                String garsonAdi = (masaNo >= 1 && masaNo <= 10) ? restoran.bolgeGarsonunuBul(masaNo) : "Garson";
                restoran.senkronizeMasaAc(masaNo, garsonAdi);
            } catch (MasaDoluException e) {
                System.out.println("\u001B[31m[UYARI] " + e.getMessage() + " (Masa: " + e.getMasaNo() + ")\u001B[0m");
            } catch (ArrayIndexOutOfBoundsException e) {
                System.out.println("\u001B[31m[SINIR HATASI] " + e.getMessage() + "\u001B[0m");
            } catch (Exception e) {
                System.out.println("Beklenmeyen hata: " + e.getMessage());
            }
        }
    }

    // secilen masaya menuden urun ekler ve mutfak thread'ini baslatir
    private static void masayaSiparisEkle() {
        int masaNo = guvenliTamSayiAl("Siparis eklenecek Masa No (1-10): ");
        if (masaNo < 1 || masaNo > 10) {
            System.out.println("Gecersiz masa numarasi!");
            return;
        }
        Masa masa = restoran.getMasa(masaNo);
        String sorumluGarson = restoran.bolgeGarsonunuBul(masaNo);

        if (masa.getDurum() == MasaDurumu.BOS) {
            System.out.println("Masa bos oldugu icin otomatik olarak musteriye aciliyor...");
            try {
                restoran.senkronizeMasaAc(masaNo, sorumluGarson);
            } catch (MasaDoluException e) {
                System.out.println(e.getMessage());
            }
        }

        List<MenuUrunu> urunler = restoran.getMenuDeposu().tumunuGetir();
        for (int i = 0; i < urunler.size(); i++) {
            MenuUrunu u = urunler.get(i);
            // stokta olmayan urun varsa listede gostermeden atliyoruz
            if (!u.isStoktaVarMi()) {
                continue;
            }
            System.out.println((i + 1) + ". " + u);
        }

        while (true) {
            int urunNo = guvenliTamSayiAl("Urun sira no secin (Bitirmek icin 0): ");
            if (urunNo == 0) {
                break;
            }
            if (urunNo < 1 || urunNo > urunler.size()) {
                System.out.println("Gecersiz urun numarasi!");
                continue;
            }

            MenuUrunu secilenUrun = urunler.get(urunNo - 1);
            int adet = guvenliTamSayiAl("Adet: ");
            System.out.print("Ozel Not (Bos birakmak icin Enter): ");
            String not = scanner.nextLine().trim();

            try {
                if (not.isEmpty()) {
                    masa.siparisEkle(secilenUrun, adet);
                } else {
                    masa.siparisEkle(secilenUrun, adet, not);
                }
                restoran.garsonKaydiEkle(sorumluGarson, adet + "x " + secilenUrun.getAd());
                System.out.println("\u001B[32mEklendi: " + adet + "x " + secilenUrun.getAd() + "\u001B[0m");
            } catch (GecersizVeriException e) {
                System.out.println("\u001B[31m[HATALI ADET] " + e.getMessage() + "\u001B[0m");
            }
        }

        if (!masa.getAdisyonListesi().isEmpty()) {
            MutfakZamanlayiciThread mutfakThread = new MutfakZamanlayiciThread(masa);
            mutfakThread.start();
            try {
                mutfakThread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // masanin adisyon kalemlerini ve biriken mutfak bildirimlerini gosterir
    private static void mutfakDurumuVeAdisyonGoruntule() {
        int masaNo = guvenliTamSayiAl("Sorgulanacak Masa No (1-10): ");
        if (masaNo < 1 || masaNo > 10) {
            System.out.println("Gecersiz masa numarasi!");
            return;
        }

        Masa masa = restoran.getMasa(masaNo);
        System.out.println("\n--- " + masa + " | Mutfak Durumu: " + masa.getMutfakDurumu() + " ---");
        if (masa.getAdisyonListesi().isEmpty()) {
            System.out.println("Bu masada henuz siparis bulunmuyor.");
        } else {
            for (Masa.SiparisKalemi kalem : masa.getAdisyonListesi()) {
                System.out.println(kalem);
            }
        }

        if (!restoran.getMutfakBildirimKuyrugu().isEmpty()) {
            System.out.println("\n--- Son Mutfak Bildirimleri ---");
            while (!restoran.getMutfakBildirimKuyrugu().isEmpty()) {
                System.out.println("  * " + restoran.mutfakBildirimiAl());
            }
        }
    }

    // menuyu fiyata, sureye veya kaloriye gore siralayip yazdirir
    private static void menuyuSiralaVeListele() {
        List<MenuUrunu> kopyaListe = new ArrayList<>(restoran.getMenuDeposu().tumunuGetir());
        System.out.println("Siralama Olcutu Secin:");
        System.out.println("1 - Fiyata Gore Artan (Dogal Siralama)");
        System.out.println("2 - Hazirlanma Suresine Gore (En Hizli Basa)");
        System.out.println("3 - Kaloriye Gore Azalan");
        int siralamaSecimi = guvenliTamSayiAl("Seciminiz: ");

        if (siralamaSecimi == 1) {
            Collections.sort(kopyaListe);
        } else if (siralamaSecimi == 2) {
            kopyaListe.sort((u1, u2) -> Integer.compare(u1.hazirlanmaSuresiGetir(), u2.hazirlanmaSuresiGetir()));
        } else if (siralamaSecimi == 3) {
            Collections.sort(kopyaListe, new Comparator<MenuUrunu>() {
                @Override
                public int compare(MenuUrunu o1, MenuUrunu o2) {
                    return Integer.compare(o2.getKalori(), o1.getKalori());
                }
            });
        } else {
            System.out.println("Gecersiz secim, varsayilan sira gosteriliyor.");
        }

        System.out.println("\n--- SIRALANMIS MENU LISTESI ---");
        for (MenuUrunu u : kopyaListe) {
            SiparisEdilebilir siparisRef = u;
            System.out.println(u + " -> Mutfak: " + siparisRef.mutfakBilgisiGetir());
        }
    }

    // menuye yeni urun ekler, fiyat gunceller, siler veya arama yapar
    private static void yeniUrunEkleSilGuncelle() {
        System.out.println("1 - Yeni Urun Ekle | 2 - Fiyat Guncelle | 3 - Urun Sil | 4 - Urun Ara");
        int islem = guvenliTamSayiAl("Islem: ");
        List<MenuUrunu> liste = restoran.getMenuDeposu().tumunuGetir();

        try {
            if (islem == 1) {
                System.out.println("Kategori Secin: 1 - Ana Yemek | 2 - Tatli | 3 - Icecek");
                int tur = guvenliTamSayiAl("Tur: ");
                System.out.print("Urun Adi: ");
                String ad = scanner.nextLine();
                double fiyat = guvenliOndalikSayiAl("Temel Fiyat (TL): ");
                int kalori = guvenliTamSayiAl("Kalori (kcal): ");

                MenuUrunu yeni = null;
                if (tur == 1) {
                    yeni = new AnaYemek(ad, fiyat, kalori, 300, 15, false, "Pilav & Salata");
                } else if (tur == 2) {
                    yeni = new Tatli(ad, fiyat, kalori, 200, false, "Klasik Sos");
                } else if (tur == 3) {
                    yeni = new Icecek(ad, fiyat, kalori, true, (short) 250, 'O');
                } else {
                    System.out.println("Gecersiz kategori secimi!");
                    return;
                }

                if (restoran.menuUrunuEkle(yeni)) {
                    DosyaIslemleri.menuyuDosyayaKaydet(restoran.getMenuDeposu().tumunuGetir());
                    System.out.println("\u001B[32mYeni urun eklendi ve dosyaya kaydedildi: " + yeni.kisaBilgiVer() + "\u001B[0m");
                } else {
                    System.out.println("\u001B[33mBu isimde bir urun zaten menude var!\u001B[0m");
                }
            } else if (islem == 2) {
                for (int i = 0; i < liste.size(); i++) {
                    System.out.println((i + 1) + ". " + liste.get(i).kisaBilgiVer());
                }
                int idx = guvenliTamSayiAl("Guncellenecek urun no: ") - 1;
                if (idx >= 0 && idx < liste.size()) {
                    double yeniFiyat = guvenliOndalikSayiAl("Yeni Temel Fiyat: ");
                    MenuUrunu guncellenecek = liste.get(idx);
                    guncellenecek.setTemelFiyat(yeniFiyat);
                    restoran.getMenuDeposu().guncelle(idx, guncellenecek);
                    DosyaIslemleri.menuyuDosyayaKaydet(restoran.getMenuDeposu().tumunuGetir());
                    System.out.println("\u001B[32mFiyat guncellendi ve kaydedildi!\u001B[0m");
                } else {
                    System.out.println("Gecersiz sira numarasi!");
                }
            } else if (islem == 3) {
                System.out.print("Silinecek urunun adini yazin: ");
                String aranan = scanner.nextLine().trim();
                MenuUrunu bulunan = null;
                for (MenuUrunu u : liste) {
                    if (u.getAd().equalsIgnoreCase(aranan)) {
                        bulunan = u;
                        break;
                    }
                }
                if (bulunan != null && liste.contains(bulunan)) {
                    int sira = restoran.getMenuDeposu().indeksBul(bulunan);
                    restoran.menuUrunuSil(bulunan);
                    DosyaIslemleri.menuyuDosyayaKaydet(restoran.getMenuDeposu().tumunuGetir());
                    System.out.println("\u001B[32m" + (sira + 1) + ". siradaki urun silindi: " + bulunan.getAd() + "\u001B[0m");
                } else {
                    System.out.println("Urun bulunamadi.");
                }
            } else if (islem == 4) {
                System.out.println("1 - Isme Gore Ara | 2 - Maksimum Fiyata Gore Ara");
                int aramaTur = guvenliTamSayiAl("Secim: ");
                List<MenuUrunu> sonuclar;
                if (aramaTur == 1) {
                    System.out.print("Aranacak kelime: ");
                    sonuclar = restoran.menuUrunuAra(scanner.nextLine());
                } else {
                    double maxFiyat = guvenliOndalikSayiAl("Maksimum KDV dahil fiyat (TL): ");
                    sonuclar = restoran.menuUrunuAra(maxFiyat);
                }
                if (sonuclar.isEmpty()) {
                    System.out.println("Eslesen urun bulunamadi.");
                } else {
                    MenuDeposu.genelListeYazdir(sonuclar);
                }
            }
        } catch (GecersizFiyatException e) {
            System.out.println("\u001B[31m[FIYAT HATASI] " + e.getMessage() + "\u001B[0m");
        } catch (GecersizVeriException e) {
            System.out.println("\u001B[31m[VERI HATASI] " + e.getMessage() + "\u001B[0m");
        } catch (Exception e) {
            System.out.println("Beklenmeyen hata: " + e.getMessage());
        }
    }

    // hesabi keser, kupon varsa uygular, bahsis ve sadakat puaniyla birlikte masayi kapatir
    private static void hesapKesVeOdemeAl() {
        int masaNo = guvenliTamSayiAl("Hesabi kesilecek Masa No (1-10): ");
        if (masaNo < 1 || masaNo > 10) {
            System.out.println("Gecersiz masa numarasi!");
            return;
        }

        Masa masa = restoran.getMasa(masaNo);
        if (masa.getDurum() == MasaDurumu.BOS) {
            System.out.println("Bu masa zaten bos!");
            return;
        }

        System.out.print("Indirim kuponunuz varsa girin (Orn: REST-2026 veya Enter): ");
        String kupon = scanner.nextLine();
        String kuponSonuc = HesaplayiciUtil.kuponKoduDogrulaVeFormatla(kupon);

        boolean kuponGecerliMi = !kuponSonuc.equals("STANDART") && !kuponSonuc.equals("GECERSIZ");
        if (kuponSonuc.equals("GECERSIZ")) {
            System.out.println("\u001B[33mGirdiginiz kupon kodu gecersiz, normal tarife uygulaniyor.\u001B[0m");
        }

        double toplamTutar = 0.0;
        try {
            if (kuponGecerliMi) {
                System.out.println("\u001B[32mKupon Gecerli (" + kuponSonuc + ")! Ana yemeklere %15 indirim uygulanacak...\u001B[0m");
                for (Masa.SiparisKalemi kalem : masa.getAdisyonListesi()) {
                    MenuUrunu urun = kalem.getUrun();
                    if (urun instanceof AnaYemek) {
                        AnaYemek anaYemek = (AnaYemek) urun;
                        anaYemek.indirimUygula(15);
                        IndirimUygulanabilir indirimRef = anaYemek;
                        System.out.printf(" -> %s indirimli birim fiyati: %.2f TL\n",
                                anaYemek.getAd(), indirimRef.indirimliFiyatGetir());
                    }
                }
            }
            toplamTutar = masa.toplamAdisyonTutariHesapla();
        } finally {
            // kupon sadece bu masaya ozel kalmali, diger masalar etkilenmesin diye orani sifirliyoruz
            for (Masa.SiparisKalemi kalem : masa.getAdisyonListesi()) {
                if (kalem.getUrun() instanceof AnaYemek) {
                    ((AnaYemek) kalem.getUrun()).indirimUygula(0.0);
                }
            }
        }

        double onerilenBahsis = HesaplayiciUtil.bahsisHesapla(toplamTutar);
        System.out.printf("Adisyon Toplami: %.2f TL (Onerilen %%10 Bahsis: %.2f TL)\n", toplamTutar, onerilenBahsis);
        double ozelBahsisOrani = guvenliOndalikSayiAl("Bahsis yuzdesi girin (istemiyorsaniz 0): ");
        double verilenBahsis = HesaplayiciUtil.bahsisHesapla(toplamTutar, Math.max(0, ozelBahsisOrani));

        int kazanilanPuan = HesaplayiciUtil.sadakatPuaniHesapla(toplamTutar);
        DosyaIslemleri.adisyonFisiYazdir(masa, toplamTutar, kazanilanPuan);
        restoran.masaKapat(masaNo, toplamTutar, verilenBahsis);

        System.out.printf("\u001B[32mOdeme alindi (Bahsis: %.2f TL, Puan: %d). Fis kaydedildi ve Masa-%d bosaltildi.\u001B[0m\n",
                verilenBahsis, kazanilanPuan, masaNo);
    }

    // gun sonu cirosunu, ortalama hesabi, personel primlerini ve ozet istatistikleri basar
    private static void gunSonuRaporuVePolimorfizmGoster() {
        System.out.println("\n================ GUN SONU Z RAPORU ================");
        System.out.print("Hizmet Verilen Bolgeler : ");
        MenuDeposu.diziYazdir(RestoranYonetimi.getBolgeIsimleri());
        System.out.printf("Gunluk Toplam Ciro       : %.2f TL\n", restoran.getGunlukToplamCiro());
        System.out.println("Tanimli Urun Cesidi      : " + MenuUrunu.getToplamUrunSayisi());
        System.out.println("Toplam Personel Sayisi   : " + Calisan.getToplamCalisanSayisi());

        try {
            double ortalama = HesaplayiciUtil.masaBasiOrtalamaHesapla(
                    restoran.getGunlukToplamCiro(), restoran.getKapatilanMasaSayisi());
            System.out.printf("Masa Basi Ortalama Ciro  : %.2f TL\n", ortalama);
        } catch (ArithmeticException e) {
            System.out.println("Masa Basi Ortalama Ciro  : " + e.getMessage());
        }

        double ortKalori = restoran.getMenuDeposu().tumunuGetir().stream()
                .mapToInt(MenuUrunu::getKalori)
                .average()
                .orElse(0.0);
        System.out.printf("Menu Ortalama Kalorisi   : %.1f kcal\n", ortKalori);

        // ust sinif ve arayuz referanslarinin farkli nesnelerde nasil davrandigini gosteriyoruz
        System.out.println("\n--- CALISANLAR VE PRIM HESAPLARI ---");
        Calisan ornekStajyer = new Garson("Zeynep Aydin (Stajyer)", 12345678999L);
        System.out.println("Stajyer Ornek Kaydi : " + ornekStajyer.kimlikKartBilgisi()
                + " | Gelir: " + ornekStajyer.toplamGelirHesapla() + " TL");

        List<Double> maasListesi = new ArrayList<>();
        for (Calisan c : restoran.getCalisanlar()) {
            System.out.println(c);
            maasListesi.add(c.toplamGelirHesapla());
        }

        double toplamPersonelMaliyeti = MenuDeposu.sayisalListeyiTopla(maasListesi);
        System.out.printf("Toplam Personel Maliyeti : %.2f TL\n", toplamPersonelMaliyeti);

        Raporlanabilir masaRapor = restoran.getMasa(1);
        System.out.println("Ornek Masa Ozeti (" + masaRapor.raporBasligiGetir() + "): " + masaRapor.raporSatiriOlustur());

        restoran.garsonPerformansRaporuYazdir();
    }

    // cikis yapmadan once son menu durumunu dosyaya yazar
    private static void verileriKaydetVeCik() {
        try {
            DosyaIslemleri.menuyuDosyayaKaydet(restoran.getMenuDeposu().tumunuGetir());
            System.out.println("\u001B[32mTum menu ve adisyon verileri 'veri/' klasorune kaydedildi. Iyi gunler!\u001B[0m");
        } catch (IOException e) {
            System.err.println("Dosya kaydetme hatasi: " + e.getMessage());
        }
    }
}