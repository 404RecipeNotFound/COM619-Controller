package org.example.com619.com619controller.service.impl.live;

import jakarta.persistence.EntityManager;
import org.example.com619.com619controller.dto.dto.recipe.RecipeTileDto;
import org.example.com619.com619controller.entity.Reactions;
import org.example.com619.com619controller.entity.RecipePhotos;
import org.example.com619.com619controller.entity.RecipeReactions;
import org.example.com619.com619controller.entity.Recipes;
import org.example.com619.com619controller.entity.Users;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.example.com619.com619controller.policy.RecipePhotoPolicy.PNG_TYPE;

/**
 * Runs the public recipe tile queries against a real Postgres database in a container, so the JPQL
 * in RecipeTileRepository (visibility filter, first photo per recipe, reaction counts) is checked
 * as Postgres runs it. Every test is rolled back.
 */
@SpringBootTest
@Testcontainers
@Transactional
class GuestRecipeTileServiceIntegrationTest {

    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private GuestRecipeTileService service;
    @Autowired
    private EntityManager entityManager;

    private Users author;

    @BeforeEach
    void setUp() {
        author = persistUser();
    }

    @Test
    void showsOnlyPublicPublishedRecipesNewestFirst() {
        Recipes first = persistRecipe("First", true, false);
        persistRecipe("Private", false, false);
        persistRecipe("Draft", true, true);
        Recipes second = persistRecipe("Second", true, false);
        flushAndClear();

        Page<RecipeTileDto> tiles = service.getRecipeTiles(PageRequest.of(0, 10));

        // Recipes made in one transaction share a created_at, so the id breaks the tie.
        assertThat(tiles.getContent()).extracting(RecipeTileDto::uuid)
                .containsExactly(second.getUuid(), first.getUuid());
        assertThat(tiles.getTotalElements()).isEqualTo(2);
        RecipeTileDto tile = tiles.getContent().get(0);
        assertThat(tile.title()).isEqualTo("Second");
        assertThat(tile.description()).isEqualTo("Second description");
        assertThat(tile.authorUuid()).isEqualTo(author.getUuid());
    }

    @Test
    void pagesThroughVisibleRecipes() {
        for (int i = 1; i <= 3; i++) {
            persistRecipe("Recipe " + i, true, false);
        }
        persistRecipe("Hidden", false, false);
        flushAndClear();

        Page<RecipeTileDto> firstPage = service.getRecipeTiles(PageRequest.of(0, 2));
        Page<RecipeTileDto> secondPage = service.getRecipeTiles(PageRequest.of(1, 2));

        assertThat(firstPage.getTotalElements()).isEqualTo(3);
        assertThat(firstPage.getTotalPages()).isEqualTo(2);
        assertThat(firstPage.getContent()).extracting(RecipeTileDto::title)
                .containsExactly("Recipe 3", "Recipe 2");
        assertThat(secondPage.getContent()).extracting(RecipeTileDto::title)
                .containsExactly("Recipe 1");
    }

    @Test
    void usesTheFirstPhotoAndLeavesRecipesWithoutPhotosEmpty() {
        Recipes withPhotos = persistRecipe("With photos", true, false);
        Recipes withoutPhotos = persistRecipe("No photos", true, false);
        persistPhoto(withPhotos, 2, new byte[]{2});
        persistPhoto(withPhotos, 1, new byte[]{1});
        persistPhoto(withPhotos, 3, new byte[]{3});
        flushAndClear();

        Page<RecipeTileDto> tiles = service.getRecipeTiles(PageRequest.of(0, 10));

        RecipeTileDto photoTile = tileFor(tiles, withPhotos);
        assertThat(photoTile.photo()).containsExactly(1);
        assertThat(photoTile.photoType()).isEqualTo(PNG_TYPE);
        RecipeTileDto emptyTile = tileFor(tiles, withoutPhotos);
        assertThat(emptyTile.photo()).isNull();
        assertThat(emptyTile.photoType()).isNull();
    }

    @Test
    void countsLikesAndFavouritesSeparatelyAndDefaultsToZero() {
        Recipes popular = persistRecipe("Popular", true, false);
        Recipes quiet = persistRecipe("Quiet", true, false);
        Reactions like = reaction("Like");
        Reactions favourite = reaction("Favourite");
        persistReaction(popular, persistUser(), like);
        persistReaction(popular, persistUser(), like);
        persistReaction(popular, persistUser(), favourite);
        flushAndClear();

        Page<RecipeTileDto> tiles = service.getRecipeTiles(PageRequest.of(0, 10));

        RecipeTileDto popularTile = tileFor(tiles, popular);
        assertThat(popularTile.likesCount()).isEqualTo(2L);
        assertThat(popularTile.favouritesCount()).isEqualTo(1L);
        RecipeTileDto quietTile = tileFor(tiles, quiet);
        assertThat(quietTile.likesCount()).isZero();
        assertThat(quietTile.favouritesCount()).isZero();
    }

    @Test
    void emptyDatabaseGivesAnEmptyPage() {
        Page<RecipeTileDto> tiles = service.getRecipeTiles(PageRequest.of(0, 10));

        assertThat(tiles.getContent()).isEmpty();
        assertThat(tiles.getTotalElements()).isZero();
    }

    private RecipeTileDto tileFor(Page<RecipeTileDto> tiles, Recipes recipe) {
        return tiles.getContent().stream()
                .filter(tile -> tile.uuid().equals(recipe.getUuid()))
                .findFirst()
                .orElseThrow();
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    private Users persistUser() {
        Users user = new Users();
        user.setEmail(UUID.randomUUID() + "@example.com");
        user.setPassword("not-a-real-hash");
        user.setFirstName("Test");
        user.setSurname("User");
        entityManager.persist(user);
        return user;
    }

    private Recipes persistRecipe(String title, boolean isPublic, boolean isDraft) {
        Recipes recipe = new Recipes();
        recipe.setCreatedByUser(author);
        recipe.setTitle(title);
        recipe.setDescription(title + " description");
        recipe.setIsPublic(isPublic);
        recipe.setIsDraft(isDraft);
        entityManager.persist(recipe);
        return recipe;
    }

    private void persistPhoto(Recipes recipe, int orderId, byte[] data) {
        RecipePhotos photo = new RecipePhotos();
        photo.setRecipe(recipe);
        photo.setImageData(data);
        photo.setImageType(PNG_TYPE);
        photo.setOrderId(orderId);
        entityManager.persist(photo);
    }

    private Reactions reaction(String name) {
        return entityManager
                .createQuery("select r from Reactions r where r.name = :name", Reactions.class)
                .setParameter("name", name)
                .getSingleResult();
    }

    private void persistReaction(Recipes recipe, Users user, Reactions reaction) {
        RecipeReactions recipeReaction = new RecipeReactions();
        recipeReaction.setRecipe(recipe);
        recipeReaction.setUser(user);
        recipeReaction.setReaction(reaction);
        entityManager.persist(recipeReaction);
    }
}
