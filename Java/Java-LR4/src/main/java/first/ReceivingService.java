package first;

import java.time.LocalDate;
import java.util.Objects;

final class ReceivingService {
    private final PriceLookup catalog;
    private final WarehouseService warehouse;

    ReceivingService(PriceLookup catalog, WarehouseService warehouse) {
        this.catalog = Objects.requireNonNull(catalog);
        this.warehouse = Objects.requireNonNull(warehouse);
    }

    int receive(Product product, LocalDate expiry, IStorageRule rule, int cells) {
        if (Double.compare(catalog.priceOf(product.getArticle()), product.getPrice()) != 0)
            throw new IllegalArgumentException("Цена товара не совпадает с каталогом");
        return warehouse.register(product, expiry, rule, cells);
    }
}
