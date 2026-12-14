package org.example.com619.com619controller.repository;

import org.example.com619.com619controller.entity.Reactions;
import org.example.com619.com619controller.entity.RecipeReactions;
import org.example.com619.com619controller.entity.Recipes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface RecipeReactionsRepository extends JpaRepository<RecipeReactions, Long> {

    long countByRecipeAndReactionName(Recipes recipe, String reactionName);

    boolean existsByRecipeAndUserUuidAndReactionName(Recipes recipe, UUID userUuid, String reactionName);

    void deleteByRecipeAndUserUuidAndReactionName(Recipes recipe, UUID userUuid, String reactionName);

    @Query("select r from Reactions r where r.name = :name")
    Optional<Reactions> findReactionByName(String name);
}
