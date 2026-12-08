package org.example.com619.com619controller.repository;

import org.example.com619.com619controller.entity.RecipePhotos;
import org.example.com619.com619controller.entity.Recipes;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecipePhotosRepository extends JpaRepository<RecipePhotos, Long> {

    List<RecipePhotos> findByRecipeOrderByOrderId(Recipes recipe);
}
