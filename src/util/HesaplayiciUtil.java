package util;

/**
 * Indirim, bahsis, ortalama ve kupon dogrulama gibi hesaplari yapan yardimci sinif.
 * Sadece yardimci metotlar icerdigi icin kalitilmasin diye final yapildi.
 */
public final class HesaplayiciUtil {
    private static final String[] GECERLI_KAMPANYA_ONEKLERI;

    // gecerli kupon oneklerini uygulama baslarken hazirliyoruz
    static {
        GECERLI_KAMPANYA_ONEKLERI = new String[]{"REST", "KAFE"};
    }

    // disaridan new HesaplayiciUtil() yapilamasin diye private constructor
    private HesaplayiciUtil() {
    }

    // sadece util paketindeki DosyaIslemleri kullanabilsin diye paket ici erisim biraktik
    static String paraBirimiFormatla(double tutar) {
        return String.format("%.2f TL", tutar);
    }

    // toplam ciroyu kapanan masa sayisina boler; masa yoksa ArithmeticException firlatir
    public static double masaBasiOrtalamaHesapla(double toplamCiro, int kapatilanMasaSayisi) {
        if (kapatilanMasaSayisi == 0) {
            throw new ArithmeticException("Henuz hesap kesilen masa olmadigi icin ortalama hesaplanamiyor.");
        }
        // int degisken double'a otomatik (implicit) donusuyor
        double bolunecekMasa = kapatilanMasaSayisi;
        return toplamCiro / bolunecekMasa;
    }

    // gecen toplam dakikayi saat ve dakika olarak formatlar (/ ve % kullanimi)
    public static String sureyiFormatla(long toplamDakika) {
        long saat = toplamDakika / 60;
        long kalanDakika = toplamDakika % 60;
        if (saat > 0) {
            return saat + " sa " + kalanDakika + " dk";
        }
        return kalanDakika + " dk";
    }

    // odenen tutara gore musterinin kazanacagi tam puan degerini hesaplar
    public static int sadakatPuaniHesapla(double odenenTutar) {
        // kusurati atip tam puan vermek icin explicit cast yapiyoruz
        return (int) (odenenTutar / 10.0);
    }

    // varsayilan %10 bahsis tutarini hesaplar
    public static double bahsisHesapla(double hesapTutari) {
        return hesapTutari * 0.10;
    }

    // kullanicinin istedigi yuzdeye gore bahsis tutarini hesaplar
    public static double bahsisHesapla(double hesapTutari, double bahsisYuzdesi) {
        return hesapTutari * (bahsisYuzdesi / 100.0);
    }

    // girilen kupon kodunu temizleyip formatinin dogrulugunu kontrol eder
    public static String kuponKoduDogrulaVeFormatla(String girilenKupon) {
        if (girilenKupon == null || girilenKupon.trim().isEmpty()) {
            return "STANDART";
        }

        String temiz = girilenKupon.trim().toUpperCase().replace(" ", "");
        if ((temiz.startsWith(GECERLI_KAMPANYA_ONEKLERI[0]) || temiz.startsWith(GECERLI_KAMPANYA_ONEKLERI[1]))
                && temiz.endsWith("2026") && temiz.contains("-")) {
            int tireIndex = temiz.indexOf('-');
            String onEk = temiz.substring(0, tireIndex);
            char ilkHarf = onEk.charAt(0);
            String[] parcalar = temiz.split("-");
            if ((ilkHarf == 'R' || ilkHarf == 'K') && parcalar.length >= 2) {
                return parcalar[0] + "_" + parcalar[1];
            }
        }
        return "GECERSIZ";
    }
}