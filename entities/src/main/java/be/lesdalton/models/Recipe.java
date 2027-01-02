package be.lesdalton.models;

import be.lesdalton.dao.Dao;
import be.lesdalton.dao.IRecipeDao;
import be.lesdalton.enums.ScopeEnum;
import be.lesdalton.exception.BackendException;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.*;

import be.lesdalton.dao.IRecipeDao;
import java.util.Base64;

import java.io.IOException;
import java.sql.SQLException;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Recipe {
    private int id_recipe;
    private String name;
    private String description;
    private Date creation_date;
    private Date publication_date;
    private int views_count;
    private byte[] photo;
    private Integer version;
    private Status status;
    private User user;
    private List<Tag> tags;
    private List<RecipeProduct> recipeProducts;
    private List<Step> steps;

    public Recipe() {
    }

    public Recipe(int id_recipe, String name, int views_count) {
        this.id_recipe = id_recipe;
        this.name = name;
        this.views_count = views_count;
    }

    public int getId() {
        return id_recipe;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Date getPublicationDate() {
        return publication_date;
    }

    public Date getCreationDate() { return creation_date; }

    public int getViewsCount() {
        return views_count;
    }

    public Integer getVersion() {
        return version;
    }

    public byte[] getPhoto() {
        return photo;
    }

    public String photoBase64() {
        if (this.photo != null)
            return Base64.getEncoder().encodeToString(this.photo);
        return null;
    }

    public User getUser() {
        return user;
    }

    public List<Step> getSteps() {
        return steps;
    }

    public List<RecipeProduct> getRecipeProducts() {
        return recipeProducts;
    }

    public List<Tag> getTags() {
        return tags;
    }

    public Status getStatus() {
        return status;
    }

    public void setId(int id_recipe) {
        if (id_recipe <= 0)
            throw new IllegalArgumentException("Id must be greater than 0");
        this.id_recipe = id_recipe;
    }

    public void setName(String name) {
        if (name == null || name.isEmpty() || name.length() > 200)
            throw new IllegalArgumentException("Name should be between 1 and 200 characters");
        this.name = name;
    }

    public void setDescription(String description) {
        if (description == null || description.isEmpty() || description.length() > 4000)
            throw new IllegalArgumentException("Description should be between 1 and 4000 characters");
        this.description = description;
    }

    public void setPhoto(byte[] photo) {
        this.photo = photo;
    }

    public void setUser(User user) {
        if (user == null)
            throw new IllegalArgumentException("User cannot be null");
        this.user = user;
    }

    public void setTags(List<Tag> tags) {
        this.tags = tags;
    }

    public void setRecipeProducts(List<RecipeProduct> recipeProducts) {
        this.recipeProducts = recipeProducts;
    }

    public void setSteps(List<Step> steps) {
        this.steps = steps;
    }

    public void setCreationDate(Date creation_date) {
        this.creation_date = creation_date;
    }

    public void setPublicationDate(Date publication_date) {
        this.publication_date = publication_date;
    }

    public void setViewsCount(int views_count) {
        this.views_count = views_count;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public boolean isMine(User user) {
        return this.getUser().getEmail().equals(user.getEmail());
    }

    public static Recipe get(Dao<Integer, Recipe> dao, Integer id) throws BackendException {
        return dao.findById(id).orElse(null);
    }

    public boolean save(Dao<Integer, Recipe> dao) throws BackendException {
        return dao.save(this);
    }

    public boolean delete(Dao<Integer, Recipe> dao) throws BackendException {
        return dao.delete(this);
    }

    // DAO methods
    public static RecipePage findRecipes(IRecipeDao recipeDao, RecipeSearchCriteria criteria, ScopeEnum scope, String identity) throws InterruptedException, IOException, SQLException, BackendException {
        return recipeDao.findRecipes(criteria, scope, identity);
    }

    public boolean incrementViews(IRecipeDao dao) throws BackendException {
        Optional<Integer> views = dao.incrementViews(id_recipe);
        views.ifPresent(this::setViewsCount);
        return views.isPresent();
    }


    // Utility methods
    public void setTagsFromRaw(String rawTags) {
        if (rawTags == null || rawTags.isBlank()) {
            this.tags = List.of();
            return;
        }
        this.tags = Arrays.stream(rawTags.split(","))
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .map(name -> {
                    Tag tag = new Tag();
                    tag.setName(name);
                    return tag;
                })
                .toList();
    }
    public Map<Integer, RecipeProduct> pickProductMapByIndices(List<Integer> indices) {
        return pickMapByIndices(this.recipeProducts, indices);
    }

    public Map<Integer, Step> pickStepMapByIndices(List<Integer> indices) {
        return pickMapByIndices(this.steps, indices);
    }

    private static <T> Map<Integer, T> pickMapByIndices(List<T> source, List<Integer> indices) {
        if (source == null || source.isEmpty() || indices == null || indices.isEmpty()) {
            return Map.of();
        }

        int size = source.size();
        Map<Integer, T> result = new LinkedHashMap<>();

        for (Integer idx : indices) {
            if (idx != null && idx >= 0 && idx < size) {
                result.putIfAbsent(idx, source.get(idx));
            }
        }

        return result;
    }
}