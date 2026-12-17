package first;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StorageCostTest {
    @Test void хранение_скоропортящегося_товара_с_двумя_днями_дороже() {
        Product p = new PerishableProduct("P", "Молочко", 100, 1, 0, 1, 0.1, false, 2);
        assertEquals(60.0, p.calculateStorageCost(), 0.000001);
    }
    @Test void при_трех_днях_надбавки_нет() {
        Product p = new PerishableProduct("P", "Молочко", 100, 1, 0, 1, 0.1, false, 3);
        assertEquals(10.0, p.calculateStorageCost(), 0.000001);
    }
    @Test void хрупкий_товар_учитывает_упаковку() {
        Product p = new FragileProduct("F", "Ваза", 100, 1, 0, 1, 0.1, true, 30);
        assertEquals(40.0, p.calculateStorageCost(), 0.000001);
    }
    @Test void весовой_товар_учитывает_вес() {
        assertEquals(20.0, ProductTest.product().calculateStorageCost(), 0.000001);
    }
    @Test void нулевой_срок_годности_запрещен() {
        assertThrows(IllegalArgumentException.class, () -> new ExpiryFeature(0));
    }
}
