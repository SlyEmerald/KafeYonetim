package exception;

/**
 * Fiyat, maas veya indirim orani mantiksiz girildiginde firlatilir.
 */
public class GecersizFiyatException extends RuntimeException {

    // hatali fiyat bilgisini aciklayan mesajla exception olusturur
    public GecersizFiyatException(String mesaj) {
        super(mesaj);
    }
}

//abcdefg