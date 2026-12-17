package be.lesdalton.api.dao;

import be.lesdalton.dao.IRecipeDao;
import be.lesdalton.dto.RecipeCardDto;
import be.lesdalton.dto.RecipePageDto;
import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;
import be.lesdalton.models.*;
import be.lesdalton.models.Recipe;
import be.lesdalton.models.RecipeProduct;
import be.lesdalton.models.Step;
import be.lesdalton.models.Tag;
import be.lesdalton.api.config.Database;
import be.lesdalton.search.RecipeSearchCriteria;
import jakarta.enterprise.context.ApplicationScoped;
import oracle.jdbc.OracleConnection;
import oracle.jdbc.OracleTypes;

import java.io.ByteArrayInputStream;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class RecipeDao implements IRecipeDao {

    public List<Recipe> findByStatus(Integer statusId) throws BackendException {
        String sql = "{ call PKG_RECIPES.GET_RECIPES_BY_STATUS(?, ?, ?, ?, ?) }";
        Map<Integer, Recipe> recipeMap = new LinkedHashMap<>();

        try (Connection connection = Database.getInstance().getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            if (statusId != null) {
                statement.setInt(1, statusId);
            } else {
                statement.setNull(1, Types.INTEGER);
            }

            statement.registerOutParameter(2, Types.REF_CURSOR);
            statement.registerOutParameter(3, Types.REF_CURSOR);
            statement.registerOutParameter(4, Types.REF_CURSOR);
            statement.registerOutParameter(5, Types.REF_CURSOR);

            statement.execute();

            // Recipes
            try (ResultSet rs = statement.getObject(2, ResultSet.class)) {
                while (rs.next()) {
                    Recipe r = new Recipe();
                    int id = rs.getInt("id_recipe");
                    r.setId(id);
                    r.setName(rs.getString("name"));
                    r.setDescription(rs.getString("description"));
                    r.setCreationDate(rs.getDate("creation_date"));
                    r.setPublicationDate(rs.getDate("publication_date"));
                    r.setViewsCount(rs.getInt("views_count"));
                    Blob photoBlob = rs.getBlob("photo");
                    if (photoBlob != null) {
                        byte[] photoBytes = photoBlob.getBytes(1, (int) photoBlob.length());
                        r.setPhoto(photoBytes);
                        photoBlob.free();
                    }
                    r.setVersion(rs.getInt("version"));

                    // Status
                    Status status = new Status();
                    status.setId(rs.getInt("status_id"));
                    status.setName(rs.getString("status_name"));
                    r.setStatus(status);

                    // User
                    User user = new User();
                    user.setEmail(rs.getString("user_email"));
                    user.setFirstname(rs.getString("user_firstname"));
                    user.setLastname(rs.getString("user_lastname"));
                    r.setUser(user);

                    r.setTags(new ArrayList<>());
                    r.setRecipeProducts(new ArrayList<>());
                    r.setSteps(new ArrayList<>());

                    recipeMap.put(id, r);
                }
            }

            // Tags
            try (ResultSet rsTags = statement.getObject(3, ResultSet.class)) {
                while (rsTags.next()) {
                    Recipe r = recipeMap.get(rsTags.getInt("id_recipe"));
                    if (r != null) {
                        Tag tag = new Tag();
                        tag.setId(rsTags.getInt("tag_id"));
                        tag.setName(rsTags.getString("tag_name"));
                        r.getTags().add(tag);
                    }
                }
            }

            // RecipeProducts
            try (ResultSet rsProds = statement.getObject(4, ResultSet.class)) {
                while (rsProds.next()) {
                    Recipe r = recipeMap.get(rsProds.getInt("id_recipe"));
                    if (r != null) {
                        Product p = new Product();
                        p.setId(rsProds.getInt("product_id"));
                        p.setName(rsProds.getString("product_name"));

                        StockUnit unit = new StockUnit();
                        unit.setId(rsProds.getInt("unit_id"));
                        unit.setUnitReference(rsProds.getString("unit_reference"));

                        RecipeProduct rp = new RecipeProduct();
                        rp.setProduct(p);
                        rp.setStockUnit(unit);
                        rp.setQuantity(rsProds.getDouble("quantity"));

                        r.getRecipeProducts().add(rp);
                    }
                }
            }

            // Steps
            try (ResultSet rsSteps = statement.getObject(5, ResultSet.class)) {
                while (rsSteps.next()) {
                    Recipe r = recipeMap.get(rsSteps.getInt("id_recipe"));
                    if (r != null) {
                        Step step = new Step();
                        step.setOrderNumber(rsSteps.getInt("order_number"));
                        step.setInstruction(rsSteps.getString("instruction"));
                        r.getSteps().add(step);
                    }
                }
            }
            return new ArrayList<>(recipeMap.values());
        } catch (SQLException e) {
            System.err.println(
                    "RecipeDao.findByStatus - Erreur SQL [code=" + e.getErrorCode()
                            + ", state=" + e.getSQLState()
                            + "] pour le status '" + statusId + "' : " + e.getMessage()
            );
            throw new IllegalStateException("Échec de la recherche des recettes en base de données", e);
        }
    }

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

    // TODO: Exception threw will be managed later
    @Override
    public RecipePage findRecipes(RecipeSearchCriteria criteria, String requesterEmail) throws BackendException {
        if (criteria == null) {
            criteria = RecipeSearchCriteria.newBuilder().build();
        }

        String sql = "{ call pkg_recipes.find_recipes(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) }";

        Array ingArray = null;
        Array tagArray = null;

        try (Connection conn = Database.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            OracleConnection oracleConn = conn.unwrap(OracleConnection.class);

            setNormalizeString(cs, 1, criteria.getKeyword());

            List<String> ingredients = criteria.getIngredients();
            String[] cleanedIngredients = ingredients != null ?
                    ingredients.stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toArray(String[]::new)
                    : new String[0];
            if (cleanedIngredients.length > 0) {
                ingArray = oracleConn.createOracleArray("T_VARCHAR_TAB", cleanedIngredients);
                cs.setArray(2, ingArray);
            } else {
                cs.setNull(2, Types.ARRAY, "T_VARCHAR_TAB");
            }

            List<Integer> tagIds = criteria.getTagIds();
            Integer[] cleanedTagIds = tagIds != null ?
                    tagIds.stream()
                    .filter(Objects::nonNull)
                    .toArray(Integer[]::new)
                    : new Integer[0];
            if (cleanedTagIds.length > 0) {
                tagArray = oracleConn.createOracleArray("T_ID_TAB", cleanedTagIds);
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
            List<Recipe> recipes = new ArrayList<>();

            try (ResultSet rs = cs.getObject(12, ResultSet.class)) {
                if (rs != null) {
                    while (rs.next()) {
                        recipes.add(mapRowToSummaryRecipe(rs));
                    }
                }
            }

            return new RecipePage(criteria.getPage(), total, recipes);
        } catch (SQLException e) {
            throw toBackendException(e, "Erreur lors de la recherche des recettes.");
        } finally {
            freeQuietly(ingArray, "ingArray");
            freeQuietly(tagArray, "tagArray");
        }
    }

    private Recipe mapRowToSummaryRecipe(ResultSet rs) throws SQLException, BackendException {
        Recipe recipe = new Recipe();
        recipe.setId(rs.getInt("id_recipe"));
        recipe.setName(rs.getString("name"));
        Blob photoBlob = rs.getBlob("photo");
        if (photoBlob != null) {
            byte[] photoBytes = photoBlob.getBytes(1, (int) photoBlob.length());
            recipe.setPhoto(photoBytes);
            photoBlob.free();
        }

        User author = new User();
        author.setFirstname(rs.getString("firstname"));
        author.setLastname(rs.getString("lastname"));
        recipe.setUser(author);

        recipe.setStatus(new Status(rs.getString("status")));
        recipe.setViewsCount(rs.getInt("views_count"));
        recipe.setVersion(rs.getInt("version")); // For the feature 'view recipes to validate'
        recipe.setPublicationDate(rs.getDate("publication_date"));

        String rawTags = rs.getString("tags");
        if (rawTags != null && !rawTags.isBlank()) {
            List<Tag> tags = new ArrayList<>();
            for (String tagName : rawTags.split(",")) {
                String trimmed = tagName.trim();
                if (!trimmed.isEmpty()) {
                    Tag tag = new Tag();
                    tag.setName(trimmed);
                    tags.add(tag);
                }
            }
            recipe.setTags(tags);
        }

        return recipe;
    }

    private void setNormalizeString(CallableStatement cs, int index, String value) throws SQLException {
        if (value != null && !value.isBlank()) {
            cs.setString(index, value.trim());
        } else {
            cs.setNull(index, Types.VARCHAR);
        }
    }

    private BackendException toBackendException(SQLException e, String fallbackMsg) {
        String oracleMsg = extractOracleUserMessage(e);
        return switch (e.getErrorCode()) {
            // Here it's only the codes for the find recipes method but it can be extend for all the methods
            case 20001, 20041, 20042, 20044, 20045 ->
                    new BackendException(ErrorCode.INVALID_INPUT, oracleMsg, e);
            case 20043 ->
                    new BackendException(ErrorCode.FORBIDDEN_OPERATION, oracleMsg, e);
            default ->
                    new BackendException(ErrorCode.TECHNICAL_ERROR, fallbackMsg, e);
        };
    }

    // To not have sensitive or useless information from the whole sql exception stack
    private String extractOracleUserMessage(SQLException e) {
        String raw = e.getMessage();
        if (raw == null || raw.isBlank()) {
            return "Requête refusée.";
        }
        String firstLine = raw.split("\\R", 2)[0].trim();
        return firstLine.replaceFirst("^ORA-\\d{5}:\\s*", "");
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