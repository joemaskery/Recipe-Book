package org.recipes.recipe.repository;

import org.recipes.recipe.entity.IngredientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IngredientRepository extends JpaRepository<IngredientEntity, Integer> {

    List<IngredientEntity> findAllByUserIdEqualsOrAllUsersIsTrue(Integer usedId);

}
