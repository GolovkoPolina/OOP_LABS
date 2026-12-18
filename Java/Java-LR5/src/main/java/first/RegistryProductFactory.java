package first;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function; //интерфейс джава который принимает значение одного типа
// и возвращает значение другого типа- у наc продактSpec-Iproduct

final class RegistryProductFactory implements ProductFactory {
    private final Map<String, Function<ProductSpec, IProduct>> registry = new HashMap<>();
   //мы храним инструкции по созданию товаров
    RegistryProductFactory() {
        register("perishable", p -> new PerishableProduct(p.article(), p.name(), p.price(),
                p.quantity(), p.rest(), p.weight(), p.volume(), p.fragile(), expiryDays(p.categoryValue())));
        register("fragile", p -> new FragileProduct(p.article(), p.name(), p.price(),
                p.quantity(), p.rest(), p.weight(), p.volume(), p.fragile(), p.categoryValue()));
        register("bulk", p -> new BulkProduct(p.article(), p.name(), p.price(),
                p.quantity(), p.rest(), p.weight(), p.volume(), p.fragile(), p.categoryValue()));
                register("temperature", p -> new TemperatureProduct(
                p.article(), p.name(), p.price(),
                p.quantity(), p.rest(), p.weight(),
                p.volume(), p.fragile(), p.categoryValue()));
    }

    void register(String category, Function<ProductSpec, IProduct> creator) {
        if (category == null || category.isBlank()) throw new IllegalArgumentException("Пустая категория");
        if (registry.putIfAbsent(category, Objects.requireNonNull(creator)) != null)
       //он добавляет запись в словарь только если такого ключа ещё нет
       //если категория уже зарегистрирована выбрасываем исключение
       //  чтобы случайно не заменить существующую инструкцию
            throw new IllegalArgumentException("Категория уже зарегистрирована: " + category);
    }

    @Override public IProduct create(String category, ProductSpec spec) {
         //ищем в словаре инструкцию для нужной категории
        Function<ProductSpec, IProduct> creator = registry.get(category);
        if (creator == null) throw new IllegalArgumentException("Неизвестная категория: " + category);
        // apply выполнить сохранённую инструкцию передав ей характеристики товара
        return creator.apply(Objects.requireNonNull(spec));
    }

    private static int expiryDays(double days) {
        if (!Double.isFinite(days) || days < 1 || days > Integer.MAX_VALUE || days != Math.floor(days))
            throw new IllegalArgumentException("Срок годности должен быть целым положительным числом");
        return (int) days;
    }

}
