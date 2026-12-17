package be.lesdalton.models;

import be.lesdalton.dao.Dao;
import be.lesdalton.exception.BackendException;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Base64;
import java.util.Date;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Recipe {
    private int id_recipe;
    private String name;
    private String description;
    private Date creation_date;
    private Date publication_date;
    private int views_count;
    private byte[] photo;
    private int version;
    private Status status;
    private User user;
    private List<Tag> tags;
    private List<RecipeProduct> recipeProducts;
    private List<Step> steps;

    public Recipe() {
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

    public void setVersion(int version) {
        this.version = version;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Status getStatus() {
        return status;
    }

    public static Recipe get(Dao<Integer, Recipe> dao, Integer id) throws BackendException {
        return dao.findById(id).orElse(null);
    }

    public boolean save(Dao<Integer, Recipe> dao) throws BackendException {
        return dao.save(this);
    }
}