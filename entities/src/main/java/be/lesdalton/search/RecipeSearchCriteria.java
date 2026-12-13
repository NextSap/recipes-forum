package be.lesdalton.search;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RecipeSearchCriteria implements Serializable {

    private final String keyword;
    private final List<String> ingredients;
    private final List<Integer> tagIds;
    private final String author;
    private final String fullText;
    private final LocalDate publishedFrom;
    private final String status;
    private final String sortBy;
    private final String sortDir; // ASC or DESC
    private final int page; // Page number

    private RecipeSearchCriteria(Builder builder) {
        this.keyword = builder.keyword;
        this.ingredients = List.copyOf(builder.ingredients);
        this.tagIds = List.copyOf(builder.tagIds);
        this.author = builder.author;
        this.fullText = builder.fullText;
        this.publishedFrom = builder.publishedFrom;
        this.status = builder.status;
        this.sortBy = builder.sortBy;
        this.sortDir = builder.sortDir;
        this.page = builder.page;
    }

    public static Builder newBuilder() {
        return new Builder();
    }

    public String getKeyword() { return keyword; }
    public List<String> getIngredients() { return ingredients; }
    public List<Integer> getTagIds() { return tagIds; }
    public String getAuthor() { return author; }
    public String getFullText() { return fullText; }
    public LocalDate getPublishedFrom() { return publishedFrom; }
    public String getStatus() { return status; }
    public String getSortBy() { return sortBy; }
    public String getSortDir() { return sortDir; }
    public int getPage() { return page; }

    public static class Builder {
        private String keyword;
        private List<String> ingredients = new ArrayList<>();
        private List<Integer> tagIds = new ArrayList<>();
        private String author;
        private String fullText;
        private LocalDate publishedFrom;
        private String status;
        private String sortBy = "DATE";
        private String sortDir = "DESC";
        private int page = 1;

        public Builder keyword(String keyword) {
            this.keyword = keyword;
            return this;
        }

        public Builder ingredients(List<String> ingredients) {
            if (ingredients != null)
                this.ingredients = ingredients;
            return this;
        }

        public Builder tagIds(List<Integer> tagIds) {
            if (tagIds != null)
                this.tagIds = tagIds;
            return this;
        }

        public Builder author(String author) {
            this.author = author;
            return this;
        }

        public Builder fullText(String fullText) {
            this.fullText = fullText;
            return this;
        }

        public Builder publishedFrom(LocalDate publishedFrom) {
            this.publishedFrom = publishedFrom;
            return this;
        }

        public Builder status(String status) {
            this.status = status;
            return this;
        }

        public Builder sortBy(String sortBy) {
            if (sortBy != null && !sortBy.isBlank())
                this.sortBy = sortBy;
            return this;
        }

        public Builder sortDir(String sortDir) {
            if (sortDir != null && !sortDir.isBlank())
                this.sortDir = sortDir;
            return this;
        }

        public Builder page(int page) {
            if (page < 1) {
                throw new IllegalArgumentException("Numéro de page invalide");
            }
            this.page = page;
            return this;
        }

        public RecipeSearchCriteria build() {
            return new RecipeSearchCriteria(this);
        }
    }
}