package util;

import model.MenuUrunu;
import java.util.ArrayList;
import java.util.List;

/**
 * Bölüm 8.1: Sınırlı tür parametreli (<T extends MenuUrunu>) Generic Sınıf.
 */
public class MenuDeposu<T extends MenuUrunu> {
    private List<T> ogeler = new ArrayList<>();

    public void ekle(T oge) {
        ogeler.add(oge);
    }

    public boolean sil(T oge) {
        return ogeler.remove(oge);
    }

    public void guncelle(int index, T yeniOge) {
        if (index >= 0 && index < ogeler.size()) {
            ogeler.set(index, yeniOge);
        }
    }

    public T getir(int index) {
        return ogeler.get(index);
    }

    public List<T> tumunuGetir() {
        return ogeler;
    }

    // Bölüm 8.1: Generic Metot 1
    public static <E> void diziYazdir(E[] dizi) {
        for (E eleman : dizi) {
            System.out.print(eleman + " | ");
        }
        System.out.println();
    }

    // Bölüm 8.1: Generic Metot 2
    public static <K> int koleksiyonBoyutuBul(List<K> liste) {
        return liste == null ? 0 : liste.size();
    }

    // Bölüm 8.1: Wildcard (List<? extends Number>) kullanımı
    public static double sayisalListeyiTopla(List<? extends Number> sayilar) {
        double toplam = 0.0;
        for (Number n : sayilar) {
            toplam += n.doubleValue();
        }
        return toplam;
    }
}
