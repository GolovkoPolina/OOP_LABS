package first;

import java.util.List;
import java.util.Objects;
import java.util.function.ToIntFunction;

//данные карточки и реальные остатки из переданной функции
final class CountingProductInfo implements ProductInfoSource {
    private final ToIntFunction<String> balance;//фуекция получения остатка товара
    private int detailCalls; //счетик загрузо карточки
    private int stockCalls; //счетчик загрузок остатка
    CountingProductInfo(ToIntFunction<String> balance) { this.balance = Objects.requireNonNull(balance); }
    //ToIntFunction — интерфейс джава который принимает значение 
    // и возвращает целое число int
    //в нашем случае принимает артикул и возвращает количество товара
    public ProductDetails details(String article) {
        detailCalls++;
        return new ProductDetails("Карточка " + article, List.of(article + ".jpg"));
    } //ри каждом вызове увеличиваем счётчик обращений и возвращаем карточку
    public int stock(String article) { stockCalls++; return balance.applyAsInt(article); }
    int detailCalls() { return detailCalls; }
    int stockCalls() { return stockCalls; }
}
