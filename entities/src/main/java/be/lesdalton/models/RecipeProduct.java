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

    public int getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(int orderNumber) {
        this.orderNumber = orderNumber;
    }
}
