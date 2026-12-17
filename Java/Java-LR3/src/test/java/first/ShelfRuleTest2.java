package first;
class ShelfRuleTest extends StorageRuleContractTest {
    protected IStorageRule rule() { return new ShelfRule(); }
    protected boolean[] expected() { return new boolean[] {true,false,false,false,false}; }
}
