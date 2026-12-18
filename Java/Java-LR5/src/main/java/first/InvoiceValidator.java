package first;
//проверка накладной 
import java.util.Objects;

final class InvoiceValidator {
    void validate(IncomingInvoice invoice) {
        Objects.requireNonNull(invoice, "Нет накладной");
        if (invoice.getSupplier() == null || invoice.getSupplier().isBlank() || invoice.getDate() == null || invoice.getLines().isEmpty())
            throw new IllegalArgumentException("Накладная не заполнена");
        if (!Double.isFinite(invoice.getDiscount()) || invoice.getDiscount() < 0 || invoice.getDiscount() > 100)
            throw new IllegalArgumentException("Неверная скидка");
    }
}
