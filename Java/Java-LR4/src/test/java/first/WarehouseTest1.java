package first;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WarehouseTest {
    private Product item(String article, double price, int qty) {
        return ProductTest.product(article, "Чаек", price, qty, 2);
    }
    @Test void склад_вмещает_один_товар() {
        Warehouse w = new Warehouse(1); Product p = item("A1", 100, 1);
        w.doseProduct(p, new ShelfRule()); assertSame(p, w.findByArticle("A1"));
    }
    @Test void нулевая_вместимость_запрещена() {
        assertThrows(IllegalArgumentException.class, () -> new Warehouse(0));
    }
    @Test void пустая_ссылка_на_товар_запрещена() {
        Warehouse w = new Warehouse(1);
        assertThrows(NullPointerException.class, () -> w.doseProduct(null, new ShelfRule()));
    }
    @Test void дубликат_артикула_запрещен() {
        Warehouse w = new Warehouse(2); w.doseProduct(item("A1", 100, 1), new ShelfRule());
        assertThrows(IllegalStateException.class, () -> w.doseProduct(item("A1", 200, 1), new ShelfRule()));
    }
    @Test void переполнение_склада_запрещено() {
        Warehouse w = new Warehouse(1); w.doseProduct(item("A1", 100, 1), new ShelfRule());
        assertThrows(IllegalStateException.class, () -> w.doseProduct(item("A2", 200, 1), new ShelfRule()));
    }
    @Test void неподходящее_хранение_запрещено() {
        Warehouse w = new Warehouse(1);
        assertThrows(IllegalStateException.class, () -> w.doseProduct(item("A1", 100, 1), new SafeRule()));
    }
    @Test void массив_товаров_возвращается_копией() {
        Warehouse w = new Warehouse(1); Product p = item("A1", 100, 1);
        w.doseProduct(p, new ShelfRule()); w.getProducts()[0] = null;
        assertSame(p, w.getProducts()[0]);
    }
    @Test void общая_стоимость_включает_последний_товар() {
        Warehouse w = new Warehouse(3);
        w.doseProduct(item("A1", 100, 2), new ShelfRule());
        w.doseProduct(item("A2", 50, 3), new ShelfRule());
        assertEquals(350.0, w.getMnogoValue(), 0.000001);
    }
    @Test void отсутствующий_товар_не_отгружается() {
        assertFalse(new Warehouse(1).shipByArticle("A1", 1));
    }
    @Test void отгрузка_по_артикулу_работает() {
        Warehouse w = new Warehouse(1); Product p = item("A1", 100, 1);
        w.doseProduct(p, new ShelfRule()); assertTrue(w.shipByArticle("A1", 1));
        assertEquals(0, p.getQuantity());
    }
    @Test void остаток_ниже_минимума_попадает_в_список() {
        Warehouse w = new Warehouse(2); Product low = item("A1", 100, 1);
        w.doseProduct(low, new ShelfRule()); w.doseProduct(item("A2", 100, 2), new ShelfRule());
        assertEquals(java.util.List.of(low), w.getLowRestProducts());
    }
}
