package first;

import java.util.Arrays;

//рабочий буфер отчёта до 256 строк движения за один отчёт
final class MovementReport {
    static final int CAPACITY = 256;
    private final int[] changes = new int[CAPACITY]; //массив изм кол-ва товаров
    private int size; //количество сделанных записей
    private long total; //суммарное изм количества

    void addMovement(int quantity) { //есть ли свобод место в массиве  записываем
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
        Arrays.fill(changes, 0, size, 0); //заполняет использованную часть массива нулями
        size = 0;
        total = 0;
    }
    //зачем нужна очистка? Чтобы следующий пользователь объекта
    //  не получил данные предыдущего отчёта
   //При этом сам объект и его массив не уничтожаются
   //мы просто очищаем содержимое, чтобы использовать их повторно
}
