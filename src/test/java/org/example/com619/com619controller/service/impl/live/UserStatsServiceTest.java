package org.example.com619.com619controller.service.impl.live;

import jakarta.persistence.EntityManager;
import org.example.com619.com619controller.dto.dto.stats.DailyLikesDto;
import org.example.com619.com619controller.dto.dto.stats.RecipeStatsDto;
import org.example.com619.com619controller.dto.dto.stats.UserStatsDto;
import org.example.com619.com619controller.entity.Reactions;
import org.example.com619.com619controller.entity.RecipeComments;
import org.example.com619.com619controller.entity.RecipeReactions;
import org.example.com619.com619controller.entity.Recipes;
import org.example.com619.com619controller.entity.Users;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Runs against the real database. Every test is rolled back.
 */
@SpringBootTest
@Transactional
class UserStatsServiceTest {

    private static final ZoneId LONDON = ZoneId.of("Europe/London");

    @Autowired
    private UserStatsService service;
    @Autowired
    private EntityManager entityManager;

    private Users author;
    private Users fan;

    @BeforeEach
    void setUp() {
        author = persistUser();
        fan = persistUser();
    }

    @Test
    void countsReactionsAndCommentsForEachRecipe() {
        Recipes toast = persistRecipe(author, "Toast", true, false);
        Recipes cake = persistRecipe(author, "Cake", true, false);
        react(toast, fan, "Like");
        react(cake, fan, "Like");
        react(cake, author, "Like");
        react(cake, fan, "Favourite");
        RecipeComments comment = comment(cake, null);
        comment(cake, comment);

        UserStatsDto stats = getStats(LONDON);

        assertThat(stats.recipes()).containsExactly(
                new RecipeStatsDto(cake.getUuid(), "Cake", 2L, 1L, 2L),
                new RecipeStatsDto(toast.getUuid(), "Toast", 1L, 0L, 0L)
        );
        assertThat(stats.sharedRecipes()).isEqualTo(2);
        assertThat(stats.totalLikes()).isEqualTo(3);
        assertThat(stats.totalFavourites()).isEqualTo(1);
        assertThat(stats.totalComments()).isEqualTo(2);
        // The database fills in the time, and favourites are not likes.
        assertThat(stats.dailyLikes().stream().mapToLong(DailyLikesDto::likes).sum()).isEqualTo(3);
    }

    @Test
    void leavesOutDraftsPrivateRecipesAndOtherAuthors() {
        react(persistRecipe(author, "Draft", true, true), fan, "Like");
        react(persistRecipe(author, "Private", false, false), fan, "Like");
        react(persistRecipe(fan, "Not mine", true, false), author, "Like");

        UserStatsDto stats = getStats(LONDON);

        assertThat(stats.sharedRecipes()).isZero();
        assertThat(stats.recipes()).isEmpty();
        assertThat(stats.totalLikes()).isZero();
        assertThat(stats.dailyLikes()).hasSize(3).allSatisfy(day -> assertThat(day.likes()).isZero());
    }

    @Test
    void splitsPeriodsAtMidnightInTheRequestedTimeZone() {
        // 14 hours ahead of UTC, so its days start at a different time from the server's.
        ZoneId zone = ZoneId.of("Pacific/Kiritimati");
        LocalDate today = LocalDate.now(zone);
        ZonedDateTime periodStart = today.minusDays(2).atStartOfDay(zone);
        ZonedDateTime previousStart = today.minusDays(5).atStartOfDay(zone);
        Recipes recipe = persistRecipe(author, "Toast", true, false);
        reactAt(recipe, periodStart);
        reactAt(recipe, periodStart.minusSeconds(1));
        reactAt(recipe, previousStart);
        reactAt(recipe, previousStart.minusSeconds(1));

        UserStatsDto stats = getStats(zone);

        assertThat(stats.dailyLikes()).containsExactly(
                new DailyLikesDto(today.minusDays(2), 1L),
                new DailyLikesDto(today.minusDays(1), 0L),
                new DailyLikesDto(today, 0L)
        );
        assertThat(stats.likesPreviousPeriod()).isEqualTo(2);
        assertThat(stats.totalLikes()).isEqualTo(4);
    }

    private UserStatsDto getStats(ZoneId zone) {
        entityManager.flush();
        entityManager.clear();
        return service.getUserStats(author.getUuid(), 3, zone);
    }

    private void reactAt(Recipes recipe, ZonedDateTime time) {
        RecipeReactions like = react(recipe, persistUser(), "Like");
        entityManager.flush();
        LocalDateTime serverTime = time.withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
        entityManager.createNativeQuery("update recipe.recipe_reactions set created_at = :time where id = :id")
                .setParameter("time", serverTime)
                .setParameter("id", like.getId())
                .executeUpdate();
    }

    private RecipeReactions react(Recipes recipe, Users user, String reactionName) {
        RecipeReactions reaction = new RecipeReactions();
        reaction.setRecipe(recipe);
        reaction.setUser(user);
        reaction.setReaction(entityManager
                .createQuery("select r from Reactions r where r.name = :name", Reactions.class)
                .setParameter("name", reactionName)
                .getSingleResult());
        entityManager.persist(reaction);
        return reaction;
    }

    private RecipeComments comment(Recipes recipe, RecipeComments parent) {
        RecipeComments comment = new RecipeComments();
        comment.setRecipe(recipe);
        comment.setCreatedByUser(fan);
        comment.setParentComment(parent);
        comment.setValue("Lovely");
        entityManager.persist(comment);
        return comment;
    }

    private Recipes persistRecipe(Users createdBy, String title, boolean isPublic, boolean isDraft) {
        Recipes recipe = new Recipes();
        recipe.setCreatedByUser(createdBy);
        recipe.setTitle(title);
        recipe.setIsPublic(isPublic);
        recipe.setIsDraft(isDraft);
        entityManager.persist(recipe);
        return recipe;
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
}
