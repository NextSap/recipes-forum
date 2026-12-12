package be.lesdalton.api.dao;

import be.lesdalton.dao.Dao;
import be.lesdalton.dto.RecipeCardDto;
import be.lesdalton.dto.RecipePageDto;
import be.lesdalton.models.Recipe;
import be.lesdalton.models.RecipeProduct;
import be.lesdalton.models.Step;
import be.lesdalton.models.Tag;
import be.lesdalton.api.config.Database;
import jakarta.enterprise.context.ApplicationScoped;
import oracle.jdbc.OracleConnection;

import java.io.ByteArrayInputStream;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import oracle.jdbc.OracleTypes;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;


@ApplicationScoped
public class RecipeDao implements Dao<Integer, Recipe> {
    @Override
    public boolean save(Recipe recipe) {
        String sql = "{call PKG_RECIPES.ADD_RECIPE(?,?,?,?,?,?,?,?,?)}";

        Array stepsArray = null;
        Array recipeProductsArray = null;
        Array tagsArray = null;

        try (Connection connection = Database.getInstance().getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {
            OracleConnection oracleConnection = connection.unwrap(OracleConnection.class);

            // Steps tab
            List<Step> steps = recipe.getSteps() != null ? recipe.getSteps() : List.of();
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
            List<RecipeProduct> products = recipe.getRecipeProducts() != null ? recipe.getRecipeProducts() : List.of();
            Struct[] recipeProductsTab = new Struct[products.size()];
            for (int i = 0; i < products.size(); i++) {
                RecipeProduct rp = products.get(i);
                Integer productId = rp.getProduct() != null ? rp.getProduct().getId() : null;
                Integer stockUnitId = rp.getStockUnit() != null ? rp.getStockUnit().getId() : null;

                recipeProductsTab[i] = oracleConnection.createStruct("T_RECIPE_PRODUCT_OBJ", new Object[]{
                        productId,
                        rp.getQuantity(),
                        stockUnitId
                });
            }
            recipeProductsArray = oracleConnection.createOracleArray("T_RECIPE_PRODUCT_TAB", recipeProductsTab);

            // Get a list of the tag ids
            List<Tag> tags = recipe.getTags() != null ? recipe.getTags() : List.of();
            Integer[] tagIds = tags.stream()
                    .filter(Objects::nonNull)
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

            if (recipe.getPhoto() != null) {
                statement.setBinaryStream(4, new ByteArrayInputStream(recipe.getPhoto()), recipe.getPhoto().length);
            } else {
                statement.setNull(4, Types.BLOB);
            }

            statement.setString(5, recipe.getUser().getEmail());
            statement.setArray(6, stepsArray);
            statement.setArray(7, recipeProductsArray);
            statement.setArray(8, tagsArray);
            statement.registerOutParameter(9, Types.INTEGER);

            statement.execute();
            int generatedId = statement.getInt(9);
            recipe.setId(generatedId);

            return true;
        } catch (SQLException e) {
            System.err.println(
                    "RecipeDao.save - Erreur SQL [code=" + e.getErrorCode()
                            + ", state=" + e.getSQLState()
                            + "] pour la recette '" + recipe.getName() + "' : " + e.getMessage()
            );
            throw new IllegalStateException("Échec de l'enregistrement de la recette en base de données", e);
        } finally {
            freeQuietly(stepsArray, "stepsArray");
            freeQuietly(recipeProductsArray, "recipeProductsArray");
            freeQuietly(tagsArray, "tagsArray");
        }
    }

    public RecipePageDto findPublished(int page, int size) {
        String sql = "{call PKG_RECIPES.GET_PUBLISHED_RECIPES(?,?,?,?)}";

        try (Connection conn = Database.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, page);
            cs.setInt(2, size);

            cs.registerOutParameter(3, OracleTypes.CURSOR);
            cs.registerOutParameter(4, Types.INTEGER);

            cs.execute();

            List<RecipeCardDto> recipes = new ArrayList<>();
            try (ResultSet rs = (ResultSet) cs.getObject(3)) {
                while (rs.next()) {
                    java.sql.Date sqlDate = rs.getDate("PUBLICATION_DATE");
                    LocalDate publicationDate = (sqlDate != null) ? sqlDate.toLocalDate() : null;

                    String rawTags = rs.getString("TAGS");
                    List<String> tags = (rawTags == null)
                            ? new ArrayList<>()
                            : new ArrayList<>(List.of(rawTags.split(",")));

                    recipes.add(new RecipeCardDto(
                            rs.getInt("ID_RECIPE"),
                            rs.getString("AUTHOR"),
                            rs.getString("NAME"),
                            rs.getInt("VIEWS_COUNT"),
                            publicationDate,
                            tags));
                }
            }

            int total = cs.getInt(4);
            int totalPages = Math.max(1, (int) Math.ceil((double) total / size));
            return new RecipePageDto(recipes, page, size, total, totalPages);

        } catch (SQLException e) {
            System.err.println(
                    "RecipeDao.findPublished - Erreur lors de la récupération des recettes "
                            + " [code=" + e.getErrorCode() + "] : " + e.getMessage()
            );
            // TODO throw BackendException
        }
        return null;
    }

    private void freeQuietly(Array array, String arrayName) {
        if (array != null) {
            try {
                array.free();
            } catch (SQLException e) {
                System.err.println(
                        "RecipeDao.freeQuietly - Impossible de libérer '" + arrayName
                                + "' [code=" + e.getErrorCode() + "] : " + e.getMessage()
                );
            }
        }
    }
}