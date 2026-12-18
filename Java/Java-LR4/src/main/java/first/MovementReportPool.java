package first;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

// Однопоточный пул фиксированной вместимости.
final class MovementReportPool {
    private final ArrayDeque<MovementReport> free = new ArrayDeque<>();
    private final Set<MovementReport> busy = Collections.newSetFromMap(new IdentityHashMap<>());

    MovementReportPool(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Вместимость должна быть положительной");
        for (int i = 0; i < capacity; i++) free.add(new MovementReport());
    }
    MovementReport acquire() {
        MovementReport report = free.pollFirst();
        if (report == null) throw new IllegalStateException("Нет свободных отчётов");
        busy.add(report);
        return report;
    }
    void release(MovementReport report) {
        if (!busy.remove(report)) throw new IllegalArgumentException("Отчёт не был выдан этим пулом");
        report.reset();
        free.addLast(report);
    }
}
