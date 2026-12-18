package first;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

final class InvoiceBuilder {
    //не все файнал тк это строитель он долежн менять в процессе сборки
    private String supplier;
    private final List<InvoiceLine> lines = new ArrayList<>();
    private LocalDate date;
    private String paymentTerms = "Предоплата";
    private double discount = 0;

    InvoiceBuilder supplier(String value) { supplier = value; return this; }
    InvoiceBuilder addLine(InvoiceLine value) { lines.add(value); return this; }
    InvoiceBuilder date(LocalDate value) { date = value; return this; }
    InvoiceBuilder paymentTerms(String value) { paymentTerms = value; return this; }
    InvoiceBuilder discount(double value) { discount = value; return this; }

    IncomingInvoice build() { //метод завершает сборку и возвращает готовую накладную
        if (supplier == null || supplier.isBlank()) throw new IllegalArgumentException("Укажите поставщика");
        if (lines.isEmpty() || lines.contains(null)) throw new IllegalArgumentException("Укажите позиции накладной");
        if (date == null) throw new IllegalArgumentException("Укажите дату");
        if (paymentTerms == null || paymentTerms.isBlank()) throw new IllegalArgumentException("Укажите условия оплаты");
        if (!Double.isFinite(discount) || discount < 0 || discount > 100)
            throw new IllegalArgumentException("Скидка должна быть от 0 до 100 процентов");
        return new IncomingInvoice(supplier, lines, date, paymentTerms, discount);
    }
}
