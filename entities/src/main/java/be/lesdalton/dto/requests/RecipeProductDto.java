package be.lesdalton.dto.requests;

public class RecipeProductDto {
    private int productId;
    private double quantity;
    private int stockUnitId;

    public RecipeProductDto() {
    }

    public RecipeProductDto(int productId, double quantity, int stockUnitId) {
        setProductId(productId);
        setQuantity(quantity);
        setStockUnitId(stockUnitId);
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public int getStockUnitId() {
        return stockUnitId;
    }

    public void setStockUnitId(int stockUnitId) {
        this.stockUnitId = stockUnitId;
    }
}
