package be.lesdalton.api.dao;

import be.lesdalton.dao.Dao;
import be.lesdalton.dto.RecipeCardDto;
import be.lesdalton.dto.RecipePageDto;
import be.lesdalton.models.Recipe;
import be.lesdalton.models.RecipeProduct;
import be.lesdalton.models.Step;
import be.lesdalton.models.Tag;
import be.lesdalton.api.config.Database;
import be.lesdalton.search.RecipeSearchCriteria;
import jakarta.enterprise.context.ApplicationScoped;
import oracle.jdbc.OracleConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class RecipeDao implements Dao<Integer, Recipe> {
    private static final int PAGE_SIZE = 12;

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

            statement.setBlob(4, recipe.getPhoto());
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

    // TODO: Exception threw will be managed later
    public RecipePageDto findWithCriteria(RecipeSearchCriteria criteria, String requesterEmail) throws SQLException {
        String sql = "{ call pkg_recipes.search_recipes(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) }";
        List<RecipeCardDto> recipes = new ArrayList<>();

        try (Connection conn = Database.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            OracleConnection oracleConn = conn.unwrap(OracleConnection.class);

            setNormalizeString(cs, 1, criteria.getKeyword());

            if (criteria.getIngredients() != null && !criteria.getIngredients().isEmpty()) {
                Array ingArray = oracleConn.createOracleArray("T_VARCHAR_TAB", criteria.getIngredients().toArray(new String[0]));
                cs.setArray(2, ingArray);
            } else {
                cs.setNull(2, Types.ARRAY, "T_VARCHAR_TAB");
            }

            if (criteria.getTagIds() != null && !criteria.getTagIds().isEmpty()) {
                Array tagArray = oracleConn.createOracleArray("T_ID_TAB", criteria.getTagIds().toArray(new Integer[0]));
                cs.setArray(3, tagArray);
            } else {
                cs.setNull(3, Types.ARRAY, "T_ID_TAB");
            }

            setNormalizeString(cs, 4, criteria.getAuthor());
            setNormalizeString(cs, 5, criteria.getFullText());

            if (criteria.getPublishedFrom() != null) {
                cs.setDate(6, java.sql.Date.valueOf(criteria.getPublishedFrom()));
            } else {
                cs.setNull(6, Types.DATE);
            }

            setNormalizeString(cs, 7, criteria.getStatus());
            setNormalizeString(cs, 8, requesterEmail);
            cs.setString(9, criteria.getSortBy());
            cs.setString(10, criteria.getSortDir());
            cs.setInt(11, criteria.getPage());

            cs.registerOutParameter(12, Types.REF_CURSOR);
            cs.registerOutParameter(13, Types.NUMERIC);

            cs.execute();

            int total = cs.getInt(13);

            try (ResultSet rs = (ResultSet) cs.getObject(12)) {
                while (rs.next()) {
                    RecipeCardDto dto = new RecipeCardDto();
                    dto.setId(rs.getInt("id_recipe"));
                    dto.setName(rs.getString("name"));
                    dto.setAuthor(rs.getString("author"));
                    dto.setStatus(rs.getString("status"));
                    dto.setViewsCount(rs.getInt("views_count"));
                    // TODO: Include the blob photo attributes

                    java.sql.Date publicationDate = rs.getDate("publication_date");
                    if (publicationDate != null) {
                        dto.setPublicationDate(publicationDate.toLocalDate());
                    }

                    String rawTags = rs.getString("tags");
                    if (rawTags != null && !rawTags.isBlank()) {
                        dto.setTags(Arrays.asList(rawTags.split(",")));
                    } else {
                        dto.setTags(List.of());
                    }

                    recipes.add(dto);
                }
            }

            int totalPages = total == 0 ? 0 : (int) Math.ceil((double) total / PAGE_SIZE);
            return new RecipePageDto(recipes, criteria.getPage(), PAGE_SIZE, total, totalPages);
        }
    }

    private void setNormalizeString(CallableStatement cs, int index, String value) throws SQLException {
        if (value != null && !value.isBlank()) {
            cs.setString(index, value.trim());
        } else {
            cs.setNull(index, Types.VARCHAR);
        }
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