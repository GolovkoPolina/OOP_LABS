package first;

interface StockNode {
    double totalValue(); //расчитать общ стоимость
    //проверка циклов через тот же интерфейс без instanceof
    boolean contains(StockNode node); //проверить содержится ли указанный узел в дереве
}
