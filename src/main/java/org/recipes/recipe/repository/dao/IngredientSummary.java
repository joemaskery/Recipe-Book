package org.recipes.recipe.repository.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.recipes.commons.model.QuantityType;

@Data
@AllArgsConstructor
public class IngredientSummary {

    private Integer recipeIngredientId;
    private Integer ingredientId;
    private Double quantity;
    private QuantityType quantityType;
    private String ingredientReferenceName;
    private String ingredientReferenceCategory;

}
