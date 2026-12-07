package be.lesdalton.dto.requests;

import java.sql.Blob;
import java.util.List;

public class RecipeCreateRequestDto {
    private String name;
    private String description;
    private Blob photo;
    private String userEmail;
    private List<Integer> tagsIds;
    private List<RecipeProductDto> recipeProducts;
    private List<StepDto> steps;

    public RecipeCreateRequestDto() {
    }

    public RecipeCreateRequestDto(String name, String description, Blob photo, String userEmail, List<Integer> tagsIds, List<RecipeProductDto> recipeProducts, List<StepDto> steps) {
        setName(name);
        setDescription(description);
        setPhoto(photo);
        setUserEmail(userEmail);
        setTagsIds(tagsIds);
        setRecipeProducts(recipeProducts);
        setSteps(steps);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Blob getPhoto() {
        return photo;
    }

    public void setPhoto(Blob photo) {
        this.photo = photo;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public List<Integer> getTagsIds() {
        return tagsIds;
    }

    public void setTagsIds(List<Integer> tagsIds) {
        this.tagsIds = tagsIds;
    }

    public List<RecipeProductDto> getRecipeProducts() {
        return recipeProducts;
    }

    public void setRecipeProducts(List<RecipeProductDto> recipeProducts) {
        this.recipeProducts = recipeProducts;
    }

    public List<StepDto> getSteps() {
        return steps;
    }

    public void setSteps(List<StepDto> steps) {
        this.steps = steps;
    }
}
