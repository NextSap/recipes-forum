package be.lesdalton.models;

import be.lesdalton.dao.Dao;

import java.sql.Blob;
import java.util.Date;
import java.util.List;

public class Recipe {
    private int id_recipe;
    private String name;
    private String description;
    private Date creation_date;
    private Date publication_date;
    private int views_count;
    private Blob photo;
    private int version;
    private Status status;
    private User user;
    private List<Tag> tags;
    private List<RecipeProduct> recipeProducts;
    private List<Step> steps;

    public Recipe() {
    }

    public Recipe(String name, String description, Date publication_date, Blob photo, Status status, User user, List<Tag> tags, List<RecipeProduct> recipeProducts, List<Step> steps) {
        this.name = name;
        this.description = description;
        this.publication_date = publication_date;
        this.photo = photo;
        this.status = status;
        this.user = user;
        this.tags = tags;
        this.recipeProducts = recipeProducts;
        this.steps = steps;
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

    public Blob getPhoto() {
        return photo;
    }

    public Status getStatus() {
        return status;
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

    public boolean save(Dao<Integer, Recipe> dao) {
        return dao.save(this);
    }

    public void setId(int id_recipe) {
        this.id_recipe = id_recipe;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCreation_date(Date creation_date) {
        this.creation_date = creation_date;
    }

    public void setPublication_date(Date publication_date) {
        this.publication_date = publication_date;
    }

    public void setViews_count(int views_count) {
        this.views_count = views_count;
    }

    public void setPhoto(Blob photo) {
        this.photo = photo;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setUser(User user) {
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
}
