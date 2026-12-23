package exception;

/**
 * Dolu veya rezerve olan bir masaya tekrar müşteri alınmaya çalışıldığında
 * fırlatılan Checked (kontrol edilen) Exception sınıfı.
 */
public class MasaDoluException extends Exception {
    private final int masaNo;

    public MasaDoluException(String mesaj, int masaNo) {
        super(mesaj);
        this.masaNo = masaNo;
    }

    public int getMasaNo() {
        return masaNo;
    }
}
