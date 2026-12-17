package first;
class SafeRuleTest extends StorageRuleContractTest {
    protected IStorageRule rule() { return new SafeRule(); }
    protected boolean[] expected() { return new boolean[] {false,true,false,false,false}; }
}
