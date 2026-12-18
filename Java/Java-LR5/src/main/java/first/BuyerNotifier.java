package first;

//учебный синхронный канал: при отказе сообщение не принимается
interface BuyerNotifier {
    void notifyBuyer(IncomingInvoice invoice);
}
