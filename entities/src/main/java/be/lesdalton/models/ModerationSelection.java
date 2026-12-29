package be.lesdalton.models;

import java.util.Map;

public record ModerationSelection(
        Map<Integer, RecipeProduct> invalidProducts,
        Map<Integer, Step> invalidSteps
) {}
