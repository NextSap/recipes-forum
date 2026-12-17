package be.lesdalton.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.ArrayList;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecipePage {

    public static final int DEFAULT_PAGE_SIZE = 12;

    private int currentPage;
    private int totalElements;
    private List<Recipe> recipes = new ArrayList<>();

    public int getCurrentPage() { return currentPage; }

    public void setCurrentPage(int currentPage) {
        if (currentPage < 1){
            throw new IllegalArgumentException("Valeur de page incorrecte");
        }
        this.currentPage = currentPage;
    }

    public int getTotalElements() { return totalElements; }

    public void setTotalElements(int totalElements) {
        if (totalElements < 0){
            throw new IllegalArgumentException("Nombre total d'éléments incorrect");
        }
        this.totalElements = totalElements;
    }

    public List<Recipe> getRecipes() { return recipes; }

    public void setRecipes(List<Recipe> recipes) {
        this.recipes = (recipes ==  null) ? new ArrayList<>() : recipes;
    }

    public RecipePage(){ }

    public RecipePage(int currentPage, int totalElements, List<Recipe> recipes) {
        setCurrentPage(currentPage);
        setTotalElements(totalElements);
        setRecipes(recipes);
    }

    // Utility methods
    public int getTotalPages() {
        return (totalElements == 0) ? 0 : (int) Math.ceil((double) totalElements / DEFAULT_PAGE_SIZE);
    }

    public boolean hasNext() {
        return currentPage < getTotalPages();
    }

    public boolean hasPrevious() {
        return currentPage > 1 && getTotalPages() > 0;
    }

    public boolean isEmpty() {
        return recipes == null || recipes.isEmpty();
    }
}
