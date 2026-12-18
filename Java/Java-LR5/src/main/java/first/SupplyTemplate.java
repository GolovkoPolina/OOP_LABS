package first;

import java.util.ArrayList;
import java.util.List;

final class SupplyTemplate {
    private final String supplier;
    private final List<InvoiceLine> lines; //писок товарных позиций

    SupplyTemplate(String supplier, List<InvoiceLine> lines) {
        if (supplier == null || supplier.isBlank() || lines == null || lines.isEmpty())
            throw new IllegalArgumentException("Нужны поставщик и позиции");
        this.supplier = supplier;
        this.lines = new ArrayList<>(List.copyOf(lines));
        //сщздаём отдельный изменяемый список, независимый от переданного списка
    }
    SupplyTemplate copy() { 
        return new SupplyTemplate(supplier, lines); }
    //создаём новый объект передавая ему данные существующего объекта. 
    // конструктор самостоятельно создаёт отдельный список
    String getSupplier() { 
        return supplier; }
    List<InvoiceLine> getLines() { 
        return List.copyOf(lines); }
    void addLine(InvoiceLine line) { 
        lines.add(java.util.Objects.requireNonNull(line)); }
    void changeQuantity(int index, int quantity) {
        InvoiceLine old = lines.get(index); //получаем старую позицию
        lines.set(index, new InvoiceLine(old.article(), quantity, old.price()));
        //создаём новую позицию с прежним артикулом и ценой но новым количеством
        //зам старую на новую
    }
}
