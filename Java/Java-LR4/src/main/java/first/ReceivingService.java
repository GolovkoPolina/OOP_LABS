package first;

import java.time.LocalDate;
import java.util.Objects; 


//ReceivingService не знает какой конкретно каталог ему передадут
// это может быть настоящий каталог или подставной каталог для тестирования
//именно так мы избавились от зависимости от одиночки.

final class ReceivingService {
    private final PriceLookup catalog;
    private final WarehouseService warehouse;
     //при создании сервиса передаём ему готовый каталог и готовый сервис склада
    ReceivingService(PriceLookup catalog, WarehouseService warehouse) {
        this.catalog = Objects.requireNonNull(catalog);
        this.warehouse = Objects.requireNonNull(warehouse);
    }

    int receive(Product product, LocalDate expiry, IStorageRule rule, int cells) { //метод возвра номер ячейки 
        if (Double.compare(catalog.priceOf(product.getArticle()), product.getPrice()) != 0)
            throw new IllegalArgumentException("Цена товара не совпадает с каталогом");
        return warehouse.register(product, expiry, rule, cells);
    }
}
