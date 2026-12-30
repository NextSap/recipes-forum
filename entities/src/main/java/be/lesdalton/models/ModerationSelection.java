package be.lesdalton.models;

import java.util.List;

public record ModerationSelection(
        List<RecipeProduct> invalidProducts,
        List<Step> invalidSteps
) {}
