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

    @Override
    public boolean save(Product product) throws BackendException {
        String sql = "{ call pkg_catalog.add_product(?, ?) }";

        try (Connection conn = Database.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setString(1, product.getName());
            cs.registerOutParameter(2, Types.INTEGER);
            cs.execute();

            product.setId(cs.getInt(2));
            return product.getId() > 0;
        } catch (SQLException e) {
            // ORA-20100 / ORA-20101: invalid name raised by pkg_catalog.add_product
            if (e.getErrorCode() == 20100 || e.getErrorCode() == 20101) {
                throw new BackendException(ErrorCode.INVALID_INPUT, "Nom d'ingrédient invalide.", e);
            }
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Erreur lors de l'ajout de l'ingrédient.", e);
        }
    }
}
