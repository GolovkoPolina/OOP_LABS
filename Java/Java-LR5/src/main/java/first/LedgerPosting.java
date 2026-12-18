package first;

import java.util.List;
import java.util.Objects;
//реестр поступлений товаров
final class LedgerPosting implements StockPosting {
    private final ReceiptLedger ledger;
    LedgerPosting(ReceiptLedger ledger) { 
        this.ledger = Objects.requireNonNull(ledger); }
    public List<IncomingInvoice> prepare(IncomingInvoice invoice) { 
        return ledger.stage(invoice); }
    public void commit(ReceiptLedger.State next) { ledger.commit(next); }
}
