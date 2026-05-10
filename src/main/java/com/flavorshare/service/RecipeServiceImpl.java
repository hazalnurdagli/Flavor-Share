package com.flavorshare.service;

import com.flavorshare.entity.Recipe;
import com.flavorshare.entity.User;
import com.flavorshare.repository.RecipeRepository;
import com.flavorshare.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class RecipeServiceImpl implements RecipeService {

    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;

    public RecipeServiceImpl(RecipeRepository recipeRepository, UserRepository userRepository) {
        this.recipeRepository = recipeRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<Recipe> getAllRecipes() {
        return recipeRepository.findAll();
    }

    @Override
    public Recipe getRecipeById(Long id) {
        return recipeRepository.findById(id)
                .orElseThrow(() -> new RecipeNotFoundException(id));
    }

    @Override
    public Recipe saveRecipe(Recipe recipe, MultipartFile imageFile, String username) {
        normalizeRecipeText(recipe);
        recipe.setOwner(getUserByUsername(username));
        applyImageIfPresent(recipe, imageFile);
        return recipeRepository.save(recipe);
    }

    @Override
    public Recipe updateRecipe(Long id, Recipe recipe, MultipartFile imageFile, String username) {
        normalizeRecipeText(recipe);
        Recipe existingRecipe = getRecipeForEdit(id, username);
        existingRecipe.setTitle(recipe.getTitle());
        existingRecipe.setIngredients(recipe.getIngredients());
        existingRecipe.setInstructions(recipe.getInstructions());

        applyImageIfPresent(existingRecipe, imageFile);

        return recipeRepository.save(existingRecipe);
    }

    @Override
    public void deleteRecipe(Long id, String username) {
        Recipe recipe = getRecipeForEdit(id, username);
        recipeRepository.delete(recipe);
    }

    @Override
    public Recipe getRecipeForEdit(Long id, String username) {
        Recipe recipe = getRecipeById(id);
        if (recipe.getOwner() == null || !recipe.getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("You can only edit or delete your own recipes.");
        }
        return recipe;
    }

    @Override
    public List<Recipe> searchRecipes(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllRecipes();
        }

        String searchTerm = keyword.trim();
        return recipeRepository.findByTitleContainingIgnoreCaseOrIngredientsContainingIgnoreCase(searchTerm, searchTerm);
    }

    @Override
    public List<Recipe> getRecipesByOwnerId(Long ownerId) {
        return recipeRepository.findByOwnerIdOrderByUpdatedAtDesc(ownerId);
    }

    private void applyImageIfPresent(Recipe recipe, MultipartFile imageFile) {
        if (imageFile == null || imageFile.isEmpty()) {
            return;
        }

        try {
            recipe.setImageData(imageFile.getBytes());
            recipe.setImageType(imageFile.getContentType());
        } catch (IOException exception) {
            throw new ImageStorageException("Image could not be processed.", exception);
        }
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new AccessDeniedException("Authenticated user could not be found."));
    }

    private void normalizeRecipeText(Recipe recipe) {
        recipe.setTitle(trim(recipe.getTitle()));
        recipe.setIngredients(trim(recipe.getIngredients()));
        recipe.setInstructions(trim(recipe.getInstructions()));
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
