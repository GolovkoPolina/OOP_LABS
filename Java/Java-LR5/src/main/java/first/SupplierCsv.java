package first;

//контракт чужого поставщика: код 0 означает успех
interface SupplierCsv {
    Response download();
    record Response(int code, String csv) {} //csv это текст прайс листа 
}
