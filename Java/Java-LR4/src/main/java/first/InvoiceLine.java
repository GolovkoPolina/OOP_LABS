package first;

// Неизменяемая позиция накладной.
record InvoiceLine(String article, int quantity, double price) {
    InvoiceLine {
        if (article == null || article.isBlank()) throw new IllegalArgumentException("Пустой артикул");
        if (quantity <= 0) throw new IllegalArgumentException("Количество должно быть положительным");
        if (!Double.isFinite(price) || price <= 0) throw new IllegalArgumentException("Неверная цена");
    }
}
