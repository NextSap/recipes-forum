package be.lesdalton.api.dao;

import be.lesdalton.api.config.Database;
import be.lesdalton.dao.Dao;
import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;
import be.lesdalton.models.Product;
import jakarta.enterprise.context.ApplicationScoped;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class ProductDao implements Dao<Integer, Product> {
    @Override
    public List<Product> findAll() throws BackendException {
        String sql = "{ call pkg_catalog.get_all_products(?) }";
        List<Product> products = new ArrayList<>();

        try (Connection conn = Database.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.registerOutParameter(1, Types.REF_CURSOR);
            cs.execute();

            try (ResultSet rs = cs.getObject(1, ResultSet.class)) {
                if (rs != null) {
                    while (rs.next()) {
                        Product product = new Product();
                        product.setId(rs.getInt("id_product"));
                        product.setName(rs.getString("name"));
                        products.add(product);
                    }
                }
            }
            return products;
        } catch (SQLException e) {
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Erreur lors de la récupération des ingrédients.", e);
        }
    }
}