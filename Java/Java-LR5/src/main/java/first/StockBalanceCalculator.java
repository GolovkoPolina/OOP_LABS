package first;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class StockBalanceCalculator implements StockBalance {
    public ReceiptLedger.State recalculate(List<IncomingInvoice> invoices) {
        Map<String, Integer> stock = new HashMap<>();
        for (IncomingInvoice invoice : invoices)
            for (InvoiceLine line : invoice.getLines()) stock.merge(line.article(), line.quantity(), Math::addExact);
        return new ReceiptLedger.State(invoices, stock);
    }
    //merge() работает следующим образом: если товара ещё нет в словаре
    // записывает его количество Если товар уже существует — складывает старое и новое количество
   //Math::addExact — ссылка на метод сложения целых чисел
    //который также защищает от числового переполнения
}
