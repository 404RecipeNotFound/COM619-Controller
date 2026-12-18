package org.example.com619.com619controller.service.impl.live;

import org.example.com619.com619controller.dto.dto.recipe.RecipeDetailDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipePhotoDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipeTileDto;
import org.example.com619.com619controller.dto.request.recipe.CreateRecipeDraftRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest.UpsertRecipeIngredientRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest.UpsertRecipeStepRequest;
import org.example.com619.com619controller.entity.ReactionType;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.repository.IngredientsRepository;
import org.example.com619.com619controller.service.impl.UsersService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.example.com619.com619controller.policy.RecipePhotoPolicy.PNG_TYPE;

/**
 * Runs the public recipe tile queries against a real Postgres database in a container, so the JPQL
 * in RecipeTileRepository (visibility filter, first photo per recipe, reaction counts) is checked
 * as Postgres runs it. All test data is made through the app's own services, the same way the API
 * makes it, and each test deletes the accounts it made (and with them their recipes) afterwards.
 */
@SpringBootTest
@Testcontainers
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
    private UsersService usersService;
    @Autowired
    private RecipeService recipeService;
    @Autowired
    private RecipePhotoService recipePhotoService;
    @Autowired
    private RecipeReactionService recipeReactionService;
    @Autowired
    private UserProfileService userProfileService;
    // No service lists ingredients, so a seeded one is looked up here for the recipes' ingredient lists.
    @Autowired
    private IngredientsRepository ingredientsRepository;

    private final List<UUID> createdUsers = new ArrayList<>();
    private Users author;

    @BeforeEach
    void setUp() {
        author = persistUser();
    }

    @AfterEach
    void deleteCreatedUsers() {
        createdUsers.forEach(userProfileService::deleteAccount);
    }

    @Test
    void showsOnlyPublicPublishedRecipesNewestFirst() {
        RecipeDetailDto first = persistRecipe("First", true, false);
        persistRecipe("Private", false, false);
        persistRecipe("Draft", true, true);
        RecipeDetailDto second = persistRecipe("Second", true, false);

        Page<RecipeTileDto> tiles = service.getRecipeTiles(PageRequest.of(0, 10));

        assertThat(tiles.getContent()).extracting(RecipeTileDto::uuid)
                .containsExactly(second.uuid(), first.uuid());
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
    void usesTheLowestNumberedPhotoAndLeavesRecipesWithoutPhotosEmpty() {
        RecipeDetailDto withPhotos = persistRecipe("With photos", true, false);
        RecipeDetailDto withoutPhotos = persistRecipe("No photos", true, false);
        RecipePhotoDto firstPhoto = addPhoto(withPhotos, Color.RED);
        RecipePhotoDto secondPhoto = addPhoto(withPhotos, Color.GREEN);
        addPhoto(withPhotos, Color.BLUE);
        // Deleting a photo does not renumber the rest, so the tile has to pick photo 2, not photo 1.
        recipePhotoService.deletePhoto(withPhotos.uuid(), firstPhoto.uuid(), author.getUuid());

        Page<RecipeTileDto> tiles = service.getRecipeTiles(PageRequest.of(0, 10));

        RecipeTileDto photoTile = tileFor(tiles, withPhotos);
        assertThat(photoTile.photo()).containsExactly(secondPhoto.imageData());
        assertThat(photoTile.photoType()).isEqualTo(PNG_TYPE);
        RecipeTileDto emptyTile = tileFor(tiles, withoutPhotos);
        assertThat(emptyTile.photo()).isNull();
        assertThat(emptyTile.photoType()).isNull();
    }

    @Test
    void countsLikesAndFavouritesSeparatelyAndDefaultsToZero() {
        RecipeDetailDto popular = persistRecipe("Popular", true, false);
        RecipeDetailDto quiet = persistRecipe("Quiet", true, false);
        react(popular, persistUser(), ReactionType.LIKE);
        react(popular, persistUser(), ReactionType.LIKE);
        react(popular, persistUser(), ReactionType.FAVOURITE);

        Page<RecipeTileDto> tiles = service.getRecipeTiles(PageRequest.of(0, 10));

        RecipeTileDto popularTile = tileFor(tiles, popular);
        assertThat(popularTile.likesCount()).isEqualTo(2L);
        assertThat(popularTile.favouritesCount()).isEqualTo(1L);
        RecipeTileDto quietTile = tileFor(tiles, quiet);
        assertThat(quietTile.likesCount()).isZero();
        assertThat(quietTile.favouritesCount()).isZero();
    }

    @Test
    void noRecipesGivesAnEmptyPage() {
        Page<RecipeTileDto> tiles = service.getRecipeTiles(PageRequest.of(0, 10));

        assertThat(tiles.getContent()).isEmpty();
        assertThat(tiles.getTotalElements()).isZero();
    }

    private RecipeTileDto tileFor(Page<RecipeTileDto> tiles, RecipeDetailDto recipe) {
        return tiles.getContent().stream()
                .filter(tile -> tile.uuid().equals(recipe.uuid()))
                .findFirst()
                .orElseThrow();
    }

    private Users persistUser() {
        Users user = new Users();
        user.setEmail(UUID.randomUUID() + "@example.com");
        user.setPassword("Test-Password-1");
        user.setFirstName("Test");
        user.setSurname("User");
        Users created = usersService.createUser(user);
        createdUsers.add(created.getUuid());
        return created;
    }

    /** Creates a draft for the author, then saves it with the given flags, as the recipe editor does. */
    private RecipeDetailDto persistRecipe(String title, boolean isPublic, boolean isDraft) {
        RecipeDetailDto draft = recipeService.createRecipeDraft(
                author.getUuid(), new CreateRecipeDraftRequest(title, title + " description"));
        UUID ingredientUuid = ingredientsRepository.findAll().get(0).getUuid();
        UpdateRecipeRequest update = new UpdateRecipeRequest(
                title, title + " description", 30f, 10f, 4L, isPublic, isDraft,
                List.of(new UpsertRecipeStepRequest(null, "Mix everything", 1)),
                List.of(new UpsertRecipeIngredientRequest(null, ingredientUuid, "250g", null)));
        return recipeService.updateRecipe(draft.uuid(), author.getUuid(), update);
    }

    private RecipePhotoDto addPhoto(RecipeDetailDto recipe, Color colour) {
        return recipePhotoService.addPhoto(recipe.uuid(), author.getUuid(), png(colour));
    }

    private void react(RecipeDetailDto recipe, Users user, ReactionType type) {
        recipeReactionService.addReaction(recipe.uuid(), user.getUuid(), type);
    }

    /** A tiny PNG of one colour; the photo service decodes uploads, so the bytes must be a real image. */
    private static byte[] png(Color colour) {
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < 2; x++) {
            for (int y = 0; y < 2; y++) {
                image.setRGB(x, y, colour.getRGB());
            }
        }
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
