package be.lesdalton.models;

public class Product {
    private int id_product;
    private String name;

    public Product(int id_product, String name) {
        this.id_product = id_product;
        this.name = name;
    }

    public int getId() {
        return id_product;
    }

    public String getName() {
        return name;
    }
}
