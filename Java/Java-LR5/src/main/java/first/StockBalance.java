package first;

import java.util.List;
//пересчет остатков товаров 
interface StockBalance {
    ReceiptLedger.State recalculate(List<IncomingInvoice> invoices);
}
