package first;

import java.util.Objects;

final class ProductLeaf implements StockNode {
    private final IProduct product;
    ProductLeaf(IProduct product) { this.product = Objects.requireNonNull(product); }
    //при создании листа передаём ему существующий товар
    public double totalValue() { return product.getPrice() * product.getQuantity(); }
    public boolean contains(StockNode node) { return this == node; }
}
