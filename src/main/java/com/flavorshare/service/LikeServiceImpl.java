package com.flavorshare.service;

import com.flavorshare.entity.Recipe;
import com.flavorshare.entity.RecipeLike;
import com.flavorshare.entity.User;
import com.flavorshare.repository.RecipeLikeRepository;
import com.flavorshare.repository.RecipeRepository;
import com.flavorshare.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LikeServiceImpl implements LikeService {

    private final RecipeLikeRepository recipeLikeRepository;
    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;

    public LikeServiceImpl(RecipeLikeRepository recipeLikeRepository,
                           RecipeRepository recipeRepository,
                           UserRepository userRepository) {
        this.recipeLikeRepository = recipeLikeRepository;
        this.recipeRepository = recipeRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void toggleLike(Long recipeId, String username) {
        recipeRepository.findById(recipeId)
                .orElseThrow(() -> new RecipeNotFoundException(recipeId));

        recipeLikeRepository.findByRecipeIdAndUserUsername(recipeId, username)
                .ifPresentOrElse(
                        recipeLikeRepository::delete,
                        () -> recipeLikeRepository.save(new RecipeLike(getRecipe(recipeId), getUserByUsername(username)))
                );
    }

    @Override
    public long countLikes(Long recipeId) {
        return recipeLikeRepository.countByRecipeId(recipeId);
    }

    @Override
    public boolean hasUserLikedRecipe(Long recipeId, String username) {
        if (username == null) {
            return false;
        }
        return recipeLikeRepository.existsByRecipeIdAndUserUsername(recipeId, username);
    }

    private Recipe getRecipe(Long recipeId) {
        return recipeRepository.findById(recipeId)
                .orElseThrow(() -> new RecipeNotFoundException(recipeId));
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new AccessDeniedException("Authenticated user could not be found."));
    }
}
