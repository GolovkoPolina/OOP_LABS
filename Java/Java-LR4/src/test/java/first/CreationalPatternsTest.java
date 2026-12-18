package first;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CreationalPatternsTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 14);
    private static ProductSpec spec(double value) {
        return new ProductSpec("A1", "Чай", 100, 5, 2, 2, 0.1, false, value);
    }
    private static InvoiceBuilder invoice() {
        return new InvoiceBuilder().supplier("Поставщик").date(DATE)
                .addLine(new InvoiceLine("A1", 5, 100));
    }
    private static ReceivingService receiving(PriceLookup catalog, WarehouseServiceTest.MemoryRepository repo) {
        WarehouseService warehouse = new WarehouseService(new WarehouseServiceTest.FixedTime(DATE),
                new WarehouseServiceTest.FixedRandom(2), repo);
        return new ReceivingService(catalog, warehouse);
    }
    @Test void подставной_каталог_разрешает_приход_по_правильной_цене() {
        WarehouseServiceTest.MemoryRepository repo = new WarehouseServiceTest.MemoryRepository();
        Product product = ProductTest.product();
        assertEquals(2, receiving(article -> 100, repo).receive(product, DATE, new ShelfRule(), 5));
        assertEquals(List.of(product), repo.products);
    }
    @Test void подставной_каталог_отклоняет_неверную_цену() { //возник искл и не попал на склад
        WarehouseServiceTest.MemoryRepository repo = new WarehouseServiceTest.MemoryRepository();
        ReceivingService service = receiving(article -> 200, repo);
        assertThrows(IllegalArgumentException.class,
                () -> service.receive(ProductTest.product(), DATE, new ShelfRule(), 5));
        assertTrue(repo.products.isEmpty());
    }

    //////
    /////

    /////
    /////
    ///////ВОТ ТУТ СИНГЛТОН НЕ СПРАВИТЬСЯ НЕ ДАСТ ИЗМЕНИТЬ НЕЗАВИСИМО
    @Test void каталоги_не_делят_состояние() {
        PriceCatalog a = new PriceCatalog(); PriceCatalog b = new PriceCatalog();
        a.put("A1", 100); b.put("A1", 200);
        assertEquals(100.0, a.priceOf("A1"), 0.001);
        assertEquals(200.0, b.priceOf("A1"), 0.001);
    }
    @Test void фабрика_создаёт_три_категории() {
        ProductFactory factory = new RegistryProductFactory();
        //assertInstance - проверяет является ли возвращённый объект экземпляром указанного класса
        assertInstanceOf(PerishableProduct.class, factory.create("perishable", spec(2)));
        assertInstanceOf(FragileProduct.class, factory.create("fragile", spec(300)));
        assertInstanceOf(BulkProduct.class, factory.create("bulk", spec(100)));
    }
    @Test void неизвестная_категория_отклоняется() {
        ProductFactory factory = new RegistryProductFactory();
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> factory.create("unknown", spec(2)));
        assertTrue(error.getMessage().contains("unknown")); 
        //contains— проверить содержит ли текст указанное слово
    }
    @Test void клиент_использует_фабрику_через_интерфейс() {
        IProduct expected = ProductTest.product();
        ProductCardService client = new ProductCardService((category, data) -> expected);
        assertSame(expected, client.createCard("bulk", spec(100)));
    }
    @Test void новая_категория_добавляется_регистрацией() {
        RegistryProductFactory factory = new RegistryProductFactory();
        factory.register("frozen", p -> new FreezeProduct(p.article(), p.name(), p.price(),
                p.quantity(), p.rest(), p.weight(), p.volume(), p.fragile()));
        assertEquals(-18.0, factory.create("frozen", spec(0)).getRequiredStorageTemperature(), 0.001);
    }
    @Test void дробный_срок_годности_отклоняется() {
        ProductFactory factory = new RegistryProductFactory();
        assertThrows(IllegalArgumentException.class, () -> factory.create("perishable", spec(1.5)));
    }
    @Test void корректная_накладная_собирается() {
        IncomingInvoice result = invoice().paymentTerms("Отсрочка").discount(10).build();
        assertEquals(450.0, result.total(), 0.001);
        assertEquals("Отсрочка", result.getPaymentTerms());
        assertEquals(DATE, result.getDate());
        assertEquals("Поставщик", result.getSupplier());
    }
    @Test void без_поставщика_сборка_запрещена() {
        assertThrows(IllegalArgumentException.class, () -> invoice().supplier(" ").build());
    }
    @Test void без_даты_сборка_запрещена() {
        assertThrows(IllegalArgumentException.class, () -> invoice().date(null).build());
    }
    @Test void пустая_накладная_не_создаётся() {
        assertThrows(IllegalArgumentException.class,
                () -> new InvoiceBuilder().supplier("Поставщик").date(DATE).build());
    }
    @Test void скидка_вне_диапазона_запрещена() {
        for (double discount : new double[]{-1, 101, Double.NaN})
            assertThrows(IllegalArgumentException.class, () -> invoice().discount(discount).build());
    }
    @Test void накладная_не_меняется_при_повторном_использовании_строителя() {
        InvoiceBuilder builder = invoice(); IncomingInvoice first = builder.build();
        builder.addLine(new InvoiceLine("A2", 1, 20));
        assertEquals(1, first.getLines().size());
        assertThrows(UnsupportedOperationException.class, () -> first.getLines().clear()); 
        //тут клиар не сработал возникает искл тк мы прописали что неизм - лист копи Оф
    }
    @Test void изменение_копии_не_меняет_образец() {
        List<InvoiceLine> input = new ArrayList<>(List.of(new InvoiceLine("A1", 5, 100)));
        SupplyTemplate original = new SupplyTemplate("Поставщик", input);
        SupplyTemplate copy = original.copy(); input.clear(); copy.changeQuantity(0, 10);
        assertEquals(5, original.getLines().get(0).quantity());
        assertEquals(10, copy.getLines().get(0).quantity());
        copy.addLine(new InvoiceLine("A2", 1, 200));
        assertEquals(1, original.getLines().size());
        assertEquals(2, copy.getLines().size());
        assertEquals(original.getSupplier(), copy.getSupplier());
    }
    @Test void пул_возвращает_очищенный_отчёт() {
        MovementReportPool pool = new MovementReportPool(1);
        MovementReport first = pool.acquire(); first.addMovement(12); pool.release(first);
        MovementReport second = pool.acquire();
        assertSame(first, second); assertEquals(0, second.size()); assertEquals(0L, second.total());
        assertThrows(IndexOutOfBoundsException.class, () -> second.movementAt(0));
        second.addMovement(-2); assertEquals(-2, second.movementAt(0)); pool.release(second);
    }
    @Test void исчерпанный_пул_и_двойной_возврат_отклоняются() {
        MovementReportPool pool = new MovementReportPool(1);
        MovementReport report = pool.acquire();
        assertThrows(IllegalStateException.class, pool::acquire);
        pool.release(report);
        assertThrows(IllegalArgumentException.class, () -> pool.release(report));
        assertThrows(IllegalArgumentException.class, () -> pool.release(new MovementReport()));
    }
}
