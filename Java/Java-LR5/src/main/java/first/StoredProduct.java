package first;

//снимок для чтения- кеш не выдаёт изменяемый Product наружу
record StoredProduct(String article, String name, double price, int quantity, int cell) {
    static StoredProduct from(Product product, int cell) {
        return new StoredProduct(product.getArticle(), product.getName(), product.getPrice(), product.getQuantity(), cell);
    }
}
//метод from() получает обычный объект Product и создаёт из него StoredProduct
