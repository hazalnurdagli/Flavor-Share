package com.flavorshare.repository;

import com.flavorshare.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query("""
            select distinct c from Comment c
            left join fetch c.user
            left join fetch c.replies r
            left join fetch r.user
            where c.recipe.id = :recipeId
            order by c.createdAt asc, r.createdAt asc
            """)
    List<Comment> findByRecipeIdOrderByCreatedAtAsc(@Param("recipeId") Long recipeId);
}
