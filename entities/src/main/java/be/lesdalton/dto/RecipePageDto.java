package be.lesdalton.dto;

import java.io.Serializable;
import java.util.List;

public class RecipePageDto implements Serializable {

    //=================== ATTRIBUTS ===============================
    private List<RecipeCardDto> recipes;
    private int page;
    private int size;
    private int total;
    private int totalPages;

    //=================== GET/SET ===============================

    public List<RecipeCardDto> getRecipes() { return recipes;    }
    public void setRecipes(List<RecipeCardDto> recipes) { this.recipes = recipes;    }

    public int getTotal() { return total;    }
    public void setTotal(int total) { this.total = total;    }

    public int getTotalPages() { return totalPages;    }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages;    }

    public int getSize() { return size;    }
    public void setSize(int size) { this.size = size;    }

    public int getPage() {  return page;    }
    public void setPage(int page) { this.page = page;    }

    //=================== CONSTRUCTEURS ===============================
    public RecipePageDto() { }

    public RecipePageDto (List<RecipeCardDto> recipes, int page, int size, int total, int totalPages){
        this.recipes = recipes;
        this.page = page;
        this.size = size;
        this.total = total;
        this.totalPages = totalPages;
    }
}