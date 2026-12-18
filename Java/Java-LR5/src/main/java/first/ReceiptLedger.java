package first;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

//состояние учебного склада: накладные и рассчитанные остатки
final class ReceiptLedger {
    record State(List<IncomingInvoice> invoices, Map<String, Integer> stock) {
        State { invoices = List.copyOf(invoices); stock = Map.copyOf(stock); }
    } //стейт состояние
      //invoices список принятых накладных
      //сток словарь остатков арт и колво товаров
    private State state = new State(List.of(), Map.of());
    State current() { return state; }
    List<IncomingInvoice> stage(IncomingInvoice invoice) {
        //Здесь мы создаём копию списка существующих накладных
        //  и добавляем новую накладную в эту копию
        List<IncomingInvoice> next = new ArrayList<>(state.invoices());
        next.add(invoice);
        return next;
    }
    void commit(State next) { state = next; } //кончательно заменяем старое состояние новым
}
