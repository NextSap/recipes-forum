package be.lesdalton.api.dao;

import be.lesdalton.dao.Dao;
import be.lesdalton.dto.RecipeCardDto;
import be.lesdalton.dto.RecipePageDto;
import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;
import be.lesdalton.models.*;
import be.lesdalton.api.config.Database;
import jakarta.enterprise.context.ApplicationScoped;
import oracle.jdbc.OracleConnection;
import oracle.jdbc.OracleTypes;

import java.io.ByteArrayInputStream;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

@ApplicationScoped
public class RecipeDao implements Dao<Integer, Recipe> {

    @Override
    public Optional<Recipe> findById(Integer recipeId) throws BackendException {
        String sql = "{ call PKG_RECIPES.GET_RECIPE_BY_ID(?, ?, ?, ?, ?) }";
        Recipe recipe;

        try (Connection conn = Database.getInstance().getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setInt(1, recipeId);
            stmt.registerOutParameter(2, Types.REF_CURSOR);
            stmt.registerOutParameter(3, Types.REF_CURSOR);
            stmt.registerOutParameter(4, Types.REF_CURSOR);
            stmt.registerOutParameter(5, Types.REF_CURSOR);

            stmt.execute();

            // Recipe
            try (ResultSet rs = stmt.getObject(2, ResultSet.class)) {
                if (!rs.next())
                    return Optional.empty();

                recipe = new Recipe();
                recipe.setId(rs.getInt("id_recipe"));
                recipe.setName(rs.getString("name"));
                recipe.setDescription(rs.getString("description"));
                recipe.setCreationDate(rs.getDate("creation_date"));
                recipe.setPublicationDate(rs.getDate("publication_date"));
                recipe.setViewsCount(rs.getInt("views_count"));
                recipe.setVersion(rs.getInt("version"));

                // Photo
                Blob photoBlob = rs.getBlob("photo");
                if (photoBlob != null) {
                    byte[] photoBytes = photoBlob.getBytes(1, (int) photoBlob.length());
                    recipe.setPhoto(photoBytes);
                    photoBlob.free();
                }

                Status status = new Status();
                status.setId(rs.getInt("status_id"));
                status.setName(rs.getString("status_name"));
                recipe.setStatus(status);

                User user = new User();
                user.setEmail(rs.getString("user_email"));
                recipe.setUser(user);

                recipe.setTags(new ArrayList<>());
                recipe.setRecipeProducts(new ArrayList<>());
                recipe.setSteps(new ArrayList<>());
            }

            // Tags
            try (ResultSet rsTags = stmt.getObject(3, ResultSet.class)) {
                while (rsTags.next()) {
                    Tag tag = new Tag();
                    tag.setId(rsTags.getInt("tag_id"));
                    tag.setName(rsTags.getString("tag_name"));
                    recipe.getTags().add(tag);
                }
            }

            // RecipeProducts
            try (ResultSet rsProds = stmt.getObject(4, ResultSet.class)) {
                while (rsProds.next()) {
                    Product product = new Product();
                    product.setId(rsProds.getInt("product_id"));
                    product.setName(rsProds.getString("product_name"));

                    StockUnit unit = new StockUnit();
                    unit.setId(rsProds.getInt("unit_id"));
                    unit.setUnitReference(rsProds.getString("unit_reference"));

                    RecipeProduct recipeProduct = new RecipeProduct();
                    recipeProduct.setProduct(product);
                    recipeProduct.setStockUnit(unit);
                    recipeProduct.setQuantity(rsProds.getDouble("quantity"));

                    recipe.getRecipeProducts().add(recipeProduct);
                }
            }

            // Steps
            try (ResultSet rsSteps = stmt.getObject(5, ResultSet.class)) {
                while (rsSteps.next()) {
                    Step step = new Step();
                    step.setOrderNumber(rsSteps.getInt("order_number"));
                    step.setInstruction(rsSteps.getString("instruction"));
                    recipe.getSteps().add(step);
                }
            }

            return Optional.of(recipe);
        } catch (SQLException exception) {
            System.err.println(
                    "RecipeDao.findById - Erreur SQL [code=" + exception.getErrorCode()
                            + ", state=" + exception.getSQLState()
                            + "]" + exception.getMessage()
            );
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Échec de la recherche des recettes en base de données", exception);
        }
    }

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
    public boolean save(Recipe recipe) throws BackendException {
        return recipe.getId() == 0 ? create(recipe) : update(recipe);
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

    private boolean create(Recipe recipe) throws BackendException {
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
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Échec de l'enregistrement de la recette en base de données", e);
        } finally {
            freeQuietly(stepsArray, "stepsArray");
            freeQuietly(recipeProductsArray, "recipeProductsArray");
            freeQuietly(tagsArray, "tagsArray");
        }
    }

    private boolean update(Recipe recipe) throws BackendException {
        String sql = "{ call PKG_RECIPES.UPDATE_RECIPE(?, ?, ?, ?, ?, ?, ?, ?, ?, ?) }";

        Array stepsArray = null;
        Array recipeProductsArray = null;
        Array tagsArray = null;

        try (Connection connection = Database.getInstance().getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            OracleConnection oracleConnection = connection.unwrap(OracleConnection.class);

            // Steps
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

            // RecipeProducts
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

            // Tags
            List<Tag> tags = recipe.getTags() != null ? recipe.getTags() : List.of();
            Integer[] tagIds = tags.stream()
                    .filter(Objects::nonNull)
                    .map(Tag::getId)
                    .toArray(Integer[]::new);
            tagsArray = oracleConnection.createOracleArray("T_ID_TAB", tagIds);

            statement.setInt(1, recipe.getId());
            statement.setString(2, recipe.getName());
            statement.setString(3, recipe.getDescription());

            // Photo
            if (recipe.getPhoto() != null) {
                statement.setBinaryStream(4, new ByteArrayInputStream(recipe.getPhoto()), recipe.getPhoto().length);
            } else {
                statement.setNull(4, Types.BLOB);
            }

            statement.setInt(5, recipe.getStatus().getId());
            statement.setString(6, recipe.getUser().getEmail());
            statement.setArray(7, stepsArray);
            statement.setArray(8, recipeProductsArray);
            statement.setArray(9, tagsArray);
            statement.registerOutParameter(10, Types.INTEGER);

            int recipesUpdatedNumber = statement.getInt(10);

            statement.execute();
            return recipesUpdatedNumber > 0;

        } catch (SQLException e) {
            System.err.println(
                    "RecipeDao.update - Erreur SQL [code=" + e.getErrorCode()
                            + ", state=" + e.getSQLState()
                            + "] pour la recette '" + recipe.getName() + "' : " + e.getMessage()
            );
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Échec de l'enregistrement de la recette en base de données", e);
        } finally {
            freeQuietly(stepsArray, "stepsArray");
            freeQuietly(recipeProductsArray, "recipeProductsArray");
            freeQuietly(tagsArray, "tagsArray");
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