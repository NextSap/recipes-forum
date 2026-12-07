package be.lesdalton.models;

public class RecipeProduct {
    private Product product;
    private StockUnit stockUnit;
    private int quantity;

    public RecipeProduct(Product product, StockUnit stockUnit, int quantity) {
        this.product = product;
        this.stockUnit = stockUnit;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public StockUnit getStockUnit() {
        return stockUnit;
    }

    public int getQuantity() {
        return quantity;
    }
}
