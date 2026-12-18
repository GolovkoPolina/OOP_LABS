package first;

//record специальный вид класса в джава предназначенный для хранения данных
record ProductSpec(String article, String name, double price, int quantity,
                   int rest, double weight, double volume, boolean fragile,
                   double categoryValue) {
}
