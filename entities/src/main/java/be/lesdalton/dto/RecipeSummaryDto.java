package be.lesdalton.dto;

import java.util.List;

public record RecipeSummaryDto(
        Integer id,
        String name,
        String description,
        String statusName,
        String userFirstname,
        String userLastname,
        String photoBase64,
        List<String> tags
) {}
