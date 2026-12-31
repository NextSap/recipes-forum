package be.lesdalton.api.dao;

import be.lesdalton.dao.IRecipeDao;
import be.lesdalton.dto.RecipeCardDto;
import be.lesdalton.dto.RecipePageDto;
import be.lesdalton.enums.ScopeEnum;
import be.lesdalton.exception.BackendException;
import be.lesdalton.exception.ErrorCode;
import be.lesdalton.models.*;
import be.lesdalton.models.Recipe;
import be.lesdalton.models.RecipeProduct;
import be.lesdalton.models.Step;
import be.lesdalton.models.Tag;
import be.lesdalton.api.config.Database;
import be.lesdalton.models.RecipeSearchCriteria;
import jakarta.enterprise.context.ApplicationScoped;
import oracle.jdbc.OracleConnection;
import oracle.jdbc.OracleTypes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class RecipeDao implements IRecipeDao {
    private static final Logger LOG = LoggerFactory.getLogger(RecipeDao.class);

    @Override
    public boolean delete(Recipe recipe) throws BackendException {
        String sql = "{ ? = call PKG_RECIPES.DELETE_RECIPE(?, ?) }";

        try (Connection connection = Database.getInstance().getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            statement.registerOutParameter(1, Types.BOOLEAN);

            statement.setInt(2, recipe.getId());
            statement.setString(3, recipe.getUser().getEmail());

            statement.execute();
            return statement.getBoolean(1);
        } catch (SQLException exception) {
            System.err.println(
                    "RecipeDao.delete - Erreur SQL [code=" + exception.getErrorCode()
                            + ", state=" + exception.getSQLState()
                            + "] " + exception.getMessage()
            );
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Échec de la suppression de la recette en base de données");
        }
    }

    public boolean validateRecipes(List<Integer> recipeIdList, String moderatorEmail, int statusId) throws BackendException {
        String sql = "{ call PKG_RECIPES.UPDATE_RECIPES_STATUS(?, ?, ?, ?) }";
        Array recipeIdListArray = null;

        try (Connection connection = Database.getInstance().getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            try {
                OracleConnection oracleConn = connection.unwrap(OracleConnection.class);

                Integer[] idsArray = recipeIdList.toArray(new Integer[0]);
                recipeIdListArray = oracleConn.createOracleArray("T_ID_TAB", idsArray);

                statement.setArray(1, recipeIdListArray);
                statement.setInt(2, statusId);
                statement.setString(3, moderatorEmail);
                statement.setString(4, "motif"); // TODO to change for the real motif

                statement.execute();
                return true;
            } catch (SQLException sqlException) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    sqlException.addSuppressed(rollbackException);
                }

                System.err.println(
                        "RecipeDao.validateRecipes - Erreur SQL [code=" + sqlException.getErrorCode()
                                + ", state=" + sqlException.getSQLState()
                                + "] " + sqlException.getMessage()
                );
                throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Échec de la validation des recettes en base de données");
            }

        } catch (SQLException connectionException) {
            System.err.println(
                    "RecipeDao.validateRecipes - Erreur de connexion SQL [code=" + connectionException.getErrorCode()
                            + ", state=" + connectionException.getSQLState()
                            + "] " + connectionException.getMessage()
            );
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Échec de la connexion à la base de données");
        } finally {
            freeQuietly(recipeIdListArray, "recipeIdListArray");
        }
    }

    public boolean rejectRecipes(List<Integer> recipeIdList, String moderatorEmail) throws BackendException{
        String sql = "{ call PKG_RECIPES.UPDATE_RECIPES_STATUS(?, ?, ?, ?) }";
        Array recipeIdListArray = null;

        try (Connection connection = Database.getInstance().getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            try {
                OracleConnection oracleConn = connection.unwrap(OracleConnection.class);

                Integer[] idsArray = recipeIdList.toArray(new Integer[0]);
                recipeIdListArray = oracleConn.createOracleArray("T_ID_TAB", idsArray);

                statement.setArray(1, recipeIdListArray);
                statement.setInt(2, 4); // 3 = PUBLISHED
                statement.setString(3, moderatorEmail);
                statement.setString(4, "motif"); // TODO to change for the real motif

                statement.execute();
                return true;

            } catch (SQLException sqlException) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    sqlException.addSuppressed(rollbackException);
                }

                System.err.println(
                        "RecipeDao.validateRecipes - Erreur SQL [code=" + sqlException.getErrorCode()
                                + ", state=" + sqlException.getSQLState()
                                + "] " + sqlException.getMessage()
                );
                throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Échec de la rejection des recettes en base de données");
            }

        } catch (SQLException connectionException) {
            System.err.println(
                    "RecipeDao.rejectRecipes - Erreur de connexion SQL [code=" + connectionException.getErrorCode()
                            + ", state=" + connectionException.getSQLState()
                            + "] " + connectionException.getMessage()
            );
            throw new BackendException(ErrorCode.TECHNICAL_ERROR, "Échec de la connexion à la base de données");
        } finally {
            freeQuietly(recipeIdListArray, "recipeIdListArray");
        }
    }

    public boolean rejectPartialRecipes(Map<Integer, ModerationSelection> selectionMap, String moderatorEmail)
            throws BackendException {
        if (selectionMap == null || selectionMap.isEmpty()) {
            return true;
        }

        String sql = "{ call PKG_RECIPES.REJECT_RECIPES_PARTIAL_BULK(?, ?, ?, ?, ?, ?) }";
        Array recipeIdsArray = null;
        Array motifsArray = null;
        Array invalidProdsArray = null;
        Array invalidStepsArray = null;

        try (Connection connection = Database.getInstance().getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            try {
                OracleConnection oracleConn = connection.unwrap(OracleConnection.class);

                List<Integer> recipeIds = new ArrayList<>(selectionMap.size());
                List<String> motifs = new ArrayList<>(selectionMap.size());
                List<Struct> invalidProds = new ArrayList<>();
                List<Struct> invalidSteps = new ArrayList<>();

                for (Map.Entry<Integer, ModerationSelection> entry : selectionMap.entrySet()) {
                    Integer recipeId = entry.getKey();
                    ModerationSelection selection = entry.getValue();
                    if (recipeId == null || selection == null) {
                        continue;
                    }

                    recipeIds.add(recipeId);
                    motifs.add("Rejet partiel"); // TODO to change for the real motif

                    if (selection.invalidProducts() != null) {
                        for (RecipeProduct product : selection.invalidProducts()) {
                            if (product != null && product.getOrderNumber() != 0) {
                                invalidProds.add(oracleConn.createStruct(
                                        "T_REJECTED_ITEM_OBJ",
                                        new Object[]{recipeId, product.getOrderNumber(), null}
                                ));
                            }
                        }
                    }

                    if (selection.invalidSteps() != null) {
                        for (Step step : selection.invalidSteps()) {
                            if (step != null && step.getOrderNumber() != 0) {
                                invalidSteps.add(oracleConn.createStruct(
                                        "T_REJECTED_ITEM_OBJ",
                                        new Object[]{recipeId, step.getOrderNumber(), null}
                                ));
                            }
                        }
                    }
                }

                recipeIdsArray = oracleConn.createOracleArray("T_NUM_TAB", recipeIds.toArray(new Integer[0]));
                motifsArray = oracleConn.createOracleArray("T_VARCHAR_TAB", motifs.toArray(new String[0]));
                invalidProdsArray = oracleConn.createOracleArray(
                        "T_REJECTED_ITEM_TAB",
                        invalidProds.toArray(new Struct[0])
                );
                invalidStepsArray = oracleConn.createOracleArray(
                        "T_REJECTED_ITEM_TAB",
                        invalidSteps.toArray(new Struct[0])
                );

                statement.setArray(1, recipeIdsArray);
                statement.setString(2, moderatorEmail);
                statement.setArray(3, motifsArray);
                statement.setArray(4, invalidProdsArray);
                statement.setArray(5, invalidStepsArray);
                statement.registerOutParameter(6, Types.NUMERIC);

                statement.execute();
                return true;

            } catch (SQLException sqlException) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    sqlException.addSuppressed(rollbackException);
                }

                System.err.println(
                        "RecipeDao.rejectPartialRecipes - Erreur SQL [code=" + sqlException.getErrorCode()
                                + ", state=" + sqlException.getSQLState()
                                + "] " + sqlException.getMessage()
                );
                throw new BackendException(
                        ErrorCode.TECHNICAL_ERROR,
                        "Échec du rejet partiel des recettes en base de données"
                );
            }

        } catch (SQLException connectionException) {
            System.err.println(
                    "RecipeDao.rejectPartialRecipes - Erreur de connexion SQL [code=" + connectionException.getErrorCode()
                            + ", state=" + connectionException.getSQLState()
                            + "] " + connectionException.getMessage()
            );
            throw new BackendException(
                    ErrorCode.TECHNICAL_ERROR,
                    "Échec de la connexion à la base de données"
            );
        } finally {
            freeQuietly(recipeIdsArray, "recipeIdsArray");
            freeQuietly(motifsArray, "motifsArray");
            freeQuietly(invalidProdsArray, "invalidProdsArray");
            freeQuietly(invalidStepsArray, "invalidStepsArray");
        }
    }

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
                user.setFirstname(rs.getString("firstname"));
                user.setLastname(rs.getString("lastname"));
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
                    product.setId_product(rsProds.getInt("product_id"));
                    product.setName(rsProds.getString("product_name"));

                    StockUnit unit = new StockUnit();
                    unit.setId_unit(rsProds.getInt("unit_id"));
                    unit.setUnitReference(rsProds.getString("unit_reference"));

                    RecipeProduct recipeProduct = new RecipeProduct();
                    recipeProduct.setOrderNumber(rsProds.getInt("order_number"));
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
                        p.setId_product(rsProds.getInt("product_id"));
                        p.setName(rsProds.getString("product_name"));

                        StockUnit unit = new StockUnit();
                        unit.setId_unit(rsProds.getInt("unit_id"));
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

    public Optional<Integer> incrementViews(int recipeId) throws BackendException {
        String sql = "{ call PKG_RECIPES.INCREMENT_VIEWS(?, ?) }";

        try (Connection conn = Database.getInstance().getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setInt(1, recipeId);
            stmt.registerOutParameter(2, Types.INTEGER);

            stmt.execute();

            int views = stmt.getInt(2);

            if (stmt.wasNull()) {
                return Optional.empty();
            }

            return Optional.of(views);

        } catch (SQLException e) {
            System.err.println("RecipeDao.incrementViews - Erreur SQL [code="
                    + e.getErrorCode() + "] " + e.getMessage());
            throw new BackendException(ErrorCode.TECHNICAL_ERROR,
                    "Échec de la mise à jour du nombre de vues", e);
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
                Integer productId = rp.getProduct() != null ? rp.getProduct().getId_product() : null;
                Integer stockUnitId = rp.getStockUnit() != null ? rp.getStockUnit().getId_unit() : null;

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
                Integer productId = rp.getProduct() != null ? rp.getProduct().getId_product() : null;
                Integer stockUnitId = rp.getStockUnit() != null ? rp.getStockUnit().getId_unit() : null;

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

            statement.execute();

            int recipesUpdatedNumber = statement.getInt(10);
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

    // TODO: Exception threw will be managed later
    @Override
    public RecipePage findRecipes(RecipeSearchCriteria criteria, ScopeEnum scope, String requesterEmail) throws BackendException {
        criteria = (criteria != null) ? criteria : RecipeSearchCriteria.empty();
        scope = (scope != null) ? scope : ScopeEnum.PUBLIC;

        String sql = "{ call pkg_recipes.find_recipes(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) }";

        Array ingArray = null;
        Array tagArray = null;

        try (Connection conn = Database.getInstance().getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {

            OracleConnection oracleConn = conn.unwrap(OracleConnection.class);

            cs.setString(1, criteria.getKeyword());

            if (criteria.hasIngredients()) {
                ingArray = oracleConn.createOracleArray("T_VARCHAR_TAB", criteria.getIngredientsArray());
                cs.setArray(2, ingArray);
            } else {
                cs.setNull(2, Types.ARRAY, "T_VARCHAR_TAB");
            }

            if (criteria.hasTagIds()) {
                tagArray = oracleConn.createOracleArray("T_ID_TAB", criteria.getTagIdsArray());
                cs.setArray(3, tagArray);
            } else {
                cs.setNull(3, Types.ARRAY, "T_ID_TAB");
            }

            cs.setString(4, criteria.getAuthor());
            cs.setString(5, criteria.getFullText());

            if (criteria.getPublishedFrom() != null) {
                cs.setDate(6, java.sql.Date.valueOf(criteria.getPublishedFrom()));
            } else {
                cs.setNull(6, Types.DATE);
            }

            cs.setString(7, criteria.getStatus());
            cs.setString(8, scope.name());

            if (requesterEmail != null && !requesterEmail.trim().isBlank()) {
                cs.setString(9, requesterEmail);
            } else {
                cs.setNull(9, Types.VARCHAR);
            }

            if (criteria.getSortBy() != null) {
                cs.setString(10, criteria.getSortBy().name());
            } else {
                cs.setNull(10, Types.VARCHAR);
            }

            if (criteria.getSortDir() != null) {
                cs.setString(11, criteria.getSortDir().name());
            } else {
                cs.setNull(11, Types.VARCHAR);
            }

            cs.setInt(12, criteria.getPage());

            cs.registerOutParameter(13, Types.REF_CURSOR);
            cs.registerOutParameter(14, Types.NUMERIC);

            cs.execute();

            int total = cs.getInt(14);
            List<Recipe> recipes = new ArrayList<>();

            try (ResultSet rs = cs.getObject(13, ResultSet.class)) {
                if (rs != null) {
                    while (rs.next()) {
                        recipes.add(mapRowToSummaryRecipe(rs));
                    }
                }
            }

            return new RecipePage(criteria.getPage(), total, recipes);
        } catch (SQLException e) {
            throw toBackendException(e, "Erreur Oracle lors de la recherche des recettes.");
        } finally {
            freeQuietly(ingArray, "ingArray");
            freeQuietly(tagArray, "tagArray");
        }
    }

    private Recipe mapRowToSummaryRecipe(ResultSet rs) throws SQLException, BackendException {
        Recipe recipe = new Recipe();
        recipe.setId(rs.getInt("id_recipe"));
        recipe.setName(rs.getString("name"));
        recipe.setStatus(new Status(rs.getString("status")));
        recipe.setViewsCount(rs.getInt("views_count"));
        recipe.setVersion(rs.getInt("version")); // For the features 'view recipes to validate' and 'view my recipes'
        recipe.setCreationDate(rs.getDate("creation_date"));
        recipe.setPublicationDate(rs.getDate("publication_date"));

        Blob photoBlob = rs.getBlob("photo");
        if (photoBlob != null) {
            recipe.setPhoto(photoBlob.getBytes(1, (int) photoBlob.length()));
            photoBlob.free();
        }

        recipe.setTagsFromRaw(rs.getString("tags"));

        User author = new User();
        author.setFirstname(rs.getString("firstname"));
        author.setLastname(rs.getString("lastname"));
        recipe.setUser(author);

        return recipe;
    }

    private BackendException toBackendException(SQLException e, String fallbackMsg) {
        String oracleMsg = extractOracleUserMessage(e);
        return switch (e.getErrorCode()) {
            // Here it's only the codes for the find recipes method but it can be extend for all the methods
            case 20001, 20041, 20042, 20044, 20045 -> new BackendException(ErrorCode.INVALID_INPUT, oracleMsg, e);
            case 20043 -> new BackendException(ErrorCode.FORBIDDEN_OPERATION, oracleMsg, e);
            default -> new BackendException(ErrorCode.TECHNICAL_ERROR, fallbackMsg, e);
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