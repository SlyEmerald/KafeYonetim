package util;

import model.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Menu kayitlarini ve kesilen adisyon fislerini dosyaya yazip okuyan sinif.
 */
public class DosyaIslemleri {
    // isletim sistemine gore / veya \ ayiracini otomatik almasi icin File.separator kullandik
    private static final String VERI_KLASORU = "veri";
    private static final String MENU_DOSYASI = VERI_KLASORU + File.separator + "menu_kayitlari.txt";
    private static final String RAPOR_DOSYASI = VERI_KLASORU + File.separator + "adisyon_gecmisi.txt";

    // guncel menu listesini dosyaya kaydeder
    public static void menuyuDosyayaKaydet(List<MenuUrunu> urunler) throws IOException {
        File klasor = new File(VERI_KLASORU);
        if (!klasor.exists()) {
            klasor.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(MENU_DOSYASI))) {
            for (MenuUrunu u : urunler) {
                writer.write(u.dosyaSatirinaCevir());
                writer.newLine();
            }
        }
    }

    // program acilirken kayitli menuyu Scanner(File) ile okuyup nesnelere cevirir
    public static List<MenuUrunu> menuyuDosyadanYukle() {
        List<MenuUrunu> yuklenenler = new ArrayList<>();
        File dosya = new File(MENU_DOSYASI);
        if (!dosya.exists()) {
            return yuklenenler;
        }

        Scanner fileScanner = null;
        try {
            fileScanner = new Scanner(dosya, "UTF-8");
            while (fileScanner.hasNextLine()) {
                String satir = fileScanner.nextLine().trim();
                if (satir.isEmpty()) {
                    continue;
                }

                // noktali virgule gore parcalayip hasNext kontrolleriyle guvenli okuma yapiyoruz
                Scanner satirScanner = new Scanner(satir);
                satirScanner.useDelimiter(";");
                satirScanner.useLocale(Locale.US);

                try {
                    if (!satirScanner.hasNext()) continue;
                    String tur = satirScanner.next();

                    if (!satirScanner.hasNext()) continue;
                    String ad = satirScanner.next();

                    if (!satirScanner.hasNextDouble()) continue;
                    double fiyat = satirScanner.nextDouble();

                    if (!satirScanner.hasNextInt()) continue;
                    int kalori = satirScanner.nextInt();

                    if (tur.equals("ANAYEMEK")) {
                        if (!satirScanner.hasNextInt()) continue;
                        int gramaj = satirScanner.nextInt();
                        if (!satirScanner.hasNextInt()) continue;
                        int sure = satirScanner.nextInt();
                        if (!satirScanner.hasNextBoolean()) continue;
                        boolean acili = satirScanner.nextBoolean();
                        if (!satirScanner.hasNext()) continue;
                        String garnitur = satirScanner.next();
                        yuklenenler.add(new AnaYemek(ad, fiyat, kalori, gramaj, sure, acili, garnitur));
                    } else if (tur.equals("TATLI")) {
                        if (!satirScanner.hasNextInt()) continue;
                        int gramaj = satirScanner.nextInt();
                        if (!satirScanner.hasNextBoolean()) continue;
                        boolean dondurmali = satirScanner.nextBoolean();
                        if (!satirScanner.hasNext()) continue;
                        String serbet = satirScanner.next();
                        yuklenenler.add(new Tatli(ad, fiyat, kalori, gramaj, dondurmali, serbet));
                    } else if (tur.equals("ICECEK")) {
                        if (!satirScanner.hasNextBoolean()) continue;
                        boolean soguk = satirScanner.nextBoolean();
                        if (!satirScanner.hasNextInt()) continue;
                        short hacim = (short) satirScanner.nextInt();
                        if (!satirScanner.hasNext()) continue;
                        char boy = satirScanner.next().charAt(0);
                        yuklenenler.add(new Icecek(ad, fiyat, kalori, soguk, hacim, boy));
                    }
                } finally {
                    satirScanner.close();
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Menu dosyasi bulunamadi, varsayilan liste yuklenecek.");
        } finally {
            // acilan dosya scanner'ini hata olsa da olmasa da kapatiyoruz
            if (fileScanner != null) {
                fileScanner.close();
            }
        }
        return yuklenenler;
    }

    // hesap kesildiginde tarih-saat bilgileriyle fis olusturup dosyanin sonuna ekler
    public static void adisyonFisiYazdir(Masa masa, double odenenTutar, int kazanilanPuan) {
        File klasor = new File(VERI_KLASORU);
        if (!klasor.exists()) {
            klasor.mkdirs();
        }

        LocalDateTime simdi = LocalDateTime.now();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String arsivTarihi = sdf.format(new Date());

        // kampanya bitis tarihini bugune 15 gun ekleyip karsilastiriyoruz
        LocalDate bugun = LocalDate.now();
        LocalDate kampanyaBitis = bugun.plusDays(15);
        boolean kampanyaAktifMi = bugun.isBefore(kampanyaBitis) && !bugun.isAfter(kampanyaBitis);

        long gecenDakika = 1;
        if (masa.getAcilisZamani() != null) {
            gecenDakika = Math.max(1, ChronoUnit.MINUTES.between(masa.getAcilisZamani(), simdi));
        }

        String formatliTutar = HesaplayiciUtil.paraBirimiFormatla(odenenTutar);
        String sureMetni = HesaplayiciUtil.sureyiFormatla(gecenDakika);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(RAPOR_DOSYASI, true))) {
            bw.write("=== ADISYON FISI [" + arsivTarihi + "] ===");
            bw.newLine();
            bw.write("Masa No: " + masa.getMasaNo() + " | Kapanis: " + simdi.format(dtf));
            bw.newLine();
            bw.write("Oturma Suresi: " + sureMetni + " | Kampanya Gecerli: " + kampanyaAktifMi);
            bw.newLine();
            bw.write("Toplam Odenen: " + formatliTutar + " | Kazanilan Puan: " + kazanilanPuan);
            bw.newLine();
            bw.write("-----------------------------------------");
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Fis yazilirken hata olustu: " + e.getMessage());
        }
    }

    // daha once kesilmis fisleri BufferedReader ile satir satir okuyup ekrana basar
    public static void gecmisRaporlariOku() {
        File dosya = new File(RAPOR_DOSYASI);
        if (!dosya.exists()) {
            System.out.println("Henuz kaydedilmis adisyon gecmisi bulunmuyor.");
            return;
        }
        System.out.println("\nDOSYADAN OKUNAN GECMIS ADISYONLAR");
        try (BufferedReader br = new BufferedReader(new FileReader(dosya))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                System.out.println(satir);
            }
        } catch (IOException e) {
            System.err.println("Rapor okuma hatasi: " + e.getMessage());
        }
    }
}