package exception;

/**
 * Ürün fiyatı veya indirim oranı negatif/geçersiz girildiğinde
 * fırlatılan Unchecked (RuntimeException) hata sınıfı.
 */
public class GecersizFiyatException extends RuntimeException {
    public GecersizFiyatException(String mesaj) {
        super(mesaj);
    }
}
