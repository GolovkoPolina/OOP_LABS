package first;
//интерфейс для получения информации о товаре
interface ProductInfoSource {
    ProductDetails details(String article);
    int stock(String article);
}
