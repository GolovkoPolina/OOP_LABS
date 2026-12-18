package first;

//неизменяемая позиция накладной
record InvoiceLine(String article, int quantity, double price) {
    InvoiceLine {
        //обычный конструктор требует перечисления параметров и присваивания полей через this
        //здесь джава делает это автоматически а мы только записываем проверки
        if (article == null || article.isBlank()) throw new IllegalArgumentException("Пустой артикул");
        if (quantity <= 0) throw new IllegalArgumentException("Количество должно быть положительным");
        if (!Double.isFinite(price) || price <= 0) throw new IllegalArgumentException("Неверная цена");
    }
}
