package first;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

final class MemoryProductRepository implements ReadableProductRepository {
    private final Map<String, StoredProduct> products = new HashMap<>();
    //ключ значение = артикул -снимок товара
    public void save(Product product, int cell) {
        products.put(product.getArticle(), StoredProduct.from(product, cell));
    }
    public Optional<StoredProduct> find(String article) {
        return Optional.ofNullable(products.get(article));
    }   //если товар найден помещаем его в Optional если вернулся null создаём пустой Optional
}
