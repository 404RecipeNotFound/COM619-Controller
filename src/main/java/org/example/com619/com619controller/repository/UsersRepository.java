package org.example.com619.com619controller.repository;

import jakarta.persistence.LockModeType;
import org.example.com619.com619controller.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UsersRepository extends JpaRepository<Users, Integer> {
    @Transactional(readOnly = true)
    Optional<Users> findByEmail(String email);

    /**
     * Locks the user until the transaction ends, so two profile picture changes cannot overlap.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Users u where u.uuid = :uuid")
    Optional<Users> findByUuidForUpdate(UUID uuid);

    /**
     * Returns the user's profile picture, or an empty list if the user does not exist. The list
     * holds {@code null} if the user exists but has no picture.
     */
    @Query("select u.profilePictureThumbnail from Users u where u.uuid = :uuid")
    List<byte[]> findProfilePicture(UUID uuid);

    // Postgres stores the picture as a large object, outside the users table. Replacing or clearing
    // the column does not delete the old picture, so call this first or it stays in the database forever.
    @Query(value = """
            select lo_unlink(profile_picture_thumbnail) from recipe.users
            where uuid = :uuid and profile_picture_thumbnail is not null
            """, nativeQuery = true)
    List<Integer> deleteProfilePictureImage(UUID uuid);

    // Deleting an account. The database has no cascade rules, so everything that points at the user
    // has to go first: their recipes and everything attached to them, their comments and the replies
    // to those comments, and their likes and favourites on other people's recipes.

    /** Unlinks the photo images of every recipe the user wrote. Call it before deleting the photos. */
    @Query(value = """
            select lo_unlink(p.image_data) from recipe.recipe_photos p
            join recipe.recipes r on r.id = p.recipe_id
            join recipe.users u on u.id = r.created_by_user_id
            where u.uuid = :uuid
            """, nativeQuery = true)
    List<Integer> deleteRecipePhotoImages(UUID uuid);

    @Modifying
    @Query("""
            delete from RecipeReactions r
            where r.user = :user
               or r.recipe in (select x from Recipes x where x.createdByUser = :user)
            """)
    void deleteReactions(Users user);

    // Replies only go one level deep, so this catches every comment that would be left pointing at
    // a deleted one. Postgres checks the foreign key at the end of the statement, not row by row.
    @Modifying
    @Query("""
            delete from RecipeComments c
            where c.createdByUser = :user
               or c.recipe in (select x from Recipes x where x.createdByUser = :user)
               or c.parentComment in (select p from RecipeComments p where p.createdByUser = :user)
            """)
    void deleteComments(Users user);

    @Modifying
    @Query("delete from RecipePhotos p where p.recipe in (select x from Recipes x where x.createdByUser = :user)")
    void deleteRecipePhotos(Users user);

    @Modifying
    @Query("delete from RecipeIngredients i where i.recipe in (select x from Recipes x where x.createdByUser = :user)")
    void deleteRecipeIngredients(Users user);

    @Modifying
    @Query("delete from RecipeSteps s where s.recipe in (select x from Recipes x where x.createdByUser = :user)")
    void deleteRecipeSteps(Users user);

    @Modifying
    @Query("delete from Recipes r where r.createdByUser = :user")
    void deleteRecipes(Users user);
}
