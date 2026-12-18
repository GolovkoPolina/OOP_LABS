package first;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
/////ПЕРВЫЙ ДЕКОРАТОР ЭТО ЖУРНАЛИРОВАНИЕ ИЗМЕНЕНИЙ
final class LoggingProductRepository implements ReadableProductRepository {
    private final ReadableProductRepository inner; //иннер это внутрен репозиторий кот мы оборачиваем
    private final Consumer<String> log; //лог это действие которое будет записывать в журнал
    LoggingProductRepository(ReadableProductRepository inner, Consumer<String> log) {
        this.inner = Objects.requireNonNull(inner); this.log = Objects.requireNonNull(log);
    }
    public void save(Product product, int cell) {
        log.accept("save attempt: " + product.getArticle()); //запис в журнал что хотим сохр товар
        try { inner.save(product, cell); } //попытка сохр через внутр репозиторий
        catch (RuntimeException e) { log.accept("save failed: " + product.getArticle()); throw e; }
        log.accept("save success: " + product.getArticle());
    }
    public Optional<StoredProduct> find(String article) { return inner.find(article); }
}
