package first;

import java.util.List;
//интерфейс источника цен
interface PriceSource {
    List<PriceEntry> load();//список товаров с преобр ценами и лоад это метод загрузки прайс листа
}
