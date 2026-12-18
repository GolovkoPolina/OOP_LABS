package first;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class Lab5Demo {
    public static void main(String[] args) {
        SupplierCsv supplier = () -> new SupplierCsv.Response(0,
            "vendor_sku,title,unit_price,weight_lb\nA1,Tea,\"100,50\",2");
        PriceSource prices = new SupplierCsvAdapter(supplier);
        System.out.println(prices.load());

        Product product = new BulkProduct("A1", "Чай", 100.5, 5, 1, 2, 0.1, false, 100);
        List<String> log = new ArrayList<>();
        ReadableProductRepository repository = new LoggingProductRepository(
            new CachingProductRepository(new RetryingProductRepository(new MemoryProductRepository(), 3),
                32, 5000, System::currentTimeMillis), log::add);
        WarehouseService warehouse = new WarehouseService(() -> LocalDate.of(2026, 12, 14),
            bound -> 1, repository);
        warehouse.register(product, LocalDate.of(2026, 12, 15), new ShelfRule(), 5);
        System.out.println(repository.find("A1"));
        System.out.println(log);

        StockCategory root = new StockCategory("Склад");
        StockCategory food = new StockCategory("Продукты");
        StockCategory tea = new StockCategory("Чай");
        root.add(food); food.add(tea); tea.add(new ProductLeaf(product));
        StockNode node = root;
        System.out.println("Стоимость дерева: " + node.totalValue());

        IncomingInvoice invoice = new InvoiceBuilder().supplier("Поставщик").date(LocalDate.of(2026, 12, 14))
            .addLine(new InvoiceLine("A1", 5, 100.5)).build();
        ReceiptLedger ledger = new ReceiptLedger();
        StockPosting posting = new LedgerPosting(ledger);
        StockBalance balance = new StockBalanceCalculator();
        ReceivingFacade facade = new ReceivingFacade(new InvoiceValidator(), posting, balance,
            i -> System.out.println("Закупщик уведомлен: " + i.getSupplier()));
        facade.receive(invoice);
        // Нестандартный сценарий: получить прогноз остатков без проведения накладной.
        System.out.println("Прогноз: " + balance.recalculate(posting.prepare(invoice)).stock());
        ProductInfoSource cards = new LazyProductInfo(() -> new CountingProductInfo(
            a -> ledger.current().stock().getOrDefault(a, 0)), 32, 5000, System::currentTimeMillis);
        System.out.println(cards.details("A1"));
        System.out.println("Остаток: " + cards.stock("A1"));
        ProxyBenchmark.main(args);
    }
}
