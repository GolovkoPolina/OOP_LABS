package first;

import java.util.List;

//подготовка оприходования без изменения текущего состояния
interface StockPosting {
    List<IncomingInvoice> prepare(IncomingInvoice invoice); //подгтовоить принятие новой накладной
    void commit(ReceiptLedger.State next);
}
