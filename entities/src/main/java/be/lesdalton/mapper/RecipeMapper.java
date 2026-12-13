package be.lesdalton.mapper;

import be.lesdalton.dto.RecipeCreateRequestDto;
import be.lesdalton.dto.RecipeSummaryDto;
import be.lesdalton.exception.BackendException;
import be.lesdalton.models.*;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class RecipeMapper {

    public static Recipe toEntity(RecipeCreateRequestDto dto) throws BackendException {
        if (dto == null)
            throw new IllegalArgumentException("RecipeCreateRequestDto cannot be null");
        Recipe recipe = new Recipe();
        recipe.setName(dto.getName());
        recipe.setDescription(dto.getDescription());
        if (dto.getPhotoBase64() != null)
            recipe.setPhoto(Base64.getDecoder().decode(dto.getPhotoBase64()));

        User user = new User();
        user.setEmail(dto.getUserEmail());
        recipe.setUser(user);

        // Steps
        List<Step> steps = dto.getSteps() != null ? dto.getSteps().stream().map(s -> {
            Step step = new Step();
            step.setOrderNumber(s.getOrderNumber());
            step.setInstruction(s.getInstruction());
            return step;
        }).toList() : List.of();
        recipe.setSteps(steps);

        // RecipeProducts
        List<RecipeProduct> products = dto.getRecipeProducts() != null ? dto.getRecipeProducts().stream().map(rpDto -> {
            RecipeProduct rp = new RecipeProduct();
            Product product = new Product();
            product.setId(rpDto.getProductId());
            rp.setProduct(product);

            rp.setQuantity(rpDto.getQuantity());

            StockUnit unit = new StockUnit();
            unit.setId(rpDto.getStockUnitId());
            rp.setStockUnit(unit);
            return rp;
        }).toList() : List.of();
        recipe.setRecipeProducts(products);

        // Tags
        List<Tag> tags = dto.getTagsIds() != null ? dto.getTagsIds().stream().map(id -> {
            Tag tag = new Tag();
            tag.setId(id);
            return tag;
        }).toList() : List.of();
        recipe.setTags(tags);

        return recipe;
    }

    public static List<RecipeSummaryDto> toRecipeSummaryDtoList(List<Recipe> recipes) {
        List<RecipeSummaryDto> recipeSummaryDtoList = new ArrayList<>();

        recipes.forEach(r -> {
            RecipeSummaryDto dto = new RecipeSummaryDto(
                    r.getId(),
                    r.getName(),
                    r.getDescription(),
                    r.getStatus().getName(),
                    r.getUser().getFirstname(),
                    r.getUser().getLastname(),
                    r.getPhoto() != null ? Base64.getEncoder().encodeToString(r.getPhoto()) : null,
                    r.getTags().stream().map(Tag::getName).toList());
            recipeSummaryDtoList.add(dto);
        });

        return recipeSummaryDtoList;
    }
}