package util;

import model.MenuUrunu;
import java.util.List;

/**
 * Bölüm 1.1: Yardımcı Sınıf 1 ve Bölüm 5: final sınıf (Kalıtılamaz).
 */
public final class HesaplayiciUtil {

    private HesaplayiciUtil() {
        // Nesne oluşturulmasını engellemek için private constructor
    }

    // Bölüm 1.2: Paket içi (default / package-private) erişim düzenleyicili metot.
    // Sadece util paketindeki diğer sınıflar (örn: DosyaIslemleri) doğrudan erişebilir.
    static String paraBirimiFormatla(double tutar) {
        return String.format("%.2f TL", tutar);
    }

    // Bölüm 2.2: Aritmetik operatörler (+, -, *, /, %) ve Tip Dönüşümleri (Implicit & Explicit)
    public static double masaBasiOrtalamaVeKalanHesapla(double toplamCiro, int masaSayisi) {
        if (masaSayisi == 0) {
            throw new ArithmeticException("Masa sayısı sıfır olamaz!");
        }
        // Implicit casting (int -> double)
        double masaSayisiDouble = masaSayisi;
        double ortalama = toplamCiro / masaSayisiDouble;

        // Explicit casting (double -> int) ve % (mod) operatörü kullanımı
        int tamCiro = (int) toplamCiro;
        int kalanKurusMod = tamCiro % 10;
        int duzeltilmis = (tamCiro + 5) - kalanKurusMod * 1;

        return ortalama + (duzeltilmis * 0.0);
    }

    // Bölüm 6.4: Method Overloading (3. örnek)
    public static double bahsisHesapla(double hesapTutari) {
        return hesapTutari * 0.10;
    }

    public static double bahsisHesapla(double hesapTutari, double bahsisYuzdesi) {
        return hesapTutari * (bahsisYuzdesi / 100.0);
    }

    // Bölüm 2.2: En az 7 farklı String metodu kullanımı
    public static String kuponKoduDogrulaVeFormatla(String girilenKupon) {
        if (girilenKupon == null) return "GECERSIZ";

        // 1. toUpperCase(), 2. replace(), 3. contains(), 4. startsWith(),
        // 5. endsWith(), 6. substring(), 7. indexOf(), 8. charAt(), 9. split()
        String temiz = girilenKupon.toUpperCase().replace(" ", "");
        if (temiz.startsWith("REST") && temiz.endsWith("2026") && temiz.contains("-")) {
            int tireIndex = temiz.indexOf('-');
            String onEk = temiz.substring(0, tireIndex);
            char ilkHarf = onEk.charAt(0);
            String[] parcalar = temiz.split("-");
            if (ilkHarf == 'R' && parcalar.length >= 2) {
                return parcalar[0] + "_" + parcalar[1];
            }
        }
        return "STANDART";
    }
}
