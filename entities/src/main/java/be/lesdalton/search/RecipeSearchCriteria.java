package be.lesdalton.search;

import be.lesdalton.enums.SortByEnum;
import be.lesdalton.enums.SortDirectionEnum;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RecipeSearchCriteria implements Serializable {

    public static final String DEFAULT_SORT_BY = "DATE";
    public static final String DEFAULT_SORT_DIR = "DESC";
    public static final int DEFAULT_PAGE = 1;

    private final String keyword;
    private final List<String> ingredients;
    private final List<Integer> tagIds;
    private final String author;
    private final String fullText;
    private final LocalDate publishedFrom;
    private final String status;
    private final SortByEnum sortBy;
    private final SortDirectionEnum sortDir; // ASC or DESC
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

    public static RecipeSearchCriteria empty() { return newBuilder().build(); }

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
    public SortByEnum getSortBy() { return sortBy; }
    public SortDirectionEnum getSortDir() { return sortDir; }
    public int getPage() { return page; }

    public boolean hasIngredients() { return !ingredients.isEmpty(); }
    public boolean hasTagIds() { return !tagIds.isEmpty(); }

    public String[] getIngredientsArray() { return ingredients.toArray(String[]::new); }
    public Integer[] getTagIdsArray() { return tagIds.toArray(Integer[]::new); }

    public static class Builder {
        private String keyword;
        private List<String> ingredients = new ArrayList<>();
        private List<Integer> tagIds = new ArrayList<>();
        private String author;
        private String fullText;
        private LocalDate publishedFrom;
        private String status;
        private SortByEnum sortBy = SortByEnum.DATE;
        private SortDirectionEnum sortDir = SortDirectionEnum.DESC;
        private int page = DEFAULT_PAGE;

        public Builder keyword(String keyword) {
            this.keyword = normalize(keyword);
            return this;
        }

        public Builder ingredients(List<String> ingredients) {
            if (ingredients == null) {
                this.ingredients = new ArrayList<>();
            } else {
                this.ingredients = ingredients.stream()
                        .map(Builder::normalize)
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();
            }
            return this;
        }

        public Builder tagIds(List<Integer> tagIds) {
            if (tagIds == null) {
                this.tagIds = new ArrayList<>();
            } else {
                this.tagIds = tagIds.stream()
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();
            }
            return this;
        }

        public Builder author(String author) {
            this.author = normalize(author);
            return this;
        }

        public Builder fullText(String fullText) {
            this.fullText = normalize(fullText);
            return this;
        }

        public Builder publishedFrom(LocalDate publishedFrom) {
            this.publishedFrom = publishedFrom;
            return this;
        }

        public Builder publishedFrom(String publishedFrom) {
            String normalized = normalize(publishedFrom);
            if (normalized == null) {
                this.publishedFrom = null;
                return this;
            }
            try {
                this.publishedFrom = LocalDate.parse(normalized);
                return this;
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Format de date invalide.");
            }
        }

        public Builder status(String status) {
            String normalized = normalize(status);
            this.status = (normalized != null) ? normalized.toUpperCase() : null;
            return this;
        }

        public Builder sortBy(SortByEnum sortBy) {
            this.sortBy = (sortBy != null) ? sortBy : SortByEnum.DATE;
            return this;
        }

        public Builder sortBy(String sortBy) {
            this.sortBy = SortByEnum.fromString(sortBy);
            return this;
        }

        public Builder sortDir(SortDirectionEnum sortDir) {
            this.sortDir = (sortDir != null) ? sortDir : SortDirectionEnum.DESC;
            return this;
        }

        public Builder sortDir(String sortDir) {
            this.sortDir = SortDirectionEnum.fromString(sortDir);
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

        // Utility methods

        private static String normalize(String value) {
            if (value == null) return null;
            String trimmed = value.trim();
            return trimmed.isEmpty() ? null : trimmed;
        }
    }
}