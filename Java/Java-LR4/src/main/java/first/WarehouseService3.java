package first;

import java.time.LocalDate;
import java.util.Objects;

final class WarehouseService {
    private final TimeSource time;
    private final RandomSource random;
    private final ProductRepository repository;

    WarehouseService(TimeSource time, RandomSource random, ProductRepository repository) {
        this.time = Objects.requireNonNull(time);
        this.random = Objects.requireNonNull(random);
        this.repository = Objects.requireNonNull(repository);
    }

    // В последний день срока годности товар ещё пригоден.
    boolean isExpired(LocalDate expiryDate) {
        return time.today().isAfter(Objects.requireNonNull(expiryDate));
    }

    int register(Product product, LocalDate expiryDate, IStorageRule rule, int cells) {
        Objects.requireNonNull(product);
        Objects.requireNonNull(rule);
        if (cells <= 0) throw new IllegalArgumentException("Нет ячеек");
        if (isExpired(expiryDate)) throw new IllegalStateException("Товар просрочен");
        if (!rule.canStore(product)) throw new IllegalStateException("Неподходящее место хранения");
        int cell = random.nextInt(cells);
        if (cell < 0 || cell >= cells) throw new IllegalStateException("Неверная ячейка");
        repository.save(product, cell);
        return cell;
    }
}
