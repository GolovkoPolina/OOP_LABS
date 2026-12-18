package first;

//измерение эффективности работы программы
public final class ProxyBenchmark {
    public static void main(String[] args) {

        //источник данных без кеширования
        CountingProductInfo direct = new CountingProductInfo(a -> 12);

        //источник данных для заместителя
        CountingProductInfo cached = new CountingProductInfo(a -> 12);

        //время которым управляем вручную
        long[] time = {0};

        // создаем заместитель с кешем на 16 записей и сроком жизни 1000 мс
        ProductInfoSource proxy = new LazyProductInfo(() -> cached, 16, 1000, () -> time[0]);

        //выполняем 1000 запросов с кешированием и без него
        for (int i = 0; i < 1000; i++) {
            direct.details("A1"); direct.stock("A1");
            proxy.details("A1"); proxy.stock("A1");
        }

        //сравниваем количество загрузок карточки товара
        System.out.printf("Details: without cache %d, with cache %d%n", direct.detailCalls(), cached.detailCalls());

        //сравниваем количество запросов остатков
        System.out.printf("Stock: without cache %d, with cache %d%n", direct.stockCalls(), cached.stockCalls());

        //изменяем время чтобы кеш устарел
        time[0] = 1000;

        //повторно запрашиваем остаток товара
        proxy.stock("A1");

        //выводим количество обращений после истечения срока жизни кеша
        System.out.println("Stock calls after TTL: " + cached.stockCalls());
    }
}