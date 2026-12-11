package be.lesdalton.search;

import java.time.LocalDate;
import java.util.List;

public class RecipeSearchCriteria {

    private final String keyword;
    private final List<String> ingredients;
    private final List<Integer> familyIds;
    private final String author;
    private final String fullText;
    private final LocalDate publishedFrom;
    private final LocalDate publishedTo;
    private final String status;
    private final String sortBy;
    private final String sortDir; // ASC or DESC
    private final Integer page; // Page number
    private final Integer pageSize; // Number of recipes in one page

    private RecipeSearchCriteria(Builder builder) {
        this.keyword = builder.keyword;
        this.ingredients = builder.ingredients == null ? List.of() : List.copyOf(builder.ingredients);
        this.familyIds = builder.familyIds == null ? List.of() : List.copyOf(builder.familyIds);
        this.author = builder.author;
        this.fullText = builder.fullText;
        this.publishedFrom = builder.publishedFrom;
        this.publishedTo = builder.publishedTo;
        this.status = builder.status;
        this.sortBy = builder.sortBy;
        this.sortDir = builder.sortDir;
        this.page = builder.page;
        this.pageSize = builder.pageSize;
    }

    public static Builder newBuilder() {
        return new Builder();
    }

    public String getKeyword() { return keyword; }
    public List<String> getIngredients() { return ingredients; }
    public List<Integer> getFamilyIds() { return familyIds; }
    public String getAuthor() { return author; }
    public String getFullText() { return fullText; }
    public LocalDate getPublishedFrom() { return publishedFrom; }
    public LocalDate getPublishedTo() { return publishedTo; }
    public String getStatus() { return status; }
    public String getSortBy() { return sortBy; }
    public String getSortDir() { return sortDir; }
    public Integer getPage() { return page; }
    public Integer getPageSize() { return pageSize; }

    public static class Builder {
        private String keyword;
        private List<String> ingredients;
        private List<Integer> familyIds;
        private String author;
        private String fullText;
        private LocalDate publishedFrom;
        private LocalDate publishedTo;
        private String status;
        private String sortBy;
        private String sortDir;
        private Integer page;
        private Integer pageSize;

        public RecipeSearchCriteria build() {
            return new RecipeSearchCriteria(this);
        }

        public Builder keyword(String keyword) {
            this.keyword = keyword;
            return this;
        }

        public Builder ingredients(List<String> ingredients) {
            this.ingredients = ingredients;
            return this;
        }

        public Builder familyIds(List<Integer> familyIds) {
            this.familyIds = familyIds;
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

        public Builder publishedTo(LocalDate publishedTo) {
            this.publishedTo = publishedTo;
            return this;
        }

        public Builder status(String status) {
            this.status = status;
            return this;
        }

        public Builder sortBy(String sortBy) {
            this.sortBy = sortBy;
            return this;
        }

        public Builder sortDir(String sortDir) {
            this.sortDir = sortDir;
            return this;
        }

        public Builder page(Integer page) {
            this.page = page;
            return this;
        }

        public Builder pageSize(Integer pageSize) {
            this.pageSize = pageSize;
            return this;
        }
    }
}