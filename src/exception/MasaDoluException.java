package exception;

/**
 * Zaten dolu olan bir masayi tekrar acmaya calisinca firlatilan hata sinifi.
 */
public class MasaDoluException extends Exception {
    private final int masaNo;

    // hata mesaji ve dolu olan masa numarasini alir
    public MasaDoluException(String mesaj, int masaNo) {
        super(mesaj);
        this.masaNo = masaNo;
    }

    // hataya sebep olan masa numarasini doner
    public int getMasaNo() {
        return masaNo;
    }
}