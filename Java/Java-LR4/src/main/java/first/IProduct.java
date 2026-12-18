package first;

interface IProduct {
    String getArticle();
    String getName();
    double getPrice();
    int getQuantity();
    double calculateStorageCost();
    boolean requiresCooling();
    Double getRequiredStorageTemperature();
}
