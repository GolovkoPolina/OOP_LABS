package first;

final class ProductCardService {
    private final ProductFactory factory;
    ProductCardService(ProductFactory factory) { this.factory = factory; }

    IProduct createCard(String category, ProductSpec spec) {
        return factory.create(category, spec);
    }
}
