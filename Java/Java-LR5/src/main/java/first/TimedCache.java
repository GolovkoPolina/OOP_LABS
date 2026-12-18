package first;

import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

//небольшой кеш LRU; время в миллисекундах передаётся извне
final class TimedCache<K, V> { //key value
    private record Entry<V>(V value, long loadedAt) {} //запись содержит данные и врем загр их
    private final LinkedHashMap<K, Entry<V>> values = new LinkedHashMap<>(16, .75f, true);
    private final int limit;
    private final long ttl;
    private final LongSupplier time;
    TimedCache(int limit, long ttl, LongSupplier time) {
        if (limit <= 0 || ttl <= 0) throw new IllegalArgumentException("Неверные параметры кеша");
        this.limit = limit; this.ttl = ttl; this.time = Objects.requireNonNull(time);
    }
    V get(K key, Supplier<V> loader) {
        long now = time.getAsLong();
        Entry<V> entry = values.get(key);
        if (entry != null && now >= entry.loadedAt() && now - entry.loadedAt() < ttl) return entry.value();
        values.remove(key);
        V value = Objects.requireNonNull(loader.get());
        values.put(key, new Entry<>(value, time.getAsLong()));
        if (values.size() > limit) values.remove(values.keySet().iterator().next()); //защита от переполнения кеш
        return value;
    }
    void remove(K key) { values.remove(key); }
    void clear() { values.clear(); }
}
