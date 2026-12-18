package first;

/**
 * Правило размещения: null отклоняется (false); одинаковые условия дают
 * одинаковое решение; проверка не меняет товар; цена и количество не
 * влияют на пригодность места хранения.
 */
interface IStorageRule {
    boolean canStore(Product product);
}
