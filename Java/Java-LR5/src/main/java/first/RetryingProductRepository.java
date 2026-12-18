package first;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
//повтор операции при временном сбое базы данных
final class RetryingProductRepository implements ReadableProductRepository {
    private final ReadableProductRepository inner;
    private final int attempts; //максимальное количество попыток выполнения операции
    RetryingProductRepository(ReadableProductRepository inner, int attempts) {
        this.inner = Objects.requireNonNull(inner);
        if (attempts < 1) throw new IllegalArgumentException("Нужно хотя бы одно обращение");
        this.attempts = attempts;
    }
    private <T> T retry(Supplier<T> operation) { //обьяв универсал тип данных Т (ретри - повторить)
        for (int i = 1; ; i++) {
            try { return operation.get(); }
            catch (TemporaryStorageException e) { if (i == attempts) throw e; }
        }
    }
    // save по артикулу идемпотентен: заменяет снимок, а не прибавляет количество.
    public void save(Product product, int cell) {
        retry(() -> { inner.save(product, cell); return null; });
    }
    public Optional<StoredProduct> find(String article) { return retry(() -> inner.find(article)); }
} //передаём в retry() инструкцию найти товар
