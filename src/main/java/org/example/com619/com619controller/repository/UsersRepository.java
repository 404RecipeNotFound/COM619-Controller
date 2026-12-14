package org.example.com619.com619controller.repository;

import jakarta.persistence.LockModeType;
import org.example.com619.com619controller.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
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
}
