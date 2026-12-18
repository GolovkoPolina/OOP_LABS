package first;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

//однопоточный пул фиксированной вместимости
final class MovementReportPool {
    private final ArrayDeque<MovementReport> free = new ArrayDeque<>();
    //фрии это свободные отчеты которые можно взять
    private final Set<MovementReport> busy = Collections.newSetFromMap(new IdentityHashMap<>());
   //бази это занятые отчеты которые уже выдали
   //и двустороння очередь
   //Set - множество в котором нет повторяющихся элементов
   //IdentityHashMap здесь позволяет различать отчёты именно по их идентичности в памяти
    MovementReportPool(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Вместимость должна быть положительной");
        for (int i = 0; i < capacity; i++) free.add(new MovementReport());
    }
    MovementReport acquire() { //это получение обьекта
        MovementReport report = free.pollFirst(); //забираем первый обьект из очереди свободных отчетов 
        if (report == null) throw new IllegalStateException("Нет свободных отчётов");
        busy.add(report); //отм отчет как занятый
        return report; //отдаем отчет 
    }
    void release(MovementReport report) { //а это возвращение обьекта
        if (!busy.remove(report)) throw new IllegalArgumentException("Отчёт не был выдан этим пулом");
        report.reset(); //очищ все данные отчета
        //удаляет отчёт из множества занятых объектов
        //и возвращает true, если удаление удалось
        free.addLast(report);
        //возвращаем очищенный объект в конец очереди свободных отчётов
    }
}
