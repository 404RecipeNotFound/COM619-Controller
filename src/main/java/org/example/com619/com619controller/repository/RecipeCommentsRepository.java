package org.example.com619.com619controller.repository;

import org.example.com619.com619controller.entity.RecipeComments;
import org.example.com619.com619controller.entity.Recipes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RecipeCommentsRepository extends JpaRepository<RecipeComments, Long> {

    Optional<RecipeComments> findByUuid(UUID uuid);

    Optional<RecipeComments> findByUuidAndRecipe(UUID uuid, Recipes recipe);

    @Query("""
            select c from RecipeComments c join fetch c.createdByUser
            where c.recipe = :recipe and c.parentComment is null
            order by c.isPinned desc, c.createdAt desc, c.id desc
            """)
    List<RecipeComments> findTopLevelComments(Recipes recipe);

    @Query("""
            select c from RecipeComments c join fetch c.createdByUser
            where c.parentComment in :parents
            order by c.createdAt, c.id
            """)
    List<RecipeComments> findReplies(List<RecipeComments> parents);

    @Query("select count(c) from RecipeComments c where c.recipe = :recipe and c.isPinned and c <> :comment")
    long countOtherPinnedComments(Recipes recipe, RecipeComments comment);

    @Modifying
    @Query("delete from RecipeComments c where c.parentComment = :parent")
    void deleteReplies(RecipeComments parent);
}
