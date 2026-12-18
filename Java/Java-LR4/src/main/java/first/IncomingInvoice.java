package first;

import java.time.LocalDate;
import java.util.List;
//НАША ПРИХОДНАЯ НАКЛАДНАЧ
final class IncomingInvoice {
    private final String supplier; //ПОСТАВЩИК
    private final List<InvoiceLine> lines; //СПИСОК ТОВАРНЫХ ПОЗИЦИЙ
    private final LocalDate date; //ДАТА НАКЛАДНОЙ
    private final String paymentTerms; //УСЛ ОПЛАТЫ
    private final double discount; //СКИДОН В ПРОЦЕНТАХ

    IncomingInvoice(String supplier, List<InvoiceLine> lines, LocalDate date,
                    String paymentTerms, double discount) {
        this.supplier = supplier;
        this.lines = List.copyOf(lines); //создаёт неизменяемый список из переданных элементов
        this.date = date;
        this.paymentTerms = paymentTerms;
        this.discount = discount;
    }
    String getSupplier() { return supplier; } //без сеттеров тк накладная неизм
    List<InvoiceLine> getLines() { return lines; }
    LocalDate getDate() { return date; }
    String getPaymentTerms() { return paymentTerms; }
    double getDiscount() { return discount; }
    double total() {
        //мы перебериаем все позации накладной
        //умн цену на колво и склад получ знач а потом рассчет скидки
        double sum = 0;
        for (InvoiceLine line : lines) sum += line.price() * line.quantity();
        return sum * (1 - discount / 100);
    }
}
