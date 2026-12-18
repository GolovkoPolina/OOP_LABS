package first;

import java.util.List;

record ProductDetails(String description, List<String> images) {
    //дескрипт описание товара , список названия изображений
    ProductDetails { images = List.copyOf(images); } //делаем неизм
}
