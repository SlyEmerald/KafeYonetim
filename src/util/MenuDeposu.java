package util;

import model.MenuUrunu;
import java.util.ArrayList;
import java.util.List;

/**
 * MenuUrunu ve alt siniflarini saklayan generic depo sinifi.
 */
public class MenuDeposu<T extends MenuUrunu> {
    private List<T> ogeler = new ArrayList<>();

    // depoya yeni urun ekler
    public void ekle(T oge) {
        ogeler.add(oge);
    }

    // depodan urunu siler
    public boolean sil(T oge) {
        return ogeler.remove(oge);
    }

    // belirli indexteki urunu yenisiyle degistirir
    public void guncelle(int index, T yeniOge) {
        if (index >= 0 && index < ogeler.size()) {
            ogeler.set(index, yeniOge);
        }
    }

    // verilen indexteki urunu getirir
    public T getir(int index) {
        return ogeler.get(index);
    }

    // aranan urunun listedeki sirasini doner
    public int indeksBul(T oge) {
        return ogeler.indexOf(oge);
    }

    // depodaki tum urunleri liste olarak doner
    public List<T> tumunuGetir() {
        return ogeler;
    }

    // herhangi bir turdeki diziyi tek satirda yazdiran generic metot
    public static <E> void diziYazdir(E[] dizi) {
        for (E eleman : dizi) {
            System.out.print("[" + eleman + "] ");
        }
        System.out.println();
    }

    // herhangi bir listenin eleman sayisini guvenli sekilde donen generic metot
    public static <K> int koleksiyonBoyutuBul(List<K> liste) {
        return liste == null ? 0 : liste.size();
    }

    // Number turevi sayisal listelerin toplamini hesaplar
    public static double sayisalListeyiTopla(List<? extends Number> sayilar) {
        double toplam = 0.0;
        for (Number n : sayilar) {
            toplam += n.doubleValue();
        }
        return toplam;
    }

    // her turden listeyi ekrana basmak icin wildcard metodu
    public static void genelListeYazdir(List<?> liste) {
        for (Object oge : liste) {
            System.out.println("  * " + oge);
        }
    }
}