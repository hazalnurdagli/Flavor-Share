package com.flavorshare.service;

public interface LikeService {

    void toggleLike(Long recipeId, String username);

    long countLikes(Long recipeId);

    boolean hasUserLikedRecipe(Long recipeId, String username);
}
