package first;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StructuralPatternsTest {
    private static Product product() {
        return new BulkProduct("A1", "Чай", 100, 5, 1, 2, 0.1, false, 100);
    }
    private static IncomingInvoice invoice(int count) {
        return new InvoiceBuilder().supplier("Поставщик").date(LocalDate.of(2026, 12, 14))
                .addLine(new InvoiceLine("A1", count, 100)).build();
    }

    @Test void адаптер_переводит_формат_цену_и_вес() {
        PriceSource source = new SupplierCsvAdapter(() -> new SupplierCsv.Response(0,
            "title,weight_lb,vendor_sku,unit_price\n\"Tea, black\",2,A1,\"100,50\""));
        PriceEntry entry = source.load().get(0);
        assertEquals("A1", entry.article());
        assertEquals("Tea, black", entry.name());
        assertEquals(100.5, entry.price(), 0.00001);
        assertEquals(0.90718474, entry.weightKg(), 0.00001);
    }
    @Test void код_ошибки_поставщика_превращается_в_исключение() {
        PriceSource source = new SupplierCsvAdapter(() -> new SupplierCsv.Response(17, "")); //source::load ссфдка на метод загрузки
        assertTrue(assertThrows(IllegalStateException.class, source::load).getMessage().contains("17"));
    }
    @Test void неверный_csv_отклоняется() {
        PriceSource source = new SupplierCsvAdapter(() -> new SupplierCsv.Response(0,
            "vendor_sku,title,unit_price,weight_lb\nA1,Tea,bad,2"));
        assertThrows(IllegalArgumentException.class, source::load);
    }
    @Test void отсутствие_поля_csv_отклоняется() {
        PriceSource source = new SupplierCsvAdapter(() -> new SupplierCsv.Response(0, "title,unit_price\nTea,5"));
        assertThrows(IllegalArgumentException.class, source::load);
    }

    static class TestRepository implements ReadableProductRepository {
        final MemoryProductRepository memory = new MemoryProductRepository();
        int reads, writes, failures;
        boolean permanentFailure;
        public void save(Product product, int cell) {
            writes++;
            if (permanentFailure) throw new IllegalArgumentException("Неверные данные");
            if (failures > 0) { failures--; throw new TemporaryStorageException("Сбой базы"); }
            memory.save(product, cell);
        }
        public Optional<StoredProduct> find(String article) { reads++; return memory.find(article); }
    }
    @Test void журнал_снаружи_повтора_видит_одну_операцию() {
        TestRepository base = new TestRepository(); base.failures = 1;
        List<String> log = new ArrayList<>();
        ReadableProductRepository repo = new LoggingProductRepository(new CachingProductRepository(
            new RetryingProductRepository(base, 2), 5, 100, () -> 0), log::add);
        repo.save(product(), 2);
        assertEquals(2, base.writes);
        assertEquals(List.of("save attempt: A1", "save success: A1"), log);
        repo.find("A1"); repo.find("A1");
        assertEquals(1, base.reads);
    }
    @Test void журнал_внутри_повтора_видит_обе_попытки() {
        TestRepository base = new TestRepository(); base.failures = 1;
        List<String> log = new ArrayList<>();
        ReadableProductRepository repo = new RetryingProductRepository(new CachingProductRepository(
            new LoggingProductRepository(base, log::add), 5, 100, () -> 0), 2);
        repo.save(product(), 2);
        assertEquals(List.of("save attempt: A1", "save failed: A1", "save attempt: A1", "save success: A1"), log);
        repo.find("A1"); repo.find("A1");
        assertEquals(1, base.reads);
    }
    @Test void кеш_чтения_сбрасывается_при_сохранении() {
        TestRepository base = new TestRepository();
        ReadableProductRepository repo = new CachingProductRepository(base, 5, 100, () -> 0);
        Product p = product(); repo.save(p, 1);
        assertEquals(5, repo.find("A1").orElseThrow().quantity());
        p.dose(3);
        assertEquals(5, repo.find("A1").orElseThrow().quantity());
        repo.save(p, 1);
        assertEquals(8, repo.find("A1").orElseThrow().quantity());
        assertEquals(2, base.reads);
    }
    @Test void повтор_ограничен_числом_попыток() {
        TestRepository base = new TestRepository(); base.failures = 5;
        ReadableProductRepository repo = new RetryingProductRepository(base, 3);
        assertThrows(TemporaryStorageException.class, () -> repo.save(product(), 1));
        assertEquals(3, base.writes);
    }
    @Test void постоянная_ошибка_не_повторяется() {
        TestRepository base = new TestRepository(); base.permanentFailure = true;
        ReadableProductRepository repo = new RetryingProductRepository(base, 3);
        assertThrows(IllegalArgumentException.class, () -> repo.save(product(), 1));
        assertEquals(1, base.writes);
    }
    @Test void кеш_репозитория_истекает_по_времени() {
        TestRepository base = new TestRepository(); long[] time = {0};
        ReadableProductRepository repo = new CachingProductRepository(base, 5, 100, () -> time[0]);
        repo.find("A1"); time[0] = 99; repo.find("A1");
        assertEquals(1, base.reads);
        time[0] = 100; repo.find("A1");
        assertEquals(2, base.reads);
    }

    @Test void стоимость_дерева_суммируется_на_четырех_уровнях() {
        StockCategory root = new StockCategory("Склад"), food = new StockCategory("Продукты"), tea = new StockCategory("Чай");
        root.add(food); food.add(tea); tea.add(new ProductLeaf(product()));
        root.add(new ProductLeaf(product()));
        StockNode node = root;
        assertEquals(1000.0, node.totalValue(), 0.00001);
    }
    @Test void добавление_себя_отклоняется() {
        StockCategory root = new StockCategory("Склад");
        assertThrows(IllegalArgumentException.class, () -> root.add(root));
    }
    @Test void косвенный_цикл_отклоняется() {
        StockCategory root = new StockCategory("Склад"), child = new StockCategory("Чай");
        root.add(child);
        assertThrows(IllegalArgumentException.class, () -> child.add(root));
    }
    @Test void удаление_листа_меняет_сумму() {
        StockCategory root = new StockCategory("Склад"); StockNode leaf = new ProductLeaf(product());
        root.add(leaf); root.remove(leaf);
        assertEquals(0.0, root.totalValue(), 0.00001);
    }

    @Test void приемка_проводит_накладные_и_уведомляет() {
        ReceiptLedger ledger = new ReceiptLedger(); List<IncomingInvoice> notices = new ArrayList<>();
        ReceivingFacade facade = new ReceivingFacade(new InvoiceValidator(), new LedgerPosting(ledger), new StockBalanceCalculator(), notices::add);
        facade.receive(invoice(5)); facade.receive(invoice(3));
        assertEquals(8, ledger.current().stock().get("A1").intValue());
        assertEquals(2, ledger.current().invoices().size());
        assertEquals(2, notices.size());
    }
    @Test void отказ_уведомления_не_меняет_существующие_остатки() {
        ReceiptLedger ledger = new ReceiptLedger(); StockPosting posting = new LedgerPosting(ledger);
        StockBalance balance = new StockBalanceCalculator();
        new ReceivingFacade(new InvoiceValidator(), posting, balance, i -> {}).receive(invoice(5));
        ReceiptLedger.State before = ledger.current();
        ReceivingFacade facade = new ReceivingFacade(new InvoiceValidator(), posting, balance,
            i -> { throw new IllegalStateException("Закупщик недоступен"); });
        assertThrows(IllegalStateException.class, () -> facade.receive(invoice(3)));
        assertSame(before, ledger.current());
    }
    @Test void отказ_пересчета_не_меняет_остатки_и_не_уведомляет() {
        ReceiptLedger ledger = new ReceiptLedger(); List<IncomingInvoice> notices = new ArrayList<>();
        ReceivingFacade facade = new ReceivingFacade(new InvoiceValidator(), new LedgerPosting(ledger),
            i -> { throw new IllegalStateException("Сбой пересчета"); }, notices::add);
        assertThrows(IllegalStateException.class, () -> facade.receive(invoice(3)));
        assertTrue(ledger.current().stock().isEmpty());
        assertTrue(ledger.current().invoices().isEmpty());
        assertTrue(notices.isEmpty());
    }
    @Test void пустая_накладная_не_проводится() {
        ReceiptLedger ledger = new ReceiptLedger(); List<IncomingInvoice> notices = new ArrayList<>();
        ReceivingFacade facade = new ReceivingFacade(new InvoiceValidator(), new LedgerPosting(ledger), new StockBalanceCalculator(), notices::add);
        IncomingInvoice empty = new IncomingInvoice("Поставщик", List.of(), LocalDate.of(2026, 12, 14), "", 0);
        assertThrows(IllegalArgumentException.class, () -> facade.receive(empty));
        assertTrue(ledger.current().invoices().isEmpty()); assertTrue(notices.isEmpty());
    }
    @Test void прогноз_можно_получить_без_фасада_и_проведения() {
        ReceiptLedger ledger = new ReceiptLedger(); StockPosting posting = new LedgerPosting(ledger);
        StockBalance balance = new StockBalanceCalculator();
        assertEquals(5, balance.recalculate(posting.prepare(invoice(5))).stock().get("A1").intValue());
        assertTrue(ledger.current().stock().isEmpty());
    }

    @Test void карточка_загружается_только_при_первом_обращении() {
        CountingProductInfo base = new CountingProductInfo(a -> 7); int[] loads = {0};
        ProductInfoSource proxy = new LazyProductInfo(() -> { loads[0]++; return base; }, 5, 100, () -> 0);
        assertEquals(0, loads[0]); assertEquals(0, base.detailCalls());
        assertEquals(List.of("A1.jpg"), proxy.details("A1").images()); proxy.details("A1");
        assertEquals(1, loads[0]); assertEquals(1, base.detailCalls());
    }
    @Test void остатки_обновляются_ровно_на_границе_ttl() {
        long[] time = {0}; int[] stock = {7};
        CountingProductInfo base = new CountingProductInfo(a -> stock[0]);
        ProductInfoSource proxy = new LazyProductInfo(() -> base, 5, 100, () -> time[0]);
        assertEquals(7, proxy.stock("A1")); stock[0] = 9; time[0] = 99;
        assertEquals(7, proxy.stock("A1")); assertEquals(1, base.stockCalls());
        time[0] = 100;
        assertEquals(9, proxy.stock("A1")); assertEquals(2, base.stockCalls());
    }
    @Test void явный_сброс_обновляет_остатки() {
        int[] stock = {7}; CountingProductInfo base = new CountingProductInfo(a -> stock[0]);
        LazyProductInfo proxy = new LazyProductInfo(() -> base, 5, 100, () -> 0);
        proxy.stock("A1"); stock[0] = 9; proxy.invalidate("A1");
        assertEquals(9, proxy.stock("A1")); assertEquals(2, base.stockCalls());
        proxy.clear(); proxy.stock("A1"); assertEquals(3, base.stockCalls());
    }
    @Test void кеш_ограничен_размером() {
        CountingProductInfo base = new CountingProductInfo(a -> 7);
        ProductInfoSource proxy = new LazyProductInfo(() -> base, 2, 100, () -> 0);
        proxy.stock("A"); proxy.stock("B"); proxy.stock("A"); proxy.stock("C"); proxy.stock("B");
        assertEquals(4, base.stockCalls());
    }
    @Test void тысяча_чтений_дает_одно_обращение_к_источнику() {
        CountingProductInfo base = new CountingProductInfo(a -> 7);
        ProductInfoSource proxy = new LazyProductInfo(() -> base, 2, 100, () -> 0);
        for (int i = 0; i < 1000; i++) { assertEquals(7, proxy.stock("A1")); proxy.details("A1"); }
        assertEquals(1, base.stockCalls()); assertEquals(1, base.detailCalls());
    }
}
