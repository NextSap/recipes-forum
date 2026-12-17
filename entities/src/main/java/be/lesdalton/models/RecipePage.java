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
    private int totalPages;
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

    public int getTotalPages() { return totalPages; }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public List<Recipe> getRecipes() { return recipes; }

    public void setRecipes(List<Recipe> recipes) {
        this.recipes = recipes ==  null ? new ArrayList<>() : recipes;
    }

    public RecipePage(){ }

    public RecipePage(int currentPage, int totalElements, List<Recipe> recipes) {
        setCurrentPage(currentPage);
        setTotalElements(totalElements);
        this.totalPages = (this.totalElements == 0) ? 0 : (int) Math.ceil((double) this.totalElements / DEFAULT_PAGE_SIZE);
        setRecipes(recipes);
    }

    public boolean isHasNext() {
        return currentPage < totalPages;
    }

    public boolean isHasPrevious() {
        return currentPage > 1 && totalPages > 0;
    }

    public boolean isEmpty() {
        return recipes == null || recipes.isEmpty();
    }
}
