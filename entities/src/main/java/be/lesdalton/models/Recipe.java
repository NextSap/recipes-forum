package be.lesdalton.models;

import java.util.Date;
import java.util.List;

public class Recipe {
    private int id_recipe;
    private String name;
    private String description;
    private Date creation_date;
    private Date publication_date;
    private int views_count;
    private String photo;
    private int version;
    private Status status;
    private User user;
    private List<Tag> tags;
    private List<RecipeProduct> recipeProducts;
    private List<Step> steps;
}
