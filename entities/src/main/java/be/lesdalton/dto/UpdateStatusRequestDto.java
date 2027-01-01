package be.lesdalton.dto;

import java.util.List;

public record UpdateStatusRequestDto(List<Integer> recipeIdList, int statusId) {}