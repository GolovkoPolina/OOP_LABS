package first;

import java.util.Objects;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

final class LazyProductInfo implements ProductInfoSource {
    private final Supplier<ProductInfoSource> loader; //loader — инструкция как создать настоящий источник
    private ProductInfoSource source; //source — сам источник который первоначально равен null
    private final TimedCache<String, ProductDetails> details;
    private final TimedCache<String, Integer> stocks;
    LazyProductInfo(Supplier<ProductInfoSource> loader, int limit, long ttl, LongSupplier clock) {
        this.loader = Objects.requireNonNull(loader);
        details = new TimedCache<>(limit, ttl, clock); //создаем 2 пустых кеша
        stocks = new TimedCache<>(limit, ttl, clock);
    }
    private ProductInfoSource source() {
        if (source == null) source = Objects.requireNonNull(loader.get());
        return source; //если источник ещё не существует создаём его
        //если уже существует возвращаем ранее созданный объект
    }
    public ProductDetails details(String article) { 
        return details.get(article, () -> source().details(article)); }
    public int stock(String article) { 
        return stocks.get(article, () -> source().stock(article)); }
    void invalidate(String article) { stocks.remove(article); details.remove(article); }
    //invalidate() — удалить информацию об одном товаре из обоих кешей
    void clear() { details.clear(); stocks.clear(); }
}
