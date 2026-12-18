package first;

import java.util.ArrayList;
import java.util.List;

final class SupplyTemplate {
    private final String supplier;
    private final List<InvoiceLine> lines;

    SupplyTemplate(String supplier, List<InvoiceLine> lines) {
        if (supplier == null || supplier.isBlank() || lines == null || lines.isEmpty())
            throw new IllegalArgumentException("Нужны поставщик и позиции");
        this.supplier = supplier;
        this.lines = new ArrayList<>(List.copyOf(lines));
    }
    SupplyTemplate copy() { return new SupplyTemplate(supplier, lines); }
    String getSupplier() { return supplier; }
    List<InvoiceLine> getLines() { return List.copyOf(lines); }
    void addLine(InvoiceLine line) { lines.add(java.util.Objects.requireNonNull(line)); }
    void changeQuantity(int index, int quantity) {
        InvoiceLine old = lines.get(index);
        lines.set(index, new InvoiceLine(old.article(), quantity, old.price()));
    }
}
