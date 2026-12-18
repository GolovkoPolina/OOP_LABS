package first;

// Общие параметры товара и дополнительный параметр выбранной категории.
record ProductSpec(String article, String name, double price, int quantity,
                   int rest, double weight, double volume, boolean fragile,
                   double categoryValue) {
}
