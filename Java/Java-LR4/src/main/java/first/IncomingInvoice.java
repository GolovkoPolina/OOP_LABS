package first;

import java.time.LocalDate;
import java.util.List;

final class IncomingInvoice {
    private final String supplier;
    private final List<InvoiceLine> lines;
    private final LocalDate date;
    private final String paymentTerms;
    private final double discount;

    IncomingInvoice(String supplier, List<InvoiceLine> lines, LocalDate date,
                    String paymentTerms, double discount) {
        this.supplier = supplier;
        this.lines = List.copyOf(lines);
        this.date = date;
        this.paymentTerms = paymentTerms;
        this.discount = discount;
    }
    String getSupplier() { return supplier; }
    List<InvoiceLine> getLines() { return lines; }
    LocalDate getDate() { return date; }
    String getPaymentTerms() { return paymentTerms; }
    double getDiscount() { return discount; }
    double total() {
        double sum = 0;
        for (InvoiceLine line : lines) sum += line.price() * line.quantity();
        return sum * (1 - discount / 100);
    }
}
