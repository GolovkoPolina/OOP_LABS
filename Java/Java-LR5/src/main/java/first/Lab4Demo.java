package first;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class Lab4Demo {
    public static void main(String[] args) {
        PriceCatalog catalog = new PriceCatalog();
        catalog.put("A1", 100);
        ProductFactory factory = new RegistryProductFactory();
        ProductCardService cards = new ProductCardService(factory);
        IProduct card = cards.createCard("bulk", new ProductSpec("A1", "Чай", 100, 5, 1, 2, 0.1, false, 100));
        System.out.println("Карточка: " + card.getName() + ", хранение: " + card.calculateStorageCost());
        //точка сборки- реальные зависимости создаются здесь
        Product product = new BulkProduct("A1", "Чай", 100, 5, 1, 2, 0.1, false, 100);
        Warehouse storage = new Warehouse(5);
        IStorageRule shelf = new ShelfRule();
        ProductRepository repo = (p, cell) -> storage.doseProduct(p, shelf);
        WarehouseService warehouse = new WarehouseService(LocalDate::now, //если в 3лабе мы фикс дату , 
                                                                          //то тут все реальное и даат текущая и рандом
                bound -> ThreadLocalRandom.current().nextInt(bound), repo); //от 0 до -1 , если баунд 5 то 01234
        ReceivingService receiving = new ReceivingService(catalog, warehouse);
        System.out.println("Ячейка: " + receiving.receive(product, LocalDate.now().plusDays(1), shelf, 5));
        InvoiceLine line = new InvoiceLine("A1", 5, 100);
        IncomingInvoice invoice = new InvoiceBuilder()
                .supplier("Чайная компания")
                .date(LocalDate.now())
                .addLine(line)
                .discount(10)
                .build();
        System.out.println("Накладная: " + invoice.total()); //и получим предоплату 
        SupplyTemplate original = new SupplyTemplate(invoice.getSupplier(), List.of(line));
        SupplyTemplate copy = original.copy(); copy.changeQuantity(0, 10);
        System.out.println("Шаблон: " + original.getLines().get(0).quantity() + "; копия: " + copy.getLines().get(0).quantity());
        copy.addLine(new InvoiceLine("A2", 1, 200));
        System.out.println("Позиций в шаблоне: " + original.getLines().size() + "; в копии: " + copy.getLines().size());
        //без подтверждённой выгоды не используем пул в обычном сценарии
        MovementReport report = new MovementReport(); report.addMovement(5); report.addMovement(-2);
        System.out.println("Движение: " + report.total());
    }
}
