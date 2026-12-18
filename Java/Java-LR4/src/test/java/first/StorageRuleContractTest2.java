package first;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

abstract class StorageRuleContractTest {
    protected abstract IStorageRule rule();
    protected abstract boolean[] expected();
    private Product[] products() {
        return new Product[] {
            ProductTest.product(),
            new FragileProduct("F", "Ваза", 100, 1, 0, 1, 0.1, true, 30),
            new PerishableProduct("P", "Молочко", 100, 1, 0, 1, 0.1, false, 2),
            new FreezeProduct("Z", "Лед", 100, 1, 0, 1, 0.1, false),
            new ConfigurableProduct("C", "Хрупкий охлаждаемый", 100, 1, 0, 1, 0.1, true, new ExpiryFeature(2))
        };
    }
    @Test void пустая_ссылка_отклоняется() {
        assertFalse(rule().canStore(null));
    }
    @Test void повторная_проверка_дает_тот_же_ответ() {
        IStorageRule r = rule();
        for (Product p : products()) {
            boolean first = r.canStore(p);
            assertEquals(first, r.canStore(p), p.getArticle());
        }
    }
    @Test void проверка_не_меняет_товар() {
        IStorageRule r = rule();
        for (Product p : products()) {
            String before = p.toString(); r.canStore(p);
            assertEquals(before, p.toString(), p.getArticle());
        }
    }
    @Test void цена_и_количество_не_влияют_на_размещение() {
        IStorageRule r = rule();
        for (Product p : products()) {
            boolean before = r.canStore(p);
            p.changePrice(100000); p.dose(10000);
            assertEquals(before, r.canStore(p), p.getArticle());
            p.ship(p.getQuantity());
            assertEquals(before, r.canStore(p), p.getArticle());
        }
    }
    @Test void пригодность_соответствует_типу_хранения() {
        Product[] items = products(); IStorageRule r = rule(); boolean[] answers = expected();
        for (int i = 0; i < items.length; i++)
            assertEquals(answers[i], r.canStore(items[i]), items[i].getArticle());
    }
}
