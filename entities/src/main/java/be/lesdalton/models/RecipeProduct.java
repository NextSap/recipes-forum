package be.lesdalton.models;

public class RecipeProduct {
    private Product product;
    private StockUnit stockUnit;
    private double quantity;

    public RecipeProduct() {
    }

    public Product getProduct() {
        return product;
    }

    public StockUnit getStockUnit() {
        return stockUnit;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public void setStockUnit(StockUnit stockUnit) {
        this.stockUnit = stockUnit;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }
}
