package first;
class RefrigeratorRuleTest extends StorageRuleContractTest {
    protected IStorageRule rule() { return new RefrigeratorRule(); }
    protected boolean[] expected() { return new boolean[] {false,false,true,false,true}; }
}
