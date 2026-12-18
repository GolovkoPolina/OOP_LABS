package first;

import java.util.Arrays;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.function.Consumer;

//задача — измерить насколько выгодно
//использовать пул вместо постоянного создания новых объектов


public final class PoolBenchmark {
    private static final int REPORTS = 1000; //колво отчетов за одно измерение
    private static final int ROUNDS = 9; //колво повторных изм
    private static volatile long checksum; //контр сум результатов
    //volatile здесь помогает гарантировать что запись результата
    //не будет просто устранена оптимизатором джава

    private static long measure(Supplier<MovementReport> acquire, Consumer<MovementReport> release) {
        //measure метод изм времени
        //Supplier — предоставляет объект ничего не принимая
        // Consumer — принимает объект ничего не возвращая
        long start = System.nanoTime(); //позволяет измерять прошедшее время с высокой точностью
        long sum = 0;
        for (int i = 0; i < REPORTS; i++) {
            MovementReport report = acquire.get();
            try {
                for (int j = 0; j < 32; j++) report.addMovement((i + j) % 17 - 8);
                sum += report.total() + report.movementAt(i % 32) + report.size();
            } finally { release.accept(report); } //типо будет отчет даже при ошибке
        }
        long elapsed = System.nanoTime() - start;
        checksum = sum;
        return elapsed;
    }
    private static long median(long[] values) {
        long[] sorted = values.clone(); Arrays.sort(sorted); return sorted[sorted.length / 2];
    }
    private static long mad(long[] values, long med) {
        return median(Arrays.stream(values).map(v -> Math.abs(v - med)).toArray());
    }
    public static void main(String[] args) {
        MovementReportPool pool = new MovementReportPool(1);
        Supplier<MovementReport> fresh = MovementReport::new;
        Consumer<MovementReport> discard = report -> {};
        for (int i = 0; i < 10; i++) {
            measure(fresh, discard); measure(pool::acquire, pool::release);
        }
        long[] without = new long[ROUNDS]; long[] with = new long[ROUNDS];
        for (int i = 0; i < ROUNDS; i++) {
            long a, b;
            if (i % 2 == 0) {
                without[i] = measure(fresh, discard); a = checksum;
                with[i] = measure(pool::acquire, pool::release); b = checksum;
            } else {
                with[i] = measure(pool::acquire, pool::release); b = checksum;
                without[i] = measure(fresh, discard); a = checksum;
            }
            if (a != b) throw new IllegalStateException("Результаты отличаются");
            System.out.printf(Locale.ROOT, "Round %d: without %.3f ms; with %.3f ms%n", i+1, without[i]/1e6, with[i]/1e6);
        }

        //мы считаем пул оправданным если выигрыш во времени
        //  одновременно превышает разброс измерений и составляет более 5%

        long a = median(without), b = median(with);
        long noise = mad(without,a) + mad(with,b);
        boolean faster = a-b > noise && a-b > a*0.05;
        System.out.printf(Locale.ROOT, "| Without pool | %.3f ms |%n| With pool | %.3f ms |%n| Difference | %.3f ms (%.1f%%) |%n", a/1e6,b/1e6,(a-b)/1e6,100.0*(a-b)/a);
        System.out.printf(Locale.ROOT, "MAD sum: %.3f ms; checksum: %d%n", noise/1e6,checksum);
        System.out.println(faster ? "Conclusion: pool justified for this workload." : "Conclusion: no reliable gain; use fresh reports by default.");
    }
}
