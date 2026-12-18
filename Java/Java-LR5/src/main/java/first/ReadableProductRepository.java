package first;

import java.util.Optional;

interface ReadableProductRepository extends ProductRepository {
    //новый интерфейс наследует требования старого интерфейса
    Optional<StoredProduct> find(String article);
}
//Optional контейнер в котором значение может присутствовать или отсутствовать
