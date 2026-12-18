package first;

import java.util.Arrays;

// Рабочий буфер отчёта: до 256 строк движения за один отчёт.
final class MovementReport {
    static final int CAPACITY = 256;
    private final int[] changes = new int[CAPACITY];
    private int size;
    private long total;

    void addMovement(int quantity) {
        if (size == changes.length) throw new IllegalStateException("Отчёт заполнен");
        changes[size++] = quantity;
        total += quantity;
    }
    int size() { return size; }
    long total() { return total; }
    int movementAt(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException(index);
        return changes[index];
    }
    void reset() {
        Arrays.fill(changes, 0, size, 0);
        size = 0;
        total = 0;
    }
}
