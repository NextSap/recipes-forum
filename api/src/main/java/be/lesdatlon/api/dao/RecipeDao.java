package be.lesdatlon.api.dao;

import be.lesdalton.dao.Dao;
import be.lesdalton.models.Recipe;
import be.lesdalton.models.RecipeProduct;
import be.lesdalton.models.Step;
import be.lesdalton.models.Tag;
import be.lesdatlon.api.config.Database;
import jakarta.enterprise.context.ApplicationScoped;
import oracle.jdbc.OracleConnection;

import java.sql.*;
import java.util.List;

@ApplicationScoped
public class RecipeDao implements Dao<Integer, Recipe> {
    @Override
    public boolean save(Recipe recipe) {
        String sql = "{call PKG_RECIPES.ADD_RECIPE(?,?,?,?,?,?,?,?,?,?)}";

        Array stepsArray = null;
        Array recipeProductsArray = null;
        Array tagsArray = null;

        try (Connection connection = Database.getInstance().getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {
            OracleConnection oracleConnection = connection.unwrap(OracleConnection.class);

            // Steps tab
            List<Step> steps = recipe.getSteps();
            Struct[] stepsTab = new Struct[steps.size()];
            for (int i = 0; i < steps.size(); i++) {
                Step s = steps.get(i);
                stepsTab[i] = oracleConnection.createStruct("T_STEP_OBJ", new Object[]{
                        s.getOrderNumber(),
                        s.getInstruction()
                });
            }
            stepsArray = oracleConnection.createOracleArray("T_STEP_TAB", stepsTab);

            // Recipe products tab
            List<RecipeProduct> products = recipe.getRecipeProducts();
            Struct[] recipeProductsTab = new Struct[products.size()];
            for (int i = 0; i < products.size(); i++) {
                RecipeProduct rp = products.get(i);
                recipeProductsTab[i] = oracleConnection.createStruct("T_RECIPE_PRODUCT_OBJ", new Object[]{
                        rp.getProduct().getId(),
                        rp.getQuantity(),
                        rp.getStockUnit().getId()
                });
            }
            recipeProductsArray = oracleConnection.createOracleArray("T_RECIPE_PRODUCT_TAB", recipeProductsTab);

            // Get a list of the tag ids
            Integer[] tagIds = recipe.getTags().stream()
                    .map(Tag::getId)
                    .toArray(Integer[]::new);
            tagsArray = oracleConnection.createOracleArray("T_ID_TAB", tagIds);

            statement.setString(1, recipe.getName());
            statement.setString(2, recipe.getDescription());

            if (recipe.getPublicationDate() != null) {
                statement.setDate(3, new java.sql.Date(recipe.getPublicationDate().getTime()));
            } else {
                statement.setNull(3, Types.DATE);
            }

            statement.setBlob(4, recipe.getPhoto());
            statement.setInt(5, recipe.getStatus().getId());
            statement.setString(6, recipe.getUser().getEmail());
            statement.setArray(7, stepsArray);
            statement.setArray(8, recipeProductsArray);
            statement.setArray(9, tagsArray);
            statement.registerOutParameter(10, Types.INTEGER);

            statement.execute();
            int generatedId = statement.getInt(10);
            // recipe.setId(generatedId);

            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            freeQuietly(stepsArray);
            freeQuietly(recipeProductsArray);
            freeQuietly(tagsArray);
        }
    }

    private void freeQuietly(Array array) {
        if (array != null) {
            try {
                array.free();
            } catch (SQLException ignored) {
            }
        }
    }
}
