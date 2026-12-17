package org.example.com619.com619controller.entity;

import jakarta.persistence.PrePersist;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Every entity gets a uuid when it is created, and its {@code @PrePersist} hook fills one in
 * if it is somehow missing before the row is saved (see docs/entity_standards.md).
 */
class EntityUuidTest {

    @ParameterizedTest
    @ValueSource(classes = {
            Ingredients.class, Reactions.class, RecipeComments.class, RecipeIngredients.class,
            RecipePhotos.class, RecipeReactions.class, Recipes.class, RecipeSteps.class, Users.class
    })
    void newEntityHasAUuidThatPrePersistKeeps(Class<? extends UuidEntity> entityType) throws Exception {
        Object entity = entityType.getDeclaredConstructor().newInstance();
        UUID original = uuidOf(entity);
        assertNotNull(original);

        prePersist(entity);

        assertEquals(original, uuidOf(entity));
    }

    @ParameterizedTest
    @ValueSource(classes = {
            Ingredients.class, Reactions.class, RecipeComments.class, RecipeIngredients.class,
            RecipePhotos.class, RecipeReactions.class, Recipes.class, RecipeSteps.class, Users.class
    })
    void prePersistFillsInAMissingUuid(Class<? extends UuidEntity> entityType) throws Exception {
        Object entity = entityType.getDeclaredConstructor().newInstance();
        ReflectionTestUtils.setField(entity, "uuid", null);

        prePersist(entity);

        assertNotNull(uuidOf(entity));
    }

    private static UUID uuidOf(Object entity) {
        return (UUID) ReflectionTestUtils.getField(entity, "uuid");
    }

    private static void prePersist(Object entity) throws Exception {
        Method hook = Arrays.stream(UuidEntity.class.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(PrePersist.class))
                .findFirst()
                .orElseThrow(() -> new AssertionError(entity.getClass().getSimpleName() + " has no @PrePersist hook"));
        hook.setAccessible(true);
        hook.invoke(entity);
    }
}
