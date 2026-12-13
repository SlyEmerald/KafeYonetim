package exception;

/**
 * Bos string, hatali gramaj, gecersiz kapasite gibi alan dogrulamalarinda kullanilir.
 */
public class GecersizVeriException extends RuntimeException {

    // dogrulamadan gecemeyen veri icin hata mesaji tutar
    public GecersizVeriException(String mesaj) {
        super(mesaj);
    }
}