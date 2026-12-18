package first;

interface ProductFactory {
    IProduct create(String category, ProductSpec spec); //спек параметры товара
}
