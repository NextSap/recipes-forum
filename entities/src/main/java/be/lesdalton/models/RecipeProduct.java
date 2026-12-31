package be.lesdalton.models;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RecipeProduct {
    private Product product;
    private StockUnit stockUnit;
    private double quantity;
    private int orderNumber;

    public RecipeProduct() {
    }

    public RecipeProduct(Product product, StockUnit stockUnit, double quantity) {
        setProduct(product);
        setStockUnit(stockUnit);
        setQuantity(quantity);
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
        if (product == null) {
            throw new IllegalArgumentException("The product reference cannot be null");
        }
        this.product = product;
    }

    public void setStockUnit(StockUnit stockUnit) {
        if (stockUnit == null) {
            throw new IllegalArgumentException("The stock unit reference cannot be null");
        }
        this.stockUnit = stockUnit;
    }

    public void setQuantity(double quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("The quantity must be positive");
        }
        this.quantity = quantity;
    }

    public int getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(int orderNumber) {
        this.orderNumber = orderNumber;
    }
}
