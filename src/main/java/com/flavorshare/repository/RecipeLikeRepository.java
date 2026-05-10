package com.flavorshare.repository;

import com.flavorshare.entity.RecipeLike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RecipeLikeRepository extends JpaRepository<RecipeLike, Long> {

    long countByRecipeId(Long recipeId);

    boolean existsByRecipeIdAndUserUsername(Long recipeId, String username);

    Optional<RecipeLike> findByRecipeIdAndUserUsername(Long recipeId, String username);

    void deleteByRecipeIdAndUserUsername(Long recipeId, String username);
}
