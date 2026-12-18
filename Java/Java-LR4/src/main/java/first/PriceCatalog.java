package first;

import java.util.HashMap;
import java.util.Map;

// Обычный объект: словарь принадлежит экземпляру, глобального доступа нет.
final class PriceCatalog implements PriceLookup {
    private final Map<String, Double> prices = new HashMap<>();

    void put(String article, double price) {
        if (article == null || article.isBlank()) throw new IllegalArgumentException("Пустой артикул");
        if (!Double.isFinite(price) || price <= 0) throw new IllegalArgumentException("Неверная цена");
        prices.put(article, price);
    }

    @Override public double priceOf(String article) {
        Double price = prices.get(article);
        if (price == null) throw new IllegalArgumentException("Нет цены для артикула " + article);
        return price;
    }
}
