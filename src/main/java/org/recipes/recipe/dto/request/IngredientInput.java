package org.recipes.recipe.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.recipes.commons.model.QuantityType;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IngredientInput {

    @NotNull(message = "Ingredient ID must be defined")
    private Integer ingredientId;

    @NotNull(message = "Ingredient quantity must be defined")
    private Double quantity;

    @NotNull(message = "Ingredient quantity type must be defined")
    private QuantityType quantityType;
}
