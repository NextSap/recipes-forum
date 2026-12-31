package be.lesdalton.dto;

import be.lesdalton.models.Recipe;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StatsDto {
    private Integer toValidateCount;
    private Integer publishedCount;
    private Integer inactiveCount;
    private Long totalViews;
    private String computedAt;              // ISO-8601, ex. 2026-12-31T02:00:00
    private List<Recipe> topRecipes = new ArrayList<>();

    public Integer getToValidateCount() { return toValidateCount; }
    public void setToValidateCount(Integer v) { this.toValidateCount = v; }

    public Integer getPublishedCount() { return publishedCount; }
    public void setPublishedCount(Integer v) { this.publishedCount = v; }

    public Integer getInactiveCount() { return inactiveCount; }
    public void setInactiveCount(Integer v) { this.inactiveCount = v; }

    public Long getTotalViews() { return totalViews; }
    public void setTotalViews(Long v) { this.totalViews = v; }

    public String getComputedAt() { return computedAt; }
    public void setComputedAt(String v) { this.computedAt = v; }

    public List<Recipe> getTopRecipes() { return topRecipes; }
    public void setTopRecipes(List<Recipe> v) { this.topRecipes = (v == null) ? new ArrayList<>() : v; }

    public StatsDto() {
    }

    public boolean isCalculated() { return computedAt != null; }
}
