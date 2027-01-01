package be.lesdalton.models;

import be.lesdalton.dao.Dao;
import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;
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

    public String getName() {
        return name;
    }

    public void setId(int id_product) {
        this.id_product = id_product;
    }

    public void setName(String name) {
        this.name = name;
    }

    // DAO methods
    public static List<Product> findAll(Dao<Integer, Product> dao) throws BackendException {
        return dao.findAll();
    }

    /**
     * Adds the product in the database. If a product with the same name already exists
     * (case-insensitive), no new row is created and this object receives the existing id.
     */
    public boolean save(Dao<Integer, Product> dao) throws BackendException {
        if (name == null || name.isBlank()) {
            throw new BackendException(ErrorCode.INVALID_INPUT, "Le nom de l'ingrédient est obligatoire.");
        }
        name = name.trim();
        if (name.length() > 150) {
            throw new BackendException(ErrorCode.INVALID_INPUT, "Le nom de l'ingrédient ne peut pas dépasser 150 caractères.");
        }
        return dao.save(this);
    }
}
