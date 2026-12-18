package org.example.com619.com619controller.service.impl.live;

import io.micrometer.core.instrument.MeterRegistry;
import jakarta.persistence.EntityManager;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.example.com619.com619controller.dto.dto.recipe.RecipePhotoDto;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.policy.RecipePhotoPolicy;
import org.example.com619.com619controller.policy.TestImages;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Runs against the real database. Every test is rolled back.
 */
@SpringBootTest
@Transactional
class RecipePhotoServiceTest {

    private static final byte[] JPEG = TestImages.jpeg(4, 3);

    @Autowired
    private RecipePhotoService service;
    @Autowired
    private RecipeService recipeService;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private MeterRegistry meterRegistry;

    private UUID author;
    private UUID otherUser;
    private UUID recipe;

    @BeforeEach
    void setUp() {
        author = persistUser();
        otherUser = persistUser();
        recipe = recipeService.createRecipeDraft(author, null).uuid();
    }

    @Test
    void addedPhotosAppearOnTheRecipeInOrder() {
        double uploadsBefore = meterRegistry.counter("recipe.photo.uploaded.count").count();
        long uploadTimingsBefore = meterRegistry.timer("recipe.photo.upload.duration").count();
        RecipePhotoDto first = service.addPhoto(recipe, author, JPEG);
        RecipePhotoDto second = service.addPhoto(recipe, author, JPEG);

        assertThat(meterRegistry.counter("recipe.photo.uploaded.count").count()).isEqualTo(uploadsBefore + 2);
        assertThat(meterRegistry.timer("recipe.photo.upload.duration").count()).isEqualTo(uploadTimingsBefore + 2);
        assertThat(first.createdAt()).isNotNull();
        List<RecipePhotoDto> photos = photosOnRecipe();
        assertThat(photos).extracting(RecipePhotoDto::uuid).containsExactly(first.uuid(), second.uuid());
        assertThat(photos).extracting(RecipePhotoDto::orderId).containsExactly(1, 2);
        assertThat(RecipePhotoPolicy.isJpeg(photos.get(0).imageData())).isTrue();
        assertThat(photos.get(0).imageType()).isEqualTo("image/jpeg");
    }

    @Test
    void storedPhotosHaveNoMetadata() {
        service.addPhoto(recipe, author, TestImages.withExif(JPEG, 1));
        service.addPhoto(recipe, author, TestImages.withPngMetadata(TestImages.png(4, 3)));

        List<RecipePhotoDto> photos = photosOnRecipe();
        assertThat(photos).extracting(RecipePhotoDto::imageType).containsExactly("image/jpeg", "image/png");
        assertThat(photos).allSatisfy(photo ->
                assertThat(TestImages.contains(photo.imageData(), TestImages.SECRET)).isFalse());
    }

    @Test
    void canAddAfterDeletingAnEarlierPhoto() {
        RecipePhotoDto first = service.addPhoto(recipe, author, JPEG);
        RecipePhotoDto second = service.addPhoto(recipe, author, JPEG);
        service.deletePhoto(recipe, first.uuid(), author);
        RecipePhotoDto third = service.addPhoto(recipe, author, JPEG);

        assertThat(third.orderId()).isEqualTo(3);
        assertThat(photosOnRecipe()).extracting(RecipePhotoDto::uuid).containsExactly(second.uuid(), third.uuid());
    }

    @Test
    void deletingPhotoOrRecipeAlsoDeletesStoredImages() {
        UUID first = service.addPhoto(recipe, author, JPEG).uuid();
        UUID second = service.addPhoto(recipe, author, JPEG).uuid();
        assertThat(storedPhotoIds(first, second)).containsExactlyInAnyOrder(first, second);
        entityManager.clear();

        service.deletePhoto(recipe, first, author);
        assertThat(storedPhotoIds(first, second)).containsExactly(second);

        recipeService.deleteRecipe(recipe, author);
        assertThat(storedPhotoIds(first, second)).isEmpty();
    }

    @Test
    void rejectsEleventhPhotoAndInvalidFiles() {
        double uploadsBefore = meterRegistry.counter("recipe.photo.uploaded.count").count();
        long timingsBefore = meterRegistry.timer("recipe.photo.upload.duration").count();
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.addPhoto(recipe, author, new byte[]{1, 2, 3}));
        for (int i = 0; i < 10; i++) {
            service.addPhoto(recipe, author, JPEG);
        }
        assertStatus(HttpStatus.CONFLICT, () -> service.addPhoto(recipe, author, JPEG));
        assertThat(meterRegistry.counter("recipe.photo.uploaded.count").count()).isEqualTo(uploadsBefore + 10);
        assertThat(meterRegistry.timer("recipe.photo.upload.duration").count()).isEqualTo(timingsBefore + 12);
    }

    @Test
    void onlyAuthorCanAddOrDelete() {
        UUID photo = service.addPhoto(recipe, author, JPEG).uuid();

        assertStatus(HttpStatus.FORBIDDEN, () -> service.addPhoto(recipe, otherUser, JPEG));
        assertStatus(HttpStatus.FORBIDDEN, () -> service.deletePhoto(recipe, photo, otherUser));
    }

    @Test
    void missingRecipeOrPhotoIsNotFound() {
        UUID photo = service.addPhoto(recipe, author, JPEG).uuid();
        UUID otherRecipe = recipeService.createRecipeDraft(author, null).uuid();

        assertStatus(HttpStatus.NOT_FOUND, () -> service.addPhoto(UUID.randomUUID(), author, JPEG));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.deletePhoto(recipe, UUID.randomUUID(), author));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.deletePhoto(otherRecipe, photo, author));
    }

    private List<RecipePhotoDto> photosOnRecipe() {
        entityManager.flush();
        entityManager.clear();
        return recipeService.getRecipeByUuid(recipe, author).photos();
    }

    private List<UUID> storedPhotoIds(UUID first, UUID second) {
        entityManager.flush();
        return entityManager.createNativeQuery("""
                select uuid from recipe.recipe_photos
                where uuid in (:first, :second) and octet_length(image_data) > 0
                """, UUID.class)
                .setParameter("first", first)
                .setParameter("second", second)
                .getResultList();
    }

    private UUID persistUser() {
        Users user = new Users();
        user.setEmail(UUID.randomUUID() + "@example.com");
        user.setPassword("not-a-real-hash");
        user.setFirstName("Test");
        user.setSurname("User");
        entityManager.persist(user);
        return user.getUuid();
    }

    private static void assertStatus(HttpStatus expected, ThrowingCallable call) {
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(call)
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(expected));
    }
}
