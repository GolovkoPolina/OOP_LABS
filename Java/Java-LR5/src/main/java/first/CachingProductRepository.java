package first;

import java.util.Objects;
import java.util.Optional;
import java.util.function.LongSupplier;
//КЕШИРОВАНИЕ запоминает действия чтобы не повторять 
final class CachingProductRepository implements ReadableProductRepository {
    private final ReadableProductRepository inner;
    private final TimedCache<String, Optional<StoredProduct>> cache;
    CachingProductRepository(ReadableProductRepository inner, int size, long ttl, LongSupplier time) {
        this.inner = Objects.requireNonNull(inner); cache = new TimedCache<>(size, ttl, time);
    } //ttl -время жизни записи, сайз макс количество записей, тайм источник текуш времени 
    public void save(Product product, int cell) {
        try { inner.save(product, cell); }
        finally { cache.remove(product.getArticle()); }
    }
    public Optional<StoredProduct> find(String article) { return cache.get(article, () -> inner.find(article)); }
}
