package first;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

final class StockCategory implements StockNode {
    private final String name;
    private final List<StockNode> children = new ArrayList<>();
    //children — список дочерних элементов категории
    StockCategory(String name) { this.name = Objects.requireNonNull(name); }
    String getName() { return name; }
    void add(StockNode child) {
        Objects.requireNonNull(child);
        if (child.contains(this)) throw new IllegalArgumentException("Цикл в дереве склада");
        if (children.contains(child)) throw new IllegalArgumentException("Узел уже добавлен");
        children.add(child);
    }
    void remove(StockNode child) { children.remove(child); }
    public double totalValue() {
        double sum = 0;
        for (StockNode child : children) sum += child.totalValue();
        return sum;
    }
    public boolean contains(StockNode node) {
        if (this == node) return true;
        for (StockNode child : children) if (child.contains(node)) return true;
        return false;
    }
}
