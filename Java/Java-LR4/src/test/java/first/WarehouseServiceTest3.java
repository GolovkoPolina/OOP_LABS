package first;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WarehouseServiceTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 14);
    static class FixedTime implements TimeSource {
        private final LocalDate date;
        FixedTime(LocalDate date) { this.date = date; }
        public LocalDate today() { return date; }
    }
    static class FixedRandom implements RandomSource {
        private final int value;
        FixedRandom(int value) { this.value = value; }
        public int nextInt(int bound) { return value; } //баунд верхняя граница диапазона
    }
    static class MemoryRepository implements ProductRepository {
        final List<Product> products = new ArrayList<>();
        final List<Integer> cells = new ArrayList<>(); //класс-обёртка для типа int //а cell принимаемый номер ячейки
        public void save(Product product, int cell) { products.add(product); cells.add(cell); }
    }
    @Test void срок_годности_проверяется_по_фиксированной_дате() {
        WarehouseService s = new WarehouseService(new FixedTime(TODAY), new FixedRandom(0), new MemoryRepository());
        assertFalse(s.isExpired(TODAY.plusDays(1)));
        assertFalse(s.isExpired(TODAY));
        assertTrue(s.isExpired(TODAY.minusDays(1)));
    }
    @Test void выбор_ячейки_предсказуем_для_обоих_краев() {
        for (int cell : new int[]{0, 4}) {
            WarehouseService s = new WarehouseService(new FixedTime(TODAY), new FixedRandom(cell), new MemoryRepository());
            assertEquals(cell, s.register(ProductTest.product(), TODAY, new ShelfRule(), 5));
        }
    }
    @Test void товар_и_ячейка_сохраняются_в_памяти() {
        MemoryRepository repo = new MemoryRepository(); Product p = ProductTest.product();
        WarehouseService s = new WarehouseService(new FixedTime(TODAY), new FixedRandom(2), repo);
        s.register(p, TODAY, new ShelfRule(), 5);
        assertEquals(List.of(p), repo.products); //создаёт неизменяемый список, содержащий один товар p
        assertEquals(List.of(2), repo.cells);
    }
    @Test void просроченный_товар_не_сохраняется() {
        MemoryRepository repo = new MemoryRepository();
        WarehouseService s = new WarehouseService(new FixedTime(TODAY), new FixedRandom(2), repo);
        assertThrows(IllegalStateException.class, () -> s.register(ProductTest.product(), TODAY.minusDays(1), new ShelfRule(), 5));
        assertTrue(repo.products.isEmpty()); //hrgj ghjlfrnc реальный список товаров, сохранённых нашим сервисои
    }
}
