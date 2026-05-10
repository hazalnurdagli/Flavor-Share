package com.flavorshare.service;

import com.flavorshare.entity.Recipe;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface RecipeService {

    List<Recipe> getAllRecipes();

    Recipe getRecipeById(Long id);

    Recipe saveRecipe(Recipe recipe, MultipartFile imageFile, String username);

    Recipe updateRecipe(Long id, Recipe recipe, MultipartFile imageFile, String username);

    void deleteRecipe(Long id, String username);

    Recipe getRecipeForEdit(Long id, String username);

    List<Recipe> searchRecipes(String keyword);

    List<Recipe> getRecipesByOwnerId(Long ownerId);
}
