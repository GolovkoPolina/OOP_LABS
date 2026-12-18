package first;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*; // * эт все доступные статические элементы класса

class ProductTest {
    static Product product(String article, String name, double price, int qty, int rest) {
        return new BulkProduct(article, name, price, qty, rest, 2, 0.1, false, 100);
    }
    static Product product() { return product("A1", "Чаек", 100, 5, 2); }

    @Test void положительная_цена_и_нулевое_количество_допустимы() {
        Product p = product("A1", "Чай", 0.01, 0, 0);
        assertAll(() -> assertEquals(0.01, p.getPrice(), 0.000001),
                  () -> assertEquals(0, p.getQuantity()), () -> assertEquals(0, p.getRest()));
    }
    @ParameterizedTest @ValueSource(doubles = {0, -1, Double.NaN, Double.POSITIVE_INFINITY}) //примерр того как один метод запускает 4 теста
    void недопустимая_цена_отклоняется(double price) {
        assertThrows(IllegalArgumentException.class, () -> product("A1", "Чаек", price, 0, 0));
    }
    @ParameterizedTest @ValueSource(ints = {-1, -2})
    void отрицательное_количество_запрещено(int qty) {
        assertThrows(IllegalArgumentException.class, () -> product("A1", "Чаек", 100, qty, 0));
    }
    @Test void отрицательный_минимальный_остаток_запрещен() {
        assertThrows(IllegalArgumentException.class, () -> product("A1", "Чаек", 100, 0, -1));
    }
    @ParameterizedTest @NullAndEmptySource @ValueSource(strings = {" "})
    void пустой_артикул_запрещен(String article) {
        assertThrows(IllegalArgumentException.class, () -> product(article, "Чаек", 100, 0, 0));
    }
    @ParameterizedTest @NullAndEmptySource @ValueSource(strings = {" "})
    void пустое_название_запрещено(String name) {
        assertThrows(IllegalArgumentException.class, () -> product("A1", name, 100, 0, 0));
    }
    @Test void артикул_сохраняется_после_изменений() {
        Product p = product();
        p.changePrice(200); p.dose(2); p.ship(1); p.changeDimensions(3, 0.2, false);
        assertEquals("A1", p.getArticle());
    }
    @Test void название_и_размеры_заданного_товара_сохраняются() {
        Product p = product();
        assertAll(() -> assertEquals("Чаек", p.getName()),
                  () -> assertEquals(2.0, p.getDimensions().getWeight(), 0.000001),
                  () -> assertNotNull(p.getDimensions()));
    }
    @Test void приход_одной_единицы_увеличивает_остаток() {
        Product p = product(); p.dose(1); assertEquals(6, p.getQuantity());
    }
    @ParameterizedTest @ValueSource(ints = {0, -1})
    void неположительный_приход_запрещен(int qty) {
        Product p = product(); assertThrows(IllegalArgumentException.class, () -> p.dose(qty));
        assertEquals(5, p.getQuantity());
    }
    @Test void можно_отгрузить_весь_остаток() {
        Product p = product(); p.ship(5); assertEquals(0, p.getQuantity());
    }
    @Test void частичная_отгрузка_уменьшает_остаток() {
        Product p = product(); p.ship(1); assertEquals(4, p.getQuantity());
    }
    @Test void отгрузка_сверх_остатка_запрещена() {
        Product p = product(); assertThrows(IllegalStateException.class, () -> p.ship(6));
        assertEquals(5, p.getQuantity());
    }
    @ParameterizedTest @ValueSource(ints = {0, -1})
    void неположительная_отгрузка_запрещена(int qty) {
        Product p = product(); assertThrows(IllegalArgumentException.class, () -> p.ship(qty));
    }
    @Test void положительную_цену_можно_изменить() {
        Product p = product(); p.changePrice(0.01); assertEquals(0.01, p.getPrice(), 0.000001);
    }
    @ParameterizedTest @ValueSource(doubles = {0, -1, Double.NaN, Double.POSITIVE_INFINITY})
    void недопустимое_изменение_цены_отклоняется(double price) {
        Product p = product(); assertThrows(IllegalArgumentException.class, () -> p.changePrice(price));
        assertEquals(100.0, p.getPrice(), 0.000001);
    }
    @Test void цена_с_ндс_выше_исходной() {
        assertEquals(113.0, product().priceWithTax(), 0.000001);
    }
    @Test void нулевая_ставка_ндс_допустима() {
        assertEquals(100.0, product().priceWithTax(0), 0.000001);
    }
    @Test void отрицательная_ставка_ндс_запрещена() {
        assertThrows(IllegalArgumentException.class, () -> product().priceWithTax(-0.1));
    }
    @Test void размеры_можно_заменить_но_старый_объект_не_меняется() {
        Product p = product(); Dimensions before = p.getDimensions();
        p.changeDimensions(3, 0.5, true);
        assertAll(() -> assertEquals(2.0, before.getWeight(), 0.000001),
                  () -> assertEquals(3.0, p.getDimensions().getWeight(), 0.000001));
    }
    @ParameterizedTest @ValueSource(doubles = {0, -1, Double.NaN, Double.POSITIVE_INFINITY})
    void недопустимые_вес_и_объем_запрещены(double value) {
        assertAll(() -> assertThrows(IllegalArgumentException.class, () -> new Dimensions(value, 1, false)),
                  () -> assertThrows(IllegalArgumentException.class, () -> new Dimensions(1, value, false)));
    }
    @Test void положительные_размеры_допустимы() {
        Dimensions d = new Dimensions(0.01, 0.01, false);
        assertEquals(0.01, d.getVolume(), 0.000001);
    }
}
