package be.lesdalton.dto;

import java.util.List;

public class RecipeCreateRequestDto {
    private String name;
    private String description;
    private String photoBase64;
    private String userEmail;
    private List<Integer> tagsIds;
    private List<RecipeProductDto> recipeProducts;
    private List<StepDto> steps;

    public RecipeCreateRequestDto() {
    }

    public RecipeCreateRequestDto(String name, String description, String photoBase64, String userEmail, List<Integer> tagsIds, List<RecipeProductDto> recipeProducts, List<StepDto> steps) {
        setName(name);
        setDescription(description);
        setPhotoBase64(photoBase64);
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

    public String getPhotoBase64() {
        return photoBase64;
    }

    public void setPhotoBase64(String photoBase64) {
        this.photoBase64 = photoBase64;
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
