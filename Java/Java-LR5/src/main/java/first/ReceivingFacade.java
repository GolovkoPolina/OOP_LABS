package first;

import java.util.List;
import java.util.Objects;
//Один вызов запускает всю приёмку поставки
final class ReceivingFacade {
    private final InvoiceValidator validator;
    private final StockPosting posting;
    private final StockBalance balance;
    private final BuyerNotifier notifier;
    ReceivingFacade(InvoiceValidator validator, StockPosting posting, StockBalance balance, BuyerNotifier notifier) {
        this.validator = Objects.requireNonNull(validator); this.posting = Objects.requireNonNull(posting);
        this.balance = Objects.requireNonNull(balance); this.notifier = Objects.requireNonNull(notifier);
    }
    void receive(IncomingInvoice invoice) {
        validator.validate(invoice);
        List<IncomingInvoice> invoices = posting.prepare(invoice);
        ReceiptLedger.State next = balance.recalculate(invoices);
        notifier.notifyBuyer(invoice);
        posting.commit(next);
    }
}
