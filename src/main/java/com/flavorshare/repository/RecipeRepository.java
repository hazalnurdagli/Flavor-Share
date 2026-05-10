package com.flavorshare.repository;

import com.flavorshare.entity.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    List<Recipe> findByTitleContainingIgnoreCaseOrIngredientsContainingIgnoreCase(String title, String ingredients);

    List<Recipe> findByOwnerIdOrderByUpdatedAtDesc(Long ownerId);
}
