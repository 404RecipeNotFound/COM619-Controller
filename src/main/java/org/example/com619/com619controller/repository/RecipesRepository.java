package org.example.com619.com619controller.repository;

import jakarta.persistence.LockModeType;
import org.example.com619.com619controller.entity.Recipes;
import org.example.com619.com619controller.entity.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface RecipesRepository extends JpaRepository<Recipes, Long> {

    Optional<Recipes> findByUuid(UUID uuid);

    /**
     * Locks the recipe until the transaction ends, so two changes to it cannot overlap.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Recipes r where r.uuid = :uuid")
    Optional<Recipes> findByUuidForUpdate(UUID uuid);

    /** Pages one author's recipes, drafts and private ones included, newest first. */
    @Query(
            value = """
                    select r from Recipes r
                    where r.createdByUser.uuid = :authorUuid
                    order by r.createdAt desc, r.id desc
                    """,
            countQuery = """
                    select count(r) from Recipes r
                    where r.createdByUser.uuid = :authorUuid
                    """
    )
    Page<Recipes> findByAuthorUuid(UUID authorUuid, Pageable pageable);

    @Query("select u from Users u where u.uuid = :uuid")
    Optional<Users> findAuthorByUuid(UUID uuid);

    // The database has no cascade rules, so everything attached to a recipe
    // has to be deleted before the recipe itself.

    @Modifying
    @Query("delete from RecipeComments c where c.recipe = :recipe")
    void deleteComments(Recipes recipe);

    @Modifying
    @Query("delete from RecipeReactions r where r.recipe = :recipe")
    void deleteReactions(Recipes recipe);
}
