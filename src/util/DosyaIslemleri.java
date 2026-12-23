package util;

import model.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

/**
 * Bölüm 11: Tarih/Saat ve Dosya İşlemleri (I/O) Yardımcı Sınıfı.
 */
public class DosyaIslemleri {
    // Bölüm 11.2: Platform bağımsız dosya yolu (File.separator)
    private static final String VERI_KLASORU = "veri";
    private static final String MENU_DOSYASI = VERI_KLASORU + File.separator + "menu_kayitlari.txt";
    private static final String RAPOR_DOSYASI = VERI_KLASORU + File.separator + "adisyon_gecmisi.txt";

    // Bölüm 11.2: FileWriter + BufferedWriter ve try-with-resources (Bölüm 9)
    public static void menuyuDosyayaKaydet(List<MenuUrunu> urunler) throws IOException {
        File klasor = new File(VERI_KLASORU);
        if (!klasor.exists()) {
            klasor.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(MENU_DOSYASI))) {
            for (MenuUrunu u : urunler) {
                writer.write(u.kategoriGetir() + ";" + u.getAd() + ";" + u.getTemelFiyat() + ";" + u.getKalori());
                writer.newLine();
            }
        }
    }

    // Bölüm 11.2: Scanner(File) ile okuma ve hasNextLine kontrolü
    public static int menuyuDosyadanOkuVeSay() {
        File dosya = new File(MENU_DOSYASI);
        if (!dosya.exists()) return 0;

        int okunanSatir = 0;
        try (Scanner fileScanner = new Scanner(dosya)) {
            while (fileScanner.hasNextLine()) {
                String satir = fileScanner.nextLine();
                if (!satir.trim().isEmpty()) {
                    okunanSatir++;
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Menü dosyası henüz oluşturulmamış.");
        }
        return okunanSatir;
    }

    // Bölüm 11.1: LocalDateTime, DateTimeFormatter, SimpleDateFormat, Date, isBefore, plusDays
    public static void adisyonFisiYazdir(Masa masa, double odenenTutar) {
        File klasor = new File(VERI_KLASORU);
        if (!klasor.exists()) klasor.mkdirs();

        // Tarih / Saat Sınıfları (LocalDateTime, DateTimeFormatter, Date, SimpleDateFormat, LocalDate)
        LocalDateTime simdi = LocalDateTime.now();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String arsivTarihi = sdf.format(new Date());

        // Tarih karşılaştırma (isBefore / isAfter) ve Gün Ekleme (plusDays)
        LocalDate bugun = LocalDate.now();
        LocalDate kampanyaBitis = bugun.plusDays(15);
        boolean kampanyaAktifMi = bugun.isBefore(kampanyaBitis);

        long gecenDakika = 1;
        if (masa.getAcilisZamani() != null) {
            gecenDakika = Math.max(1, ChronoUnit.MINUTES.between(masa.getAcilisZamani(), simdi));
        }

        // Paket içi metoda erişim (HesaplayiciUtil.paraBirimiFormatla)
        String formatliTutar = HesaplayiciUtil.paraBirimiFormatla(odenenTutar);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(RAPOR_DOSYASI, true))) {
            bw.write("=== ADİSYON FİŞİ [" + arsivTarihi + "] ===");
            bw.newLine();
            bw.write("Masa No: " + masa.getMasaNo() + " | Kapanış: " + simdi.format(dtf));
            bw.newLine();
            bw.write("Masada Kalma Süresi: " + gecenDakika + " dk | Kampanya Aktif: " + kampanyaAktifMi);
            bw.newLine();
            bw.write("Toplam Ödenen: " + formatliTutar);
            bw.newLine();
            bw.write("-----------------------------------------");
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Fiş yazma hatası: " + e.getMessage());
        }
    }

    // Bölüm 11.2: BufferedReader + FileReader kullanımı
    public static void gecmisRaporlariOku() {
        File dosya = new File(RAPOR_DOSYASI);
        if (!dosya.exists()) {
            System.out.println("Henüz kaydedilmiş adisyon geçmişi bulunmuyor.");
            return;
        }
        System.out.println("\n--- DOSYADAN OKUNAN GEÇMİŞ ADİSYONLAR ---");
        try (BufferedReader br = new BufferedReader(new FileReader(dosya))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                System.out.println(satir);
            }
        } catch (IOException e) {
            System.err.println("Rapor okuma hatası: " + e.getMessage());
        }
    }
}
