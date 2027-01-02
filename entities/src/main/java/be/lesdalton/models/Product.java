package be.lesdalton.models;

import be.lesdalton.dao.Dao;
import be.lesdalton.exception.BackendException;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Product {
    private int id_product;
    private String name;

    public Product() {
    }

    public Product(int id_product) {
        this.id_product = id_product;
    }

    public Product(int id_product, String name) {
        this.id_product = id_product;
        this.name = name;
    }

    public int getId() {
        return id_product;
    }

    public void setId(int id_product) {
        this.id_product = id_product;
    }

    public int getId_product() {
        return id_product;
    }

    public void setId_product(int id_product) {
        this.id_product = id_product;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // DAO methods
    public static List<Product> findAll(Dao<Integer, Product> dao) throws BackendException {
        return dao.findAll();
    }
}