package org.recipes.recipe.controller;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.recipes.recipe.dto.request.AddIngredientRequest;
import org.recipes.recipe.dto.response.Ingredient;
import org.recipes.recipe.dto.response.IngredientsResponse;
import org.recipes.recipe.service.IngredientService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/ingredient")
@AllArgsConstructor
@Slf4j
@CrossOrigin
public class IngredientController {

    private final IngredientService ingredientService;

    @GetMapping("get-for-user")
    public ResponseEntity<IngredientsResponse> getUserIngredients() {
        LOG.info("Received request to get ingredients for logged in user");
        return ResponseEntity.ok(ingredientService.getAllForLoggedInUser());
    }

    @PostMapping("/add")
    public ResponseEntity<Ingredient> addIngredient(@RequestBody final AddIngredientRequest request) {
        LOG.info("Received request to save ingredient: {}", request);
        return ResponseEntity.ok(ingredientService.addIngredient(request));
    }

}
