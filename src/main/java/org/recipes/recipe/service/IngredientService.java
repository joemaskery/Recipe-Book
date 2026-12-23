package org.recipes.recipe.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.recipes.auth.service.CurrentUserService;
import org.recipes.commons.model.KeyValue;
import org.recipes.commons.model.QuantityType;
import org.recipes.recipe.dto.request.AddIngredientRequest;
import org.recipes.recipe.dto.response.Ingredient;
import org.recipes.recipe.dto.response.IngredientsResponse;
import org.recipes.recipe.entity.IngredientEntity;
import org.recipes.recipe.repository.IngredientRepository;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class IngredientService {

    private final IngredientRepository ingredientRepository;
    private final CurrentUserService currentUserService;

    public Ingredient addIngredient(final AddIngredientRequest request) {
        LOG.debug("Saving ingredient: {}", request);
        final IngredientEntity savedIngredient = ingredientRepository.save(toIngredientEntity(request));
        LOG.debug("Saved ingredient with ID {}", savedIngredient.getIngredientId());
        return toIngredient(savedIngredient);
    }

    public IngredientsResponse getAllForLoggedInUser() {
        final Integer userId = currentUserService.getUserId();
        final List<IngredientEntity> ingredientEntities = ingredientRepository
                .findAllByUserIdEqualsOrAllUsersIsTrue(userId);
        LOG.debug("Found {} ingredients for user {}", ingredientEntities.size(), userId);

        final List<Ingredient> ingredients = toIngredients(ingredientEntities);

        return IngredientsResponse.builder()
                .quantityTypes(getQuantityTypes())
                .ingredients(ingredients)
                .build();
    }

    private List<KeyValue> getQuantityTypes() {
        return Arrays.stream(QuantityType.values())
                .map(type -> new KeyValue(type.name(), type.getName()))
                .toList();
    }

    private Ingredient toIngredient(final IngredientEntity entity) {
        return Ingredient.builder()
                .id(entity.getIngredientId())
                .name(entity.getName())
                .category(entity.getCategory())
                .allUsers(entity.isAllUsers())
                .build();
    }

    private List<Ingredient> toIngredients(final List<IngredientEntity> ingredientEntities) {
        return ingredientEntities.stream()
                .map(this::toIngredient)
                .toList();
    }

    private IngredientEntity toIngredientEntity(final AddIngredientRequest request) {
        return IngredientEntity.builder()
                .name(request.getName())
                .category(request.getCategory())
                .userId(request.getUserId())
                .allUsers(false)
                .build();
    }
}
