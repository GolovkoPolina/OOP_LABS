package first;
class FreezerRuleTest extends StorageRuleContractTest {
    protected IStorageRule rule() { return new FreezerRule(); }
    protected boolean[] expected() { return new boolean[] {false,false,false,true,false}; }
}
//метод, который возвращает массив ожидаемых результатов expected