package first;

final class TemperatureProduct extends Product {

    private final double temperature;

    public TemperatureProduct(
        String article,
        String name,
        double price,
        int quantity,
        int rest,
        double weight,
        double volume,
        boolean fragile,
        double temperature)
    {
        super(article, name, price, quantity,
              rest, weight, volume, fragile);

        this.temperature = temperature;
    }

    @Override
    public boolean requiresCooling() {
        return true;
    }

    @Override
    public Double getRequiredStorageTemperature() {
        return temperature;
    }

    @Override
    public double calculateCost() {
        return 888;
    }
}